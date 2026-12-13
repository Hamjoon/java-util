package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ByteUtilities_isGzipped_Test {

    // {0x1F, 0x8B}
    private byte[] gzippedHeader;

    // {0x1F, 0x8B, 0x00, 0x01}
    private byte[] gzippedHeaderWithData;

    // {0x00, 0x00}
    private byte[] notGzipped;

    // {0x1F}
    private byte[] singleByte;

    // null reference
    private byte[] nullArray;

    @BeforeEach
    void setupBeforeEach() {
        gzippedHeader = new byte[] { (byte) 0x1F, (byte) 0x8B };
        gzippedHeaderWithData = new byte[] { (byte) 0x1F, (byte) 0x8B, 0x00, 0x01 };
        notGzipped = new byte[] { 0x00, 0x00 };
        singleByte = new byte[] { (byte) 0x1F };
        nullArray = null;
    }

    /**
     * Supplies the test data extracted from the JSON block in the task.
     *
     * <p>Each {@link Arguments} instance contains:
     * <ul>
     *   <li>the byte array to pass to {@code isGzipped}</li>
     *   <li>the expected boolean result</li>
     *   <li>a human‑readable description (used as the display name)</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> isGzippedCases() {
        return Stream.of(// null input – already covered by explicit test, but we keep it for completeness
        Arguments.of(null, false, "When the input array is null, the method should return false (first condition fails)."), // empty array
        Arguments.of(new byte[] {}, false, "An empty array has length < 2, so the method should return false."), // single‑byte array
        Arguments.of(new byte[] { 31 }, false, "Array length 1 (>=2 check fails) → false."), // first byte incorrect
        Arguments.of(new byte[] { 0, (byte) 0x8B }, false, "First byte is not 0x1F (31) → false."), // second byte incorrect
        Arguments.of(new byte[] { (byte) 0x1F, 0 }, false, "Second byte is not 0x8B (139) → false."), // exact gzip header
        Arguments.of(new byte[] { (byte) 0x1F, (byte) 0x8B }, true, "Exact gzip header (0x1F,0x8B) → true."), // longer array starting with gzip header
        Arguments.of(new byte[] { (byte) 0x1F, (byte) 0x8B, 0, 0, 0 }, true, "Longer array that starts with the gzip header should still return true."), // header not at the beginning
        Arguments.of(new byte[] { 0, (byte) 0x1F, (byte) 0x8B, 0 }, false, "Header not at the beginning (first two bytes are not 0x1F,0x8B) → false."), // signed representation of the header
        Arguments.of(new byte[] { 31, -117 }, true, "Byte values expressed using signed representation: 0x1F = 31, 0x8B = -117 in Java's signed byte. The method should still recognize the gzip header and return true."), // large array (>100) with correct header
        Arguments.of(new byte[] { // first few bytes (header + some data)
        31, // first few bytes (header + some data)
        (byte) 0x8B, // first few bytes (header + some data)
        127, // first few bytes (header + some data)
        -128, // first few bytes (header + some data)
        0, // first few bytes (header + some data)
        -1, // first few bytes (header + some data)
        55, // fill up to length 100+ (values are irrelevant after the first two)
        0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 91, 92, 93, 94, 95, 96, 97, 98, 99 }, true, "A large array (length > 100) that starts with the gzip header. The method should only inspect the first two bytes and return true regardless of the remaining data."), // header followed by extreme byte values
        Arguments.of(new byte[] { 31, (byte) 0x8B, 127, -128, 0, -1, 55 }, true, "Array with correct gzip header followed by extreme byte values (max 127, min -128, zero, and -1). The method should ignore subsequent bytes and return true."));
    }

    @Test
    void shouldReturnFalseWhenArrayIsNull() {
        assertFalse(ByteUtilities.isGzipped(nullArray), "isGzipped(null) must return false");
    }

    @Test
    void shouldReturnFalseWhenArrayLengthIsLessThanTwo() {
        assertFalse(ByteUtilities.isGzipped(singleByte), "Array with length 1 cannot be a GZIP stream");
    }

    @Test
    void shouldDetectExactGzipHeader() {
        assertTrue(ByteUtilities.isGzipped(gzippedHeader), "Exact GZIP header should be recognised");
    }

    @Test
    void shouldDetectGzipHeaderEvenWhenMoreDataFollows() {
        assertTrue(ByteUtilities.isGzipped(gzippedHeaderWithData), "GZIP header followed by arbitrary data should still be recognised");
    }

    @Test
    void shouldReturnFalseWhenFirstByteIsIncorrect() {
        byte[] wrongFirst = new byte[] { (byte) 0x00, (byte) 0x8B };
        assertFalse(ByteUtilities.isGzipped(wrongFirst), "Incorrect first byte should cause detection to fail");
    }

    @Test
    void shouldReturnFalseWhenSecondByteIsIncorrect() {
        byte[] wrongSecond = new byte[] { (byte) 0x1F, (byte) 0x00 };
        assertFalse(ByteUtilities.isGzipped(wrongSecond), "Incorrect second byte should cause detection to fail");
    }

    @Test
    void shouldReturnFalseWhenBothBytesAreIncorrect() {
        assertFalse(ByteUtilities.isGzipped(notGzipped), "Both bytes incorrect – should not be recognised as GZIP");
    }

    @Test
    void shouldHandleSignedByteValuesCorrectly() {
        // Java bytes are signed; -1 corresponds to 0xFF.
        byte[] signedArray = new byte[] { (byte) 0x1F, (byte) 0x8B, (byte) -1 };
        assertTrue(ByteUtilities.isGzipped(signedArray), "Method must correctly interpret signed byte values");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("isGzippedCases")
    void shouldEvaluateIsGzippedAccordingToSpecification(byte[] input, boolean expected, String description) {
        assertEquals(expected, ByteUtilities.isGzipped(input), description);
    }
}
