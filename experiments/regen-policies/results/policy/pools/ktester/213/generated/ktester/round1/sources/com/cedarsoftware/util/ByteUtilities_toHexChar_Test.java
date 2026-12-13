package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ByteUtilities_toHexChar_Test {

    static Stream<Arguments> maskingValuesProvider() {
        return Stream.of(Arguments.of(-1, 'F'), Arguments.of(16, '0'), Arguments.of(255, 'F'), Arguments.of(12345, '9'), Arguments.of(-256, '0'));
    }

    static Stream<Arguments> lowerNibbleProvider() {
        return Stream.of(Arguments.of(0, '0', "Lowest nibble 0 should map to character '0'."), Arguments.of(1, '1', "Nibble 1 maps to character '1'."), Arguments.of(9, '9', "Nibble 9 maps to character '9'."), Arguments.of(10, 'A', "Nibble 10 maps to character 'A'."), Arguments.of(15, 'F', "Nibble 15 maps to character 'F'."));
    }

    static Stream<Arguments> maskingGreaterThan15Provider() {
        return Stream.of(Arguments.of(16, '0', "16 (0x10) masked with 0xF yields 0 → '0'."), Arguments.of(31, 'F', "31 (0x1F) masked yields 0xF → 'F'."), Arguments.of(255, 'F', "255 (0xFF) masked yields 0xF → 'F'."), Arguments.of(123456, '0', "123456 (0x1E240) masked yields 0x0 → '0'."));
    }

    static Stream<Arguments> maskingNegativeProvider() {
        return Stream.of(Arguments.of(-1, 'F', "-1 (0xFFFFFFFF) masked yields 0xF → 'F'."), Arguments.of(-16, '0', "-16 (0xFFFFFFF0) masked yields 0x0 → '0'."), Arguments.of(-255, '1', "-255 (0xFFFFFF01) masked yields 0x1 → '1'."));
    }

    static Stream<Arguments> edgeIntegerProvider() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE, 'F', "Integer.MAX_VALUE masked yields 0xF → 'F'."), Arguments.of(Integer.MIN_VALUE, '0', "Integer.MIN_VALUE masked yields 0x0 → '0'."));
    }

    static Stream<Arguments> positiveNonAlignedProvider() {
        return Stream.of(Arguments.of(17, '1', "17 (0x11) masked yields 0x1 → '1'."), Arguments.of(18, '2', "18 (0x12) masked yields 0x2 → '2'."), Arguments.of(26, 'A', "26 (0x1A) masked yields 0xA → 'A'."), Arguments.of(27, 'B', "27 (0x1B) masked yields 0xB → 'B'."), Arguments.of(30, 'E', "30 (0x1E) masked yields 0xE → 'E'."));
    }

    static Stream<Arguments> negativeVariedNibbleProvider() {
        return Stream.of(Arguments.of(-2, 'E', "-2 (0xFFFFFFFE) masked yields 0xE → 'E'."), Arguments.of(-3, 'D', "-3 (0xFFFFFFFD) masked yields 0xD → 'D'."), Arguments.of(-17, 'F', "-17 (0xFFFFFFEF) masked yields 0xF → 'F'."), Arguments.of(-18, 'E', "-18 (0xFFFFFFEE) masked yields 0xE → 'E'."), Arguments.of(-33, 'F', "-33 (0xFFFFFFDF) masked yields 0xF → 'F'."));
    }

    static Stream<Arguments> largePositiveProvider() {
        return Stream.of(Arguments.of(0x12345678, '8', "0x12345678 masked yields 0x8 → '8'."), Arguments.of(Integer.MAX_VALUE - 1, 'E', "Integer.MAX_VALUE‑1 masked yields 0xE → 'E'."), Arguments.of(Integer.MAX_VALUE - 2, 'D', "Integer.MAX_VALUE‑2 masked yields 0xD → 'D'."), Arguments.of(0x7FFFFF0F, 'F', "0x7FFFFF0F masked yields 0xF → 'F'."), Arguments.of(0x7FFFFF0A, 'A', "0x7FFFFF0A masked yields 0xA → 'A'."));
    }

    static Stream<Arguments> negativeExtremesProvider() {
        return Stream.of(Arguments.of(Integer.MIN_VALUE + 1, '1', "Integer.MIN_VALUE+1 masked yields 0x1 → '1'."), Arguments.of(Integer.MIN_VALUE + 2, '2', "Integer.MIN_VALUE+2 masked yields 0x2 → '2'."), Arguments.of(Integer.MIN_VALUE + 3, '3', "Integer.MIN_VALUE+3 masked yields 0x3 → '3'."), Arguments.of(Integer.MIN_VALUE + 15, 'F', "Integer.MIN_VALUE+15 masked yields 0xF → 'F'."), Arguments.of(Integer.MIN_VALUE + 16, '0', "Integer.MIN_VALUE+16 masked yields 0x0 → '0'."));
    }

    /**
     * Verify that the method returns the correct hexadecimal character for
     * values 0‑15 (the full range of a nibble). The expected characters are
     * taken from the HEX_ARRAY constant ("0123456789ABCDEF").
     */
    @Test
    void testToHexCharAllNibbles() {
        char[] expected = "0123456789ABCDEF".toCharArray();
        for (int i = 0; i < expected.length; i++) {
            char actual = ByteUtilities.toHexChar(i);
            assertEquals(expected[i], actual, "Incorrect hex char for value " + i);
        }
    }

    /**
     * Verify that values outside the 0‑15 range are correctly masked with
     * {@code 0xF}. The mask keeps only the low‑order four bits, so:
     * <ul>
     *   <li>-1  -> 0xF -> 'F'</li>
     *   <li>16  -> 0x0 -> '0'</li>
     *   <li>255 -> 0xF -> 'F'</li>
     *   <li>12345 -> 0x9 -> '9'</li>
     * </ul>
     */
    @ParameterizedTest
    @ValueSource(ints = { -1, 16, 255, 12345, -256 })
    void testToHexCharBitMask(int input) {
        int masked = input & 0xF;
        // recurse to the known correct path
        char expected = ByteUtilities.toHexChar(masked);
        char actual = ByteUtilities.toHexChar(input);
        assertEquals(expected, actual, "Bit‑masking failed for input " + input);
    }

    /**
     * Additional sanity check: ensure that the method never throws an
     * exception for any integer value.
     */
    @Test
    void testToHexCharNeverThrows() {
        for (int i = -1000; i <= 1000; i++) {
            // make it effectively final for the lambda
            final int value = i;
            assertDoesNotThrow(() -> ByteUtilities.toHexChar(value), "Exception thrown for input " + i);
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("lowerNibbleProvider")
    void testLowerNibbleMapping(int value, char expected, String description) {
        char actual = ByteUtilities.toHexChar(value);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("maskingGreaterThan15Provider")
    void testMaskingGreaterThan15(int value, char expected, String description) {
        char actual = ByteUtilities.toHexChar(value);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("maskingNegativeProvider")
    void testMaskingNegativeValues(int value, char expected, String description) {
        char actual = ByteUtilities.toHexChar(value);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("edgeIntegerProvider")
    void testEdgeIntegerValues(int value, char expected, String description) {
        char actual = ByteUtilities.toHexChar(value);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("positiveNonAlignedProvider")
    void testPositiveNonAlignedValues(int value, char expected, String description) {
        char actual = ByteUtilities.toHexChar(value);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("negativeVariedNibbleProvider")
    void testNegativeVariedNibble(int value, char expected, String description) {
        char actual = ByteUtilities.toHexChar(value);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("largePositiveProvider")
    void testLargePositiveIntegers(int value, char expected, String description) {
        char actual = ByteUtilities.toHexChar(value);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("negativeExtremesProvider")
    void testNegativeExtremes(int value, char expected, String description) {
        char actual = ByteUtilities.toHexChar(value);
        assertEquals(expected, actual, description);
    }
}
