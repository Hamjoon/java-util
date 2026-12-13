package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import java.util.List;
import java.util.Arrays;

class ByteUtilities_isGzipped_Test {

    /**
     * Helper that converts a list of integers (which may be out of the byte range)
     *  into a byte array using Java's implicit narrowing cast.
     */
    private static byte[] toByteArray(List<Integer> ints) {
        byte[] arr = new byte[ints.size()];
        for (int i = 0; i < ints.size(); i++) {
            // explicit cast mirrors the method's behaviour
            arr[i] = (byte) ints.get(i).intValue();
        }
        return arr;
    }

    static Stream<Arguments> validGzipHeaderProvider() {
        return Stream.of(Arguments.of("First two bytes match the GZIP magic numbers (0x1F, 0x8B); method should return true.", Arrays.asList(31, 139, 8), true), Arguments.of("GZIP magic numbers are present at the start of a longer array; method should still return true.", Arrays.asList(31, 139, 0, 0, 0), true));
    }

    static Stream<Arguments> invalidHeaderProvider() {
        return Stream.of(Arguments.of("First byte correct (0x1F) but second byte differs; should return false.", Arrays.asList(31, 0), false), Arguments.of("First byte differs while second byte matches 0x8B; should return false.", Arrays.asList(0, 139), false), Arguments.of("Both bytes differ from the GZIP signature; should return false.", Arrays.asList(0, 0), false));
    }

    static Stream<Arguments> exactLengthValidProvider() {
        return Stream.of(Arguments.of("Array length is exactly 2 and contains the GZIP magic numbers (0x1F, 0x8B); should return true.", Arrays.asList(31, 139), true));
    }

    static Stream<Arguments> signedByteProvider() {
        return Stream.of(Arguments.of("Second byte expressed as signed value -117 (0x8B); should still be recognised as gzipped.", Arrays.asList(31, -117), true), Arguments.of("Both bytes are signed values that do not match the GZIP signature; should return false.", Arrays.asList(-1, -117), false));
    }

    static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(Arguments.of("First element 256 casts to (byte)0, breaking the GZIP magic number check; should return false.", Arrays.asList(256, 139), false), Arguments.of("Second element 300 casts to (byte)44, not 0x8B; should return false.", Arrays.asList(31, 300), false));
    }

    static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of("Array length is 1; accessing bytes[1] throws ArrayIndexOutOfBoundsException.", Arrays.asList(31), ArrayIndexOutOfBoundsException.class), Arguments.of("Empty array; method attempts to read bytes[0] and bytes[1] and throws ArrayIndexOutOfBoundsException.", Arrays.asList(), ArrayIndexOutOfBoundsException.class), Arguments.of("Null argument; dereferencing bytes triggers NullPointerException.", null, NullPointerException.class));
    }

    @Test
    @DisplayName("isGzipped returns true for a valid GZIP header")
    void shouldReturnTrueWhenHeaderIsGzip() {
        // given
        byte[] gzipped = new byte[] { (byte) 0x1f, (byte) 0x8b, 0x00, 0x01 };
        // when
        boolean result = ByteUtilities.isGzipped(gzipped);
        // then
        assertTrue(result, "Byte array with GZIP magic numbers should be recognised as gzipped");
    }

    @Test
    @DisplayName("isGzipped returns false when the header does not match GZIP magic numbers")
    void shouldReturnFalseWhenHeaderIsNotGzip() {
        // given
        byte[] notGzipped = new byte[] { (byte) 0x00, (byte) 0x00, 0x01, 0x02 };
        // when
        boolean result = ByteUtilities.isGzipped(notGzipped);
        // then
        assertFalse(result, "Byte array without GZIP magic numbers should not be recognised as gzipped");
    }

    @Test
    @DisplayName("isGzipped throws NullPointerException for a null argument")
    void shouldThrowNpeWhenInputIsNull() {
        // given
        byte[] nullArray = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ByteUtilities.isGzipped(nullArray), "Calling isGzipped with null should throw NullPointerException");
    }

    @Test
    @DisplayName("isGzipped throws ArrayIndexOutOfBoundsException for arrays shorter than 2 bytes")
    void shouldThrowArrayIndexOutOfBoundsWhenArrayTooShort() {
        // given
        // only one byte
        byte[] tooShort = new byte[] { (byte) 0x1f };
        // when / then
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ByteUtilities.isGzipped(tooShort), "Calling isGzipped with an array shorter than 2 bytes should throw ArrayIndexOutOfBoundsException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validGzipHeaderProvider")
    @DisplayName("Valid GZIP header scenarios")
    void shouldReturnTrueForValidHeaders(String description, List<Integer> input, boolean expected) {
        byte[] bytes = toByteArray(input);
        boolean actual = ByteUtilities.isGzipped(bytes);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidHeaderProvider")
    @DisplayName("Invalid GZIP header scenarios")
    void shouldReturnFalseForInvalidHeaders(String description, List<Integer> input, boolean expected) {
        byte[] bytes = toByteArray(input);
        boolean actual = ByteUtilities.isGzipped(bytes);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exactLengthValidProvider")
    @DisplayName("Exact length (2‑byte) valid header")
    void shouldReturnTrueForExactLengthHeader(String description, List<Integer> input, boolean expected) {
        byte[] bytes = toByteArray(input);
        boolean actual = ByteUtilities.isGzipped(bytes);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("signedByteProvider")
    @DisplayName("Signed byte literals handling")
    void shouldHandleSignedByteLiterals(String description, List<Integer> input, boolean expected) {
        byte[] bytes = toByteArray(input);
        boolean actual = ByteUtilities.isGzipped(bytes);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("outOfRangeProvider")
    @DisplayName("Implicit casting of out‑of‑range int values to byte")
    void shouldTreatOutOfRangeValuesAsCastedBytes(String description, List<Integer> input, boolean expected) {
        byte[] bytes = toByteArray(input);
        boolean actual = ByteUtilities.isGzipped(bytes);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionProvider")
    @DisplayName("Exception handling for malformed inputs")
    void shouldThrowExpectedException(String description, List<Integer> input, Class<? extends Throwable> expectedException) {
        byte[] bytes = (input == null) ? null : toByteArray(input);
        assertThrows(expectedException, () -> ByteUtilities.isGzipped(bytes), description);
    }
}
