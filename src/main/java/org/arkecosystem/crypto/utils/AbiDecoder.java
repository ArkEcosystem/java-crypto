package org.arkecosystem.crypto.utils;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.arkecosystem.crypto.enums.ContractAbiType;
import org.web3j.utils.Numeric;

public class AbiDecoder extends AbiBase {

    public AbiDecoder() throws IOException {
        super();
    }

    public AbiDecoder(ContractAbiType type) throws IOException {
        super(type);
    }

    public AbiDecoder(ContractAbiType type, String path) throws IOException {
        super(type, path);
    }

    public Map<String, Object> decodeFunctionData(String data) throws Exception {
        data = stripHexPrefix(data);

        String functionSelector = data.substring(0, 8);

        Map<String, Object> abiItem = findFunctionBySelector(functionSelector);
        if (abiItem == null) {
            throw new Exception("Function selector not found in ABI: " + functionSelector);
        }

        String encodedParams = data.substring(8);
        List<Object> decodedParams =
                decodeAbiParameters(
                        (List<Map<String, Object>>) abiItem.get("inputs"), encodedParams);

        Map<String, Object> result = new HashMap<>();
        result.put("functionName", abiItem.get("name"));
        result.put("args", decodedParams);

        return result;
    }

    public String decodeError(String data) throws Exception {
        data = stripHexPrefix(data);

        String errorSelector = data.substring(0, 8);

        Map<String, Object> abiItem = findErrorBySelector(errorSelector);
        if (abiItem == null) {
            throw new Exception("Function selector not found in ABI: " + errorSelector);
        }

        return (String) abiItem.get("name");
    }

    private Map<String, Object> findFunctionBySelector(String selector) {
        for (Map<String, Object> item : this.abi) {
            if (!"function".equals(item.get("type"))) {
                continue;
            }

            String functionSignature = getFunctionSignature(item);
            String functionSelector = stripHexPrefix(keccak256(functionSignature)).substring(0, 8);
            if (functionSelector.equals(selector)) {
                return item;
            }
        }
        return null;
    }

    private Map<String, Object> findErrorBySelector(String selector) {
        for (Map<String, Object> item : this.abi) {
            if (!"error".equals(item.get("type"))) {
                continue;
            }

            String errorSignature = getFunctionSignature(item);
            String errorSelector = stripHexPrefix(keccak256(errorSignature)).substring(0, 8);
            if (errorSelector.equals(selector)) {
                return item;
            }
        }
        return null;
    }

    private List<Object> decodeAbiParameters(List<Map<String, Object>> params, String data)
            throws Exception {
        if (data.isEmpty() && !params.isEmpty()) {
            throw new Exception("No data to decode");
        }

        return decodeSequence(Numeric.hexStringToByteArray(data), 0, params);
    }

    // Decodes consecutive values (function arguments, tuple components or array elements)
    // whose encoding starts at `start`. Dynamic values are stored as an offset from `start`.
    private static List<Object> decodeSequence(
            byte[] bytes, int start, List<Map<String, Object>> params) throws Exception {
        List<Object> values = new ArrayList<>();
        int cursor = start;
        for (Map<String, Object> param : params) {
            if (isDynamic(param)) {
                int dataOffset = start + readUInt(bytes, cursor).intValue();
                values.add(decodeValue(bytes, dataOffset, param));
                cursor += 32;
            } else {
                values.add(decodeValue(bytes, cursor, param));
                cursor += staticSize(param);
            }
        }

        return values;
    }

    // Decodes a single value whose encoding starts at `offset`
    private static Object decodeValue(byte[] bytes, int offset, Map<String, Object> param)
            throws Exception {
        String type = (String) param.get("type");
        String[] arrayComponents = getArrayComponents(type);
        if (arrayComponents != null) {
            Map<String, Object> element = withType(param, arrayComponents[1]);
            if (arrayComponents[0].isEmpty()) {
                BigInteger length = readUInt(bytes, offset);
                // Every element takes at least one 32-byte word, so a longer array is malformed
                if (length.compareTo(BigInteger.valueOf((bytes.length - offset - 32) / 32)) > 0) {
                    throw new Exception("Array length exceeds the data: " + length);
                }

                return decodeSequence(
                        bytes, offset + 32, Collections.nCopies(length.intValue(), element));
            }

            int length = Integer.parseInt(arrayComponents[0]);
            return decodeSequence(bytes, offset, Collections.nCopies(length, element));
        }

        switch (type) {
            case "address":
                return decodeAddress(bytes, offset)[0];
            case "bool":
                return decodeBool(bytes, offset)[0];
            case "string":
                return new String(readDynamic(bytes, offset), StandardCharsets.UTF_8);
            case "bytes":
                return "0x" + Numeric.toHexStringNoPrefix(readDynamic(bytes, offset));
            case "tuple":
                return decodeTupleValues(bytes, offset, param);
            default:
                if (type.matches("^bytes(\\d+)$")) {
                    int size = Integer.parseInt(type.substring(5));
                    return decodeFixedBytes(bytes, offset, size)[0];
                } else if (type.matches("^(u?int)(\\d+)$")) {
                    boolean signed = type.startsWith("int");
                    int bits = Integer.parseInt(type.replaceAll("\\D", ""));
                    return decodeNumber(bytes, offset, bits, signed)[0];
                } else {
                    throw new Exception("Unsupported type: " + type);
                }
        }
    }

    private static Map<String, Object> decodeTupleValues(
            byte[] bytes, int offset, Map<String, Object> param) throws Exception {
        List<Map<String, Object>> components = (List<Map<String, Object>>) param.get("components");
        List<Object> decoded = decodeSequence(bytes, offset, components);

        Map<String, Object> values = new LinkedHashMap<>();
        for (int i = 0; i < components.size(); i++) {
            values.put((String) components.get(i).getOrDefault("name", ""), decoded.get(i));
        }

        return values;
    }

    // Dynamic values are strings, bytes, dynamic-size arrays and anything containing one
    private static boolean isDynamic(Map<String, Object> param) {
        String type = (String) param.get("type");
        String[] arrayComponents = getArrayComponents(type);
        if (arrayComponents != null) {
            return arrayComponents[0].isEmpty() || isDynamic(withType(param, arrayComponents[1]));
        }

        if ("string".equals(type) || "bytes".equals(type)) {
            return true;
        }

        if ("tuple".equals(type)) {
            for (Map<String, Object> component :
                    (List<Map<String, Object>>) param.get("components")) {
                if (isDynamic(component)) {
                    return true;
                }
            }
        }

        return false;
    }

    // Number of bytes a static value takes up inline
    private static int staticSize(Map<String, Object> param) {
        String type = (String) param.get("type");
        String[] arrayComponents = getArrayComponents(type);
        if (arrayComponents != null) {
            return Integer.parseInt(arrayComponents[0])
                    * staticSize(withType(param, arrayComponents[1]));
        }

        if ("tuple".equals(type)) {
            int size = 0;
            for (Map<String, Object> component :
                    (List<Map<String, Object>>) param.get("components")) {
                size += staticSize(component);
            }
            return size;
        }

        return 32;
    }

    private static Map<String, Object> withType(Map<String, Object> param, String type) {
        Map<String, Object> copy = new HashMap<>(param);
        copy.put("type", type);
        return copy;
    }

    private static byte[] readDynamic(byte[] bytes, int offset) {
        int length = readUInt(bytes, offset).intValue();
        return Arrays.copyOfRange(bytes, offset + 32, offset + 32 + length);
    }

    public static Object[] decodeAddress(byte[] bytes, int offset) {
        byte[] data = Arrays.copyOfRange(bytes, offset, offset + 32);
        byte[] addressBytes = Arrays.copyOfRange(data, 12, 32);
        String address = "0x" + Numeric.toHexStringNoPrefix(addressBytes);
        address = org.web3j.crypto.Keys.toChecksumAddress(address);

        return new Object[] {address, 32};
    }

    public static Object[] decodeBool(byte[] bytes, int offset) {
        byte[] data = Arrays.copyOfRange(bytes, offset, offset + 32);
        boolean value = new BigInteger(data).compareTo(BigInteger.ZERO) != 0;

        return new Object[] {value, 32};
    }

    public static Object[] decodeNumber(byte[] bytes, int offset, int bits, boolean signed) {
        byte[] data = Arrays.copyOfRange(bytes, offset, offset + 32);
        BigInteger value = new BigInteger(1, data);
        if (signed && value.testBit(bits - 1)) {
            value = value.subtract(BigInteger.ONE.shiftLeft(bits));
        }

        return new Object[] {value.toString(), 32};
    }

    public static Object[] decodeString(byte[] bytes, int offset) {
        int dataOffset = readUInt(bytes, offset).intValue();
        String value = new String(readDynamic(bytes, dataOffset), StandardCharsets.UTF_8);

        return new Object[] {value, 32};
    }

    public static Object[] decodeDynamicBytes(byte[] bytes, int offset) {
        int dataOffset = readUInt(bytes, offset).intValue();
        String value = "0x" + Numeric.toHexStringNoPrefix(readDynamic(bytes, dataOffset));

        return new Object[] {value, 32};
    }

    public static Object[] decodeFixedBytes(byte[] bytes, int offset, int size) {
        byte[] data = Arrays.copyOfRange(bytes, offset, offset + 32);
        String value = "0x" + Numeric.toHexStringNoPrefix(Arrays.copyOfRange(data, 0, size));

        return new Object[] {value, 32};
    }

    public static Object[] decodeArray(
            byte[] bytes, int offset, Map<String, Object> param, Integer length) throws Exception {
        if (length == null) {
            int arrayOffset = readUInt(bytes, offset).intValue();
            int arrayLength = readUInt(bytes, arrayOffset).intValue();
            List<Object> values =
                    decodeSequence(
                            bytes, arrayOffset + 32, Collections.nCopies(arrayLength, param));
            return new Object[] {values, 32};
        }

        List<Object> values = decodeSequence(bytes, offset, Collections.nCopies(length, param));
        return new Object[] {values, 32};
    }

    public static Object[] decodeTuple(byte[] bytes, int offset, Map<String, Object> param)
            throws Exception {
        return new Object[] {decodeTupleValues(bytes, offset, param), 32};
    }

    public static BigInteger readUInt(byte[] bytes, int offset) {
        byte[] data = Arrays.copyOfRange(bytes, offset, offset + 32);
        return new BigInteger(1, data);
    }
}
