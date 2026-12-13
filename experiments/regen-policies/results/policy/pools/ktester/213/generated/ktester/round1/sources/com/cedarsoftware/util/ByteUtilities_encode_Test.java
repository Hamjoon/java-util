package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ByteUtilities_encode_Test {

    private static byte[] emptyArray;

    private static String emptyString;

    private static byte[] singleByteArray;

    private static String singleByteString;

    private static byte[] multiByteArray;

    private static String multiByteString;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise data that is shared across all tests
        emptyArray = new byte[0];
        emptyString = "";
        singleByteArray = new byte[] { (byte) 0xAB };
        singleByteString = "AB";
        multiByteArray = new byte[] { (byte) 0x00, (byte) 0xFF, (byte) 0x10, (byte) 0x7F };
        multiByteString = "00FF107F";
    }

    /**
     * Provides a stream of arguments for the basic encoding scenarios.
     * Each argument consists of:
     *   - a byte array (may be empty, single‑byte or multi‑byte)
     *   - the expected hexadecimal string
     *   - a short description used only for readability in the test name.
     */
    private static Stream<Arguments> basicEncodeProvider() {
        return Stream.of(// empty array
        Arguments.of(new byte[] {}, "", "empty array"), // single zero byte
        Arguments.of(new byte[] { 0 }, "00", "single zero byte"), // single byte 0x0F
        Arguments.of(new byte[] { 0x0F }, "0F", "single byte low nibble only"), // single byte 0xF0
        Arguments.of(new byte[] { (byte) 0xF0 }, "F0", "single byte high nibble only"), // negative byte -1 => 0xFF
        Arguments.of(new byte[] { (byte) -1 }, "FF", "negative byte -1"), // mixed array (positive, negative, zero)
        Arguments.of(new byte[] { 0x12, (byte) 0xAB, 0x00, (byte) 0x80 }, "12AB0080", "mixed values"));
    }

    private static Stream<Arguments> singleByteEdgeProvider() {
        return Stream.of(Arguments.of((byte) 0x0A, "0A"), // -96 == 0xA0
        Arguments.of((byte) -96, "A0"), Arguments.of(Byte.MAX_VALUE, "7F"), Arguments.of(Byte.MIN_VALUE, "80"));
    }

    private static Stream<Arguments> duplicateValuesProvider() {
        return Stream.of(Arguments.of(new byte[] { 5, 5, 5 }, "050505"), Arguments.of(new byte[] { 0, 0, 0, 0 }, "00000000"));
    }

    @Test
    void encodeEmptyArray_returnsEmptyString() {
        // given
        byte[] input = emptyArray;
        // when
        String result = ByteUtilities.encode(input);
        // then
        assertEquals(emptyString, result);
    }

    @Test
    void encodeSingleByte_returnsCorrectHex() {
        // given
        byte[] input = singleByteArray;
        // when
        String result = ByteUtilities.encode(input);
        // then
        assertEquals(singleByteString, result);
    }

    @Test
    void encodeMultipleBytes_returnsCorrectHex() {
        // given
        byte[] input = multiByteArray;
        // when
        String result = ByteUtilities.encode(input);
        // then
        assertEquals(multiByteString, result);
    }

    @Test
    void encodeAllByteValues_consistencyCheck() {
        // given
        byte[] allValues = new byte[256];
        for (int i = 0; i < 256; i++) {
            allValues[i] = (byte) i;
        }
        // when
        String hex = ByteUtilities.encode(allValues);
        // then
        assertEquals(512, hex.length(), "Hex string length should be twice the byte array length");
        // Spot‑check first and last two characters
        assertEquals("00", hex.substring(0, 2));
        assertEquals("FF", hex.substring(hex.length() - 2));
    }

    @ParameterizedTest(name = "encode({2}) → \"{1}\"")
    @MethodSource("basicEncodeProvider")
    void encode_basicScenarios(byte[] input, String expected, String description) {
        // when
        String result = ByteUtilities.encode(input);
        // then
        assertEquals(expected, result, "Failed for case: " + description);
    }

    /**
     * Tests that a {@code null} argument causes a {@link NullPointerException}.
     * The method does not guard against null, so the NPE is expected.
     */
    @Test
    void encode_nullArray_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ByteUtilities.encode(null), "Encoding a null array should throw NullPointerException");
    }

    /**
     * Verifies that the returned string is independent of later modifications
     * to the original array (immutability guarantee).
     */
    @Test
    void encode_arrayImmutability() {
        byte[] mutable = new byte[] { 1, 2, 3 };
        String encoded = ByteUtilities.encode(mutable);
        // mutate the original array after encoding
        mutable[0] = 9;
        mutable[1] = 9;
        mutable[2] = 9;
        // the previously obtained string must stay unchanged
        assertEquals("010203", encoded, "Encoded string must not reflect later changes to the input array");
    }

    /**
     * Edge values for a single byte – verifies handling of the full signed byte range.
     */
    @ParameterizedTest(name = "encode single byte {0} → \"{1}\"")
    @MethodSource("singleByteEdgeProvider")
    void encode_singleByteEdgeValues(byte value, String expected) {
        String result = ByteUtilities.encode(new byte[] { value });
        assertEquals(expected, result);
    }

    /**
     * Duplicate values – each element must be processed independently.
     */
    @ParameterizedTest(name = "encode duplicate values {0} → \"{1}\"")
    @MethodSource("duplicateValuesProvider")
    void encode_duplicateValues(byte[] input, String expected) {
        assertEquals(expected, ByteUtilities.encode(input));
    }

    /**
     * Large zero‑filled array (2048 bytes). Checks that the method scales
     * and that the result length is exactly twice the input length.
     */
    @Test
    void encode_largeZeroFilledArray() {
        // given
        // all elements default to 0
        byte[] zeros = new byte[2048];
        // when
        String hex = ByteUtilities.encode(zeros);
        // then
        assertEquals(4096, hex.length(), "Hex string length must be twice the byte array length");
        assertTrue(hex.matches("(00)+"), "All characters must be \"00\" pairs");
    }

    /**
     * Full range of 256 distinct byte values (0‑255). The expected string is
     * the concatenation of each value's two‑digit uppercase hexadecimal representation.
     */
    @Test
    void encode_fullByteRange() {
        // given
        byte[] all = new byte[256];
        for (int i = 0; i < 256; i++) {
            all[i] = (byte) i;
        }
        // when
        String hex = ByteUtilities.encode(all);
        // then
        assertEquals(512, hex.length(), "Result length must be 512 characters");
        // verify the first few and last few characters
        assertEquals("000102030405060708090A0B0C0D0E0F", hex.substring(0, 32));
        assertEquals("F0F1F2F3F4F5F6F7F8F9FAFBFCFDFEFF", hex.substring(480));
    }
}