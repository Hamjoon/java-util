package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ByteUtilities_encode_Test {

    // Sample data used by several tests
    private static final byte[] ARRAY_NEGATIVE = new byte[] { -1, 0 };

    private static final byte[] ARRAY_POSITIVE = new byte[] { 0x01, 0x23, 0x45, 0x67 };

    private static final String HEX_NEGATIVE = "FF00";

    private static final String HEX_POSITIVE = "01234567";

    /**
     * Provides all test cases described in the JSON matrix.
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the input byte array</li>
     *   <li>the expected hex string (or the fully‑qualified exception class name)</li>
     *   <li>a short description used as the display name</li>
     * </ul>
     */
    private static Stream<Arguments> encodeProvider() {
        return Stream.of(// Standard encoding
        Arguments.of(new byte[] {}, "", "Empty array → empty string"), Arguments.of(new byte[] { 0 }, "00", "Single zero byte"), Arguments.of(new byte[] { 15 }, "0F", "Single byte 0x0F"), Arguments.of(new byte[] { (byte) 240 }, "F0", "Single byte 0xF0"), Arguments.of(new byte[] { -1 }, "FF", "Single byte -1 (0xFF)"), Arguments.of(new byte[] { 0x12, 0x34, (byte) 0xAB, (byte) 0xCD }, "1234ABCD", "Mixed array {0x12,0x34,0xAB,0xCD}"), Arguments.of(new byte[] { 0x7F, (byte) 0x80 }, "7F80", "Boundary signed bytes 0x7F and 0x80"), // Null input handling
        Arguments.of(null, "java.lang.NullPointerException", "Null input should throw NPE"), // Leading zero preservation
        Arguments.of(new byte[] { 0, 1 }, "0001", "Leading zero byte"), Arguments.of(new byte[] { 0, 0 }, "0000", "All‑zero two‑byte array"), // Upper nibble boundary
        Arguments.of(new byte[] { 16 }, "10", "Byte 0x10 (high nibble non‑zero)"), // Alternating bit pattern
        Arguments.of(new byte[] { (byte) 0xAA, 0x55 }, "AA55", "Pattern 0xAA,0x55"), // Full range small sample
        Arguments.of(new byte[] { 0, 15, (byte) 240, -1 }, "000FF0FF", "Combination 0x00,0x0F,0xF0,0xFF"), // Large sequential array (10 bytes)
        Arguments.of(new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 }, "00010203040506070809", "Sequential bytes 0‑9"), // Negative values pattern
        Arguments.of(new byte[] { (byte) -128, (byte) -64, (byte) -32, (byte) -16, (byte) -8, (byte) -4, (byte) -2, (byte) -1 }, "80C0E0F0F8FCFEFF", "Negative half‑range pattern"), // Mixed signed/unsigned edge values
        Arguments.of(new byte[] { 0x7F, -1, 0, 1 }, "7FFF0001", "Mixed edge values"));
    }

    @Test
    void testEncodeTypicalArrays() {
        // Verify that positive and negative byte values are encoded correctly
        assertEquals(HEX_NEGATIVE, ByteUtilities.encode(ARRAY_NEGATIVE), "Encoding of negative byte values should match expected hex string");
        assertEquals(HEX_POSITIVE, ByteUtilities.encode(ARRAY_POSITIVE), "Encoding of positive byte values should match expected hex string");
    }

    @Test
    void testEncodeEmptyArray() {
        byte[] empty = new byte[0];
        assertEquals("", ByteUtilities.encode(empty), "Encoding an empty byte array should produce an empty string");
    }

    @Test
    void testEncodeDoesNotModifyInput() {
        byte[] original = new byte[] { 0x0A, 0x0B, 0x0C };
        byte[] copy = original.clone();
        // Call encode – the method must not alter the original array
        ByteUtilities.encode(original);
        assertArrayEquals(copy, original, "The encode method should not mutate the input byte array");
    }

    @Test
    void testEncodeNullThrowsNPE() {
        // The method does not guard against null; it should throw a NullPointerException
        assertThrows(NullPointerException.class, () -> ByteUtilities.encode(null), "Calling encode with a null argument should throw NullPointerException");
    }

    @Test
    void testEncodeLargeArrayPerformance() {
        // Build a relatively large array (e.g., 10 000 bytes) and ensure the result length is correct
        int size = 10_000;
        byte[] large = new byte[size];
        for (int i = 0; i < size; i++) {
            large[i] = (byte) (i & 0xFF);
        }
        String hex = ByteUtilities.encode(large);
        assertEquals(size * 2, hex.length(), "Hex string length should be exactly twice the number of input bytes");
        // Spot‑check first and last two characters
        assertEquals("00", hex.substring(0, 2));
        assertEquals("FF", hex.substring(hex.length() - 2));
    }

    /**
     * Executes the parameterised test cases.
     *
     * <p>If the expected value starts with {@code "java.lang."} we treat it as an
     * exception class name and assert that the call throws that exception.</p>
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("encodeProvider")
    void testEncodeParameterized(byte[] input, String expected, String description) {
        if (expected.startsWith("java.lang.")) {
            // Expected exception case
            Class<? extends Throwable> exClass;
            try {
                exClass = (Class<? extends Throwable>) Class.forName(expected);
            } catch (ClassNotFoundException e) {
                throw new AssertionError("Invalid exception class name in test data: " + expected, e);
            }
            assertThrows(exClass, () -> ByteUtilities.encode(input), "Expected " + expected + " for input: " + description);
        } else {
            // Normal encoding case
            assertEquals(expected, ByteUtilities.encode(input), "Encoding mismatch for case: " + description);
        }
    }
}