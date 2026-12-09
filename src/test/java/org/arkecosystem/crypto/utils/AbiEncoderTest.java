package org.arkecosystem.crypto.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.arkecosystem.crypto.enums.ContractAbiType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.web3j.crypto.Hash;

class AbiEncoderTest {

    private static final String ADDRESS = "0x512F366D524157BcF734546eB29a6d687B762255";

    private AbiEncoder encoder;

    private AbiEncoder typesEncoder;

    @BeforeEach
    void setUp() throws Exception {
        encoder = new AbiEncoder();
        typesEncoder = new AbiEncoder(ContractAbiType.CUSTOM, "abi/test-types.json");
    }

    @Test
    void it_should_encode_vote_function_call() throws Exception {
        String functionName = "vote";
        List<Object> args = Arrays.asList("0x512F366D524157BcF734546eB29a6d687B762255");
        String expectedEncodedData =
                "0x6dd7d8ea000000000000000000000000512f366d524157bcf734546eb29a6d687b762255";

        String encodedData = encoder.encodeFunctionCall(functionName, args);

        assertEquals(expectedEncodedData, encodedData);
    }

    @Test
    void it_should_encode_a_function_call_without_arguments() throws Exception {
        assertEquals("0x3174b689", encoder.encodeFunctionCall("unvote"));
    }

    @Test
    void it_should_throw_when_the_function_is_not_in_the_abi() {
        Exception error =
                assertThrows(Exception.class, () -> encoder.encodeFunctionCall("missing"));

        assertEquals("Function not found in ABI: missing", error.getMessage());
    }

    @Test
    void it_should_throw_when_no_function_matches_the_argument_count() {
        Exception error = assertThrows(Exception.class, () -> encoder.encodeFunctionCall("vote"));

        assertEquals("Function with matching arguments not found in ABI: vote", error.getMessage());
    }

    @Test
    void it_should_use_the_only_function_when_no_function_name_is_given() throws Exception {
        AbiEncoder singleFunctionEncoder =
                new AbiEncoder(ContractAbiType.CUSTOM, "abi/single-function.json");

        assertEquals(
                call("setFlag(bool)", word("1")),
                singleFunctionEncoder.encodeFunctionCall(null, args(true)));
    }

    @Test
    void it_should_throw_when_no_function_name_is_given_and_the_abi_has_multiple_functions() {
        Exception error =
                assertThrows(
                        Exception.class, () -> typesEncoder.encodeFunctionCall(null, args(true)));

        assertEquals(
                "Function name is not provided and ABI has multiple functions", error.getMessage());
    }

    @Test
    void it_should_throw_for_an_invalid_address() {
        Exception error =
                assertThrows(
                        Exception.class, () -> encoder.encodeFunctionCall("vote", args("0x1")));

        assertEquals("Invalid address: 0x1", error.getMessage());
    }

    @Test
    void it_should_encode_bools() throws Exception {
        assertEquals(
                call("setFlag(bool)", word("1")),
                typesEncoder.encodeFunctionCall("setFlag", args(true)));
        assertEquals(
                call("setFlag(bool)", word("0")),
                typesEncoder.encodeFunctionCall("setFlag", args(false)));
    }

    @Test
    void it_should_encode_unsigned_numbers_from_any_numeric_value() throws Exception {
        String expected = call("setNumber(uint256)", word("ff"));

        assertEquals(
                expected,
                typesEncoder.encodeFunctionCall("setNumber", args(BigInteger.valueOf(255))));
        assertEquals(expected, typesEncoder.encodeFunctionCall("setNumber", args(255)));
        assertEquals(expected, typesEncoder.encodeFunctionCall("setNumber", args("255")));
    }

    @Test
    void it_should_throw_for_a_non_numeric_number_value() {
        Exception error =
                assertThrows(
                        Exception.class,
                        () -> typesEncoder.encodeFunctionCall("setNumber", args(true)));

        assertEquals("Invalid number value", error.getMessage());
    }

    @Test
    void it_should_throw_for_a_negative_unsigned_number() {
        Exception error =
                assertThrows(
                        Exception.class,
                        () -> typesEncoder.encodeFunctionCall("setNumber", args(-1)));

        assertEquals("Negative value provided for unsigned integer type", error.getMessage());
    }

    @Test
    void it_should_encode_signed_numbers_using_twos_complement() throws Exception {
        assertEquals(
                call("setSigned(int256)", word("5")),
                typesEncoder.encodeFunctionCall("setSigned", args(5)));
        assertEquals(
                call("setSigned(int256)", "f".repeat(64)),
                typesEncoder.encodeFunctionCall("setSigned", args(-1)));
    }

    @Test
    void it_should_not_pad_a_string_that_fills_a_whole_word() throws Exception {
        String name = "a".repeat(32);

        assertEquals(
                call("setName(string)", word("20") + word("20") + "61".repeat(32)),
                typesEncoder.encodeFunctionCall("setName", args(name)));
    }

    @Test
    void it_should_encode_a_non_ascii_string_by_its_utf8_byte_length() throws Exception {
        // 5 characters but 6 UTF-8 bytes
        String name = "h\u00e9llo";

        assertEquals(
                call("setName(string)", word("20") + word("6") + padRight("68c3a96c6c6f")),
                typesEncoder.encodeFunctionCall("setName", args(name)));
    }

    @Test
    void it_should_encode_fixed_size_bytes() throws Exception {
        String value = "0x" + "ab".repeat(32);

        assertEquals(
                call("setFixedBytes(bytes32)", "ab".repeat(32)),
                typesEncoder.encodeFunctionCall("setFixedBytes", args(value)));
    }

    @Test
    void it_should_throw_when_fixed_size_bytes_have_the_wrong_length() {
        Exception error =
                assertThrows(
                        Exception.class,
                        () -> typesEncoder.encodeFunctionCall("setFixedBytes", args("0xabcd")));

        assertEquals("Bytes size mismatch: expected 32, got 2", error.getMessage());
    }

    @Test
    void it_should_encode_a_static_tuple_inline() throws Exception {
        Map<String, Object> entry = new HashMap<>();
        entry.put("account", ADDRESS);
        entry.put("amount", 1);

        assertEquals(
                call(
                        "setStaticTuple((address,uint256))",
                        word("512f366d524157bcf734546eb29a6d687b762255") + word("1")),
                typesEncoder.encodeFunctionCall("setStaticTuple", args(entry)));
    }

    @Test
    void it_should_encode_a_dynamic_tuple_by_offset() throws Exception {
        Map<String, Object> entry = new HashMap<>();
        entry.put("name", "ark");
        entry.put("amount", 1);

        assertEquals(
                call(
                        "setDynamicTuple((string,uint256))",
                        word("20") + word("40") + word("1") + word("3") + padRight("61726b")),
                typesEncoder.encodeFunctionCall("setDynamicTuple", args(entry)));
    }

    @Test
    void it_should_encode_an_array_of_tuples() throws Exception {
        Map<String, Object> entry = new HashMap<>();
        entry.put("account", ADDRESS);
        entry.put("amount", 7);

        assertEquals(
                call(
                        "setEntries((address,uint256)[])",
                        word("20")
                                + word("1")
                                + word("512f366d524157bcf734546eb29a6d687b762255")
                                + word("7")),
                typesEncoder.encodeFunctionCall("setEntries", args(Arrays.asList(entry))));
    }

    @Test
    void it_should_throw_when_a_tuple_value_is_not_a_map() {
        Exception error =
                assertThrows(
                        Exception.class,
                        () -> typesEncoder.encodeFunctionCall("setStaticTuple", args("value")));

        assertEquals("Tuple value must be a Map", error.getMessage());
    }

    @Test
    void it_should_throw_when_a_tuple_component_is_missing() {
        Map<String, Object> entry = new HashMap<>();
        entry.put("account", ADDRESS);

        Exception error =
                assertThrows(
                        Exception.class,
                        () -> typesEncoder.encodeFunctionCall("setStaticTuple", args(entry)));

        assertEquals("Tuple value missing component: amount", error.getMessage());
    }

    @Test
    void it_should_encode_a_fixed_size_array_of_static_values_inline() throws Exception {
        assertEquals(
                call("setFixedNumbers(uint256[2])", word("1") + word("2")),
                typesEncoder.encodeFunctionCall("setFixedNumbers", args(Arrays.asList(1, 2))));
    }

    @Test
    void it_should_encode_a_fixed_size_array_of_dynamic_values_by_offset() throws Exception {
        assertEquals(
                call(
                        "setFixedNames(string[2])",
                        word("20")
                                + word("40")
                                + word("80")
                                + word("1")
                                + padRight("61")
                                + word("1")
                                + padRight("62")),
                typesEncoder.encodeFunctionCall("setFixedNames", args(Arrays.asList("a", "b"))));
    }

    @Test
    void it_should_throw_when_an_array_value_is_not_a_list() {
        Exception error =
                assertThrows(
                        Exception.class,
                        () -> typesEncoder.encodeFunctionCall("setFixedNumbers", args(1)));

        assertEquals("Invalid array value", error.getMessage());
    }

    @Test
    void it_should_throw_when_a_fixed_size_array_has_the_wrong_length() {
        Exception error =
                assertThrows(
                        Exception.class,
                        () ->
                                typesEncoder.encodeFunctionCall(
                                        "setFixedNumbers", args(Collections.singletonList(1))));

        assertEquals("Array length mismatch", error.getMessage());
    }

    @Test
    void it_should_throw_for_an_unsupported_type() {
        Exception error =
                assertThrows(
                        Exception.class,
                        () -> typesEncoder.encodeFunctionCall("setUnsupported", args(1)));

        assertEquals("Invalid ABI type: fixed128x18", error.getMessage());
    }

    private static List<Object> args(Object value) {
        return Collections.singletonList(value);
    }

    private static String call(String signature, String data) {
        return "0x" + Hash.sha3String(signature).substring(2, 10) + data;
    }

    private static String word(String hex) {
        return "0".repeat(64 - hex.length()) + hex;
    }

    private static String padRight(String hex) {
        return hex + "0".repeat(64 - hex.length());
    }
}
