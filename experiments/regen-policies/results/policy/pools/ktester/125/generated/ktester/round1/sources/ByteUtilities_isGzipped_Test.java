package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ByteUtilities_isGzipped_Test {

    static Stream<Arguments> sizeLessThanTwoProvider() {
        return Stream.of(// null array – ArrayUtilities.size(null) is expected to be 0
        Arguments.of(null, false, "Null array should be treated as size 0, which is less than the minimum GZIP header size, therefore returns false."), // empty array
        Arguments.of(new byte[0], false, "Empty array (length 0) is smaller than the required 2‑byte header, method returns false."), // single‑byte array
        Arguments.of(new byte[] { 0x00 }, false, "Array of length 1 is insufficient for a GZIP header, method returns false."));
    }

    static Stream<Arguments> validGzipHeaderProvider() {
        return Stream.of(Arguments.of(new byte[] { (byte) 0x1F, (byte) 0x8B }, true, "Exact two‑byte GZIP signature (0x1f, 0x8b) should be recognized as gzipped."));
    }

    static Stream<Arguments> invalidFirstByteProvider() {
        return Stream.of(Arguments.of(new byte[] { 0x00, (byte) 0x8B }, false, "First byte differs from 0x1f while second byte matches; method must return false."));
    }

    static Stream<Arguments> invalidSecondByteProvider() {
        return Stream.of(Arguments.of(new byte[] { (byte) 0x1F, 0x00 }, false, "Second byte differs from 0x8b while first byte matches; method must return false."));
    }

    static Stream<Arguments> bothBytesInvalidProvider() {
        return Stream.of(Arguments.of(new byte[] { 0x00, 0x00 }, false, "Neither byte matches the GZIP signature; method must return false."));
    }

    static Stream<Arguments> longerArrayValidHeaderProvider() {
        return Stream.of(Arguments.of(new byte[] { (byte) 0x1F, (byte) 0x8B, 0x00, 0x01, 0x02, 0x03 }, true, "Array longer than two bytes but starting with the correct GZIP header should be recognized as gzipped."));
    }

    static Stream<Arguments> longerArrayInvalidHeaderProvider() {
        return Stream.of(Arguments.of(new byte[] { 0x00, 0x00, (byte) 0x1F, (byte) 0x8B }, false, "Even if the GZIP signature appears later, the method only checks the first two bytes, so it must return false."));
    }

    @Test
    void shouldReturnTrueWhenByteArrayStartsWithGzipSignature() {
        // GZIP magic numbers: 0x1f, 0x8b
        byte[] gzipped = new byte[] { (byte) 0x1f, (byte) 0x8b, 0x00, 0x01 };
        assertTrue(ByteUtilities.isGzipped(gzipped), "Byte array beginning with 0x1f,0x8b must be recognised as gzipped");
    }

    @Test
    void shouldReturnFalseWhenArrayIsShorterThanTwoBytes() {
        byte[] empty = new byte[0];
        byte[] single = new byte[] { (byte) 0x1f };
        assertFalse(ByteUtilities.isGzipped(empty), "Empty array cannot be gzipped");
        assertFalse(ByteUtilities.isGzipped(single), "Single‑byte array cannot be gzipped");
    }

    @Test
    void shouldReturnFalseWhenFirstTwoBytesDoNotMatchGzipSignature() {
        byte[] notGzipped1 = new byte[] { (byte) 0x00, (byte) 0x00 };
        byte[] notGzipped2 = new byte[] { (byte) 0x1f, (byte) 0x00 };
        byte[] notGzipped3 = new byte[] { (byte) 0x00, (byte) 0x8b };
        assertFalse(ByteUtilities.isGzipped(notGzipped1));
        assertFalse(ByteUtilities.isGzipped(notGzipped2));
        assertFalse(ByteUtilities.isGzipped(notGzipped3));
    }

    @Test
    void shouldHandleNullArrayGracefully() {
        // ArrayUtilities.size(null) is expected to return 0, so the method should return false
        assertFalse(ByteUtilities.isGzipped(null), "Null array should be treated as not gzipped");
    }

    /**
     * Group: "Size less than 2"
     * Verifies that arrays with length < 2 (including {@code null}) are not
     * considered gzipped.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("sizeLessThanTwoProvider")
    void shouldReturnFalseWhenArraySizeIsLessThanTwo(byte[] input, boolean expected, String description) {
        assertEquals(expected, ByteUtilities.isGzipped(input), description);
    }

    /**
     * Group: "Valid GZIP header"
     * The exact two‑byte GZIP signature must be recognised as gzipped.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validGzipHeaderProvider")
    void shouldReturnTrueForExactGzipSignature(byte[] input, boolean expected, String description) {
        assertEquals(expected, ByteUtilities.isGzipped(input), description);
    }

    /**
     * Group: "Invalid first byte"
     * First byte differs from 0x1F while second matches – should be false.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidFirstByteProvider")
    void shouldReturnFalseWhenFirstByteIsInvalid(byte[] input, boolean expected, String description) {
        assertEquals(expected, ByteUtilities.isGzipped(input), description);
    }

    /**
     * Group: "Invalid second byte"
     * Second byte differs from 0x8B while first matches – should be false.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidSecondByteProvider")
    void shouldReturnFalseWhenSecondByteIsInvalid(byte[] input, boolean expected, String description) {
        assertEquals(expected, ByteUtilities.isGzipped(input), description);
    }

    /**
     * Group: "Both bytes invalid"
     * Neither byte matches the GZIP signature – should be false.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("bothBytesInvalidProvider")
    void shouldReturnFalseWhenBothHeaderBytesAreInvalid(byte[] input, boolean expected, String description) {
        assertEquals(expected, ByteUtilities.isGzipped(input), description);
    }

    /**
     * Group: "Longer array with valid header"
     * Arrays longer than two bytes that start with the correct header must be true.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("longerArrayValidHeaderProvider")
    void shouldReturnTrueWhenLongerArrayStartsWithValidHeader(byte[] input, boolean expected, String description) {
        assertEquals(expected, ByteUtilities.isGzipped(input), description);
    }

    /**
     * Group: "Longer array with invalid header"
     * The method only checks the first two bytes; a valid signature later must be ignored.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("longerArrayInvalidHeaderProvider")
    void shouldReturnFalseWhenHeaderIsNotAtStart(byte[] input, boolean expected, String description) {
        assertEquals(expected, ByteUtilities.isGzipped(input), description);
    }
}
