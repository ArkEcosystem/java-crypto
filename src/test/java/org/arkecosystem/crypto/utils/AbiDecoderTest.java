package org.arkecosystem.crypto.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.arkecosystem.crypto.enums.ContractAbiType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.web3j.utils.Numeric;

class AbiDecoderTest {

    private AbiDecoder decoder;

    @BeforeEach
    void setUp() throws Exception {
        decoder = new AbiDecoder();
    }

    @Test
    void it_should_expose_decode_address_as_static() {
        byte[] bytes =
                Numeric.hexStringToByteArray(
                        "000000000000000000000000512f366d524157bcf734546eb29a6d687b762255");
        Object[] result = AbiDecoder.decodeAddress(bytes, 0);

        assertEquals("0x512F366D524157BcF734546eB29a6d687B762255", result[0]);
        assertEquals(32, result[1]);
    }

    @Test
    void it_should_expose_decode_bool_as_static() {
        byte[] truthy =
                Numeric.hexStringToByteArray(
                        "0000000000000000000000000000000000000000000000000000000000000001");
        byte[] falsy =
                Numeric.hexStringToByteArray(
                        "0000000000000000000000000000000000000000000000000000000000000000");

        assertEquals(true, AbiDecoder.decodeBool(truthy, 0)[0]);
        assertEquals(false, AbiDecoder.decodeBool(falsy, 0)[0]);
    }

    @Test
    void it_should_expose_decode_number_as_static() {
        byte[] bytes =
                Numeric.hexStringToByteArray(
                        "00000000000000000000000000000000000000000000000000000000000000ff");

        assertEquals("255", AbiDecoder.decodeNumber(bytes, 0, 256, false)[0]);
    }

    @Test
    void it_should_expose_read_uint_as_static() {
        byte[] bytes =
                Numeric.hexStringToByteArray(
                        "0000000000000000000000000000000000000000000000000000000000000020");

        assertEquals(BigInteger.valueOf(32), AbiDecoder.readUInt(bytes, 0));
    }

    @Test
    void it_should_expose_decode_signed_negative_number_as_static() {
        byte[] bytes =
                Numeric.hexStringToByteArray(
                        "ffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff");

        assertEquals("-1", AbiDecoder.decodeNumber(bytes, 0, 256, true)[0]);
    }

    @Test
    void it_should_expose_decode_string_as_static() {
        byte[] bytes =
                Numeric.hexStringToByteArray(
                        "0000000000000000000000000000000000000000000000000000000000000020"
                                + "000000000000000000000000000000000000000000000000000000000000000b"
                                + "68656c6c6f20776f726c64000000000000000000000000000000000000000000");

        Object[] result = AbiDecoder.decodeString(bytes, 0);

        assertEquals("hello world", result[0]);
        assertEquals(32, result[1]);
    }

    @Test
    void it_should_expose_decode_dynamic_bytes_as_static() {
        byte[] bytes =
                Numeric.hexStringToByteArray(
                        "0000000000000000000000000000000000000000000000000000000000000020"
                                + "0000000000000000000000000000000000000000000000000000000000000004"
                                + "deadbeef00000000000000000000000000000000000000000000000000000000");

        Object[] result = AbiDecoder.decodeDynamicBytes(bytes, 0);

        assertEquals("0xdeadbeef", result[0]);
        assertEquals(32, result[1]);
    }

    @Test
    void it_should_expose_decode_fixed_bytes_as_static() {
        byte[] bytes =
                Numeric.hexStringToByteArray(
                        "deadbeef00000000000000000000000000000000000000000000000000000000");

        Object[] result = AbiDecoder.decodeFixedBytes(bytes, 0, 4);

        assertEquals("0xdeadbeef", result[0]);
        assertEquals(32, result[1]);
    }

    @Test
    void it_should_expose_decode_fixed_array_as_static() throws Exception {
        byte[] bytes =
                Numeric.hexStringToByteArray(
                        "0000000000000000000000000000000000000000000000000000000000000001"
                                + "0000000000000000000000000000000000000000000000000000000000000002"
                                + "0000000000000000000000000000000000000000000000000000000000000003");
        Map<String, Object> param = new HashMap<>();
        param.put("type", "uint256");

        Object[] result = AbiDecoder.decodeArray(bytes, 0, param, 3);

        assertEquals(Arrays.asList("1", "2", "3"), result[0]);
    }

    @Test
    void it_should_expose_decode_dynamic_array_as_static() throws Exception {
        byte[] bytes =
                Numeric.hexStringToByteArray(
                        "0000000000000000000000000000000000000000000000000000000000000020"
                                + "0000000000000000000000000000000000000000000000000000000000000003"
                                + "000000000000000000000000000000000000000000000000000000000000000a"
                                + "0000000000000000000000000000000000000000000000000000000000000014"
                                + "000000000000000000000000000000000000000000000000000000000000001e");
        Map<String, Object> param = new HashMap<>();
        param.put("type", "uint256");

        Object[] result = AbiDecoder.decodeArray(bytes, 0, param, null);

        assertEquals(Arrays.asList("10", "20", "30"), result[0]);
    }

    @Test
    void it_should_expose_decode_static_tuple_as_static() throws Exception {
        byte[] bytes =
                Numeric.hexStringToByteArray(
                        "000000000000000000000000000000000000000000000000000000000000002a"
                                + "000000000000000000000000512f366d524157bcf734546eb29a6d687b762255");
        Map<String, Object> uintComponent = new HashMap<>();
        uintComponent.put("type", "uint256");
        uintComponent.put("name", "amount");
        Map<String, Object> addrComponent = new HashMap<>();
        addrComponent.put("type", "address");
        addrComponent.put("name", "recipient");
        Map<String, Object> param = new HashMap<>();
        param.put("components", Arrays.asList(uintComponent, addrComponent));

        Object[] result = AbiDecoder.decodeTuple(bytes, 0, param);

        Map<String, Object> tuple = (Map<String, Object>) result[0];
        assertEquals("42", tuple.get("amount"));
        assertEquals("0x512F366D524157BcF734546eB29a6d687B762255", tuple.get("recipient"));
    }

    @Test
    void it_should_throw_when_function_selector_is_not_found() {
        String unknownSelector = "deadbeef";

        Exception thrown =
                assertThrows(
                        Exception.class, () -> decoder.decodeFunctionData("0x" + unknownSelector));

        assertEquals("Function selector not found in ABI: " + unknownSelector, thrown.getMessage());
    }

    @Test
    void it_should_decode_vote_payload() throws Exception {
        String functionName = "vote";
        List<Object> args = Arrays.asList("0x512F366D524157BcF734546eB29a6d687B762255");
        String data = "0x6dd7d8ea000000000000000000000000512f366d524157bcf734546eb29a6d687b762255";

        Map<String, Object> decodedData = decoder.decodeFunctionData(data);

        Map<String, Object> expectedData = new HashMap<>();
        expectedData.put("functionName", functionName);
        expectedData.put("args", args);

        assertEquals(expectedData, decodedData);
    }

    @Test
    void it_should_decode_error_payload() throws Exception {
        assertEquals("CallerIsNotValidator", decoder.decodeError("cd03235e"));
    }

    @Test
    void it_should_decode_error_payload_with_hex_prefix() throws Exception {
        assertEquals("CallerIsNotValidator", decoder.decodeError("0xcd03235e"));
    }

    @Test
    void it_should_decode_error_with_parameters() throws Exception {
        String selector = stripSelector("InvalidRange(uint256,uint256)");

        assertEquals("InvalidRange", decoder.decodeError(selector));
    }

    @Test
    void it_should_throw_when_error_selector_is_not_found() {
        Exception thrown = assertThrows(Exception.class, () -> decoder.decodeError("123456ab"));

        assertEquals("Function selector not found in ABI: 123456ab", thrown.getMessage());
    }

    @Test
    void it_should_not_decode_function_selectors_as_errors() {
        String voteSelector = "6dd7d8ea";

        Exception thrown = assertThrows(Exception.class, () -> decoder.decodeError(voteSelector));

        assertEquals("Function selector not found in ABI: " + voteSelector, thrown.getMessage());
    }

    @Test
    void it_should_throw_when_there_is_no_data_for_the_parameters() {
        Exception thrown =
                assertThrows(Exception.class, () -> decoder.decodeFunctionData("0x6dd7d8ea"));

        assertEquals("No data to decode", thrown.getMessage());
    }

    @Test
    void it_should_decode_bools_from_a_custom_abi() throws Exception {
        Map<String, Object> decoded =
                customDecoder()
                        .decodeFunctionData(
                                customEncoder().encodeFunctionCall("setFlag", List.of(true)));

        assertEquals("setFlag", decoded.get("functionName"));
        assertEquals(List.of(true), decoded.get("args"));
    }

    @Test
    void it_should_decode_fixed_size_bytes_from_a_custom_abi() throws Exception {
        String value = "0x" + "ab".repeat(32);

        Map<String, Object> decoded =
                customDecoder()
                        .decodeFunctionData(
                                customEncoder()
                                        .encodeFunctionCall("setFixedBytes", List.of(value)));

        assertEquals(List.of(value), decoded.get("args"));
    }

    @Test
    void it_should_decode_fixed_size_arrays_from_a_custom_abi() throws Exception {
        Map<String, Object> decoded =
                customDecoder()
                        .decodeFunctionData(
                                customEncoder()
                                        .encodeFunctionCall(
                                                "setFixedNumbers", List.of(List.of(1, 2))));

        assertEquals(List.of(List.of("1", "2")), decoded.get("args"));
    }

    @Test
    void it_should_decode_static_tuples_from_a_custom_abi() throws Exception {
        Map<String, Object> entry = new HashMap<>();
        entry.put("account", "0x512F366D524157BcF734546eB29a6d687B762255");
        entry.put("amount", 7);

        Map<String, Object> decoded =
                customDecoder()
                        .decodeFunctionData(
                                customEncoder()
                                        .encodeFunctionCall("setStaticTuple", List.of(entry)));

        Map<String, Object> expected = new HashMap<>();
        expected.put("account", "0x512F366D524157BcF734546eB29a6d687B762255");
        expected.put("amount", "7");
        assertEquals(List.of(expected), decoded.get("args"));
    }

    @Test
    void it_should_decode_with_the_same_decoder_more_than_once() throws Exception {
        AbiDecoder multipaymentDecoder = new AbiDecoder(ContractAbiType.MULTIPAYMENT);
        String payload =
                TransactionEncoder.multiPayment(
                        List.of("0x512F366D524157BcF734546eB29a6d687B762255"),
                        List.of(BigInteger.ONE));

        Map<String, Object> first = multipaymentDecoder.decodeFunctionData(payload);
        Map<String, Object> second = multipaymentDecoder.decodeFunctionData(payload);

        assertEquals(first, second);
    }

    @Test
    void it_should_decode_a_non_ascii_string() throws Exception {
        assertEquals(List.of("h\u00e9llo"), roundTrip("setName", "h\u00e9llo"));
    }

    @Test
    void it_should_decode_a_dynamic_tuple() throws Exception {
        Map<String, Object> entry = new HashMap<>();
        entry.put("name", "ark");
        entry.put("amount", 1);

        Map<String, Object> expected = new HashMap<>();
        expected.put("name", "ark");
        expected.put("amount", "1");
        assertEquals(List.of(expected), roundTrip("setDynamicTuple", entry));
    }

    @Test
    void it_should_decode_fixed_and_dynamic_size_arrays_of_strings() throws Exception {
        assertEquals(List.of(List.of("a", "b")), roundTrip("setFixedNames", List.of("a", "b")));
        assertEquals(
                List.of(List.of("a", "bc", "")), roundTrip("setNames", List.of("a", "bc", "")));
    }

    @Test
    void it_should_decode_an_array_of_tuples() throws Exception {
        Map<String, Object> entry = new HashMap<>();
        entry.put("account", "0x512F366D524157BcF734546eB29a6d687B762255");
        entry.put("amount", 7);

        Map<String, Object> expected = new HashMap<>();
        expected.put("account", "0x512F366D524157BcF734546eB29a6d687B762255");
        expected.put("amount", "7");
        assertEquals(
                List.of(List.of(expected, expected)),
                roundTrip("setEntries", List.of(entry, entry)));
    }

    @Test
    void it_should_decode_values_after_a_fixed_size_array_or_static_tuple() throws Exception {
        Map<String, Object> entry = new HashMap<>();
        entry.put("account", "0x512F366D524157BcF734546eB29a6d687B762255");
        entry.put("amount", 7);

        List<Object> numbers =
                decode(
                        customEncoder()
                                .encodeFunctionCall(
                                        "setFixedNumbersAndFlag", List.of(List.of(1, 2), false)));
        List<Object> tuple =
                decode(
                        customEncoder()
                                .encodeFunctionCall(
                                        "setStaticTupleAndFlag", List.of(entry, false)));

        // A misread would land on a non-zero word and decode as true
        assertEquals(false, numbers.get(1));
        assertEquals(false, tuple.get(1));
    }

    @Test
    void it_should_throw_when_an_array_length_is_larger_than_the_data() {
        String payload =
                stripSelector("setNames(string[])")
                        + "0000000000000000000000000000000000000000000000000000000000000020"
                        + "000000000000000000000000000000000000000000000000000000007fffffff";

        Exception thrown =
                assertThrows(Exception.class, () -> customDecoder().decodeFunctionData(payload));

        assertEquals("Array length exceeds the data: 2147483647", thrown.getMessage());
    }

    @Test
    void it_should_throw_for_an_unsupported_type() {
        String selector = stripSelector("setUnsupported(fixed128x18)");

        Exception thrown =
                assertThrows(
                        Exception.class,
                        () -> customDecoder().decodeFunctionData(selector + "0".repeat(64)));

        assertEquals("Unsupported type: fixed128x18", thrown.getMessage());
    }

    private static List<Object> roundTrip(String function, Object value) throws Exception {
        return decode(customEncoder().encodeFunctionCall(function, List.of(value)));
    }

    private static List<Object> decode(String payload) throws Exception {
        return (List<Object>) customDecoder().decodeFunctionData(payload).get("args");
    }

    private static AbiDecoder customDecoder() throws Exception {
        return new AbiDecoder(ContractAbiType.CUSTOM, "abi/test-types.json");
    }

    private static AbiEncoder customEncoder() throws Exception {
        return new AbiEncoder(ContractAbiType.CUSTOM, "abi/test-types.json");
    }

    private String stripSelector(String signature) {
        String hash = org.web3j.crypto.Hash.sha3String(signature);
        return hash.startsWith("0x") ? hash.substring(2, 10) : hash.substring(0, 8);
    }
}
