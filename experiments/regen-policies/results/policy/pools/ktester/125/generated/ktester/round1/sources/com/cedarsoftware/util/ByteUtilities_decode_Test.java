package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ByteUtilities_decode_Test {

    /* --------------------------------------------------------------------- */
    private static final byte[] ARRAY1 = new byte[] { (byte) 0xFF, (byte) 0x00 };

    private static final byte[] ARRAY2 = new byte[] { 0x01, 0x23, 0x45, 0x67 };

    private static final String STR1 = "FF00";

    private static final String STR2 = "01234567";

    private static Stream<Arguments> validHexProvider() {
        return Stream.of(Arguments.of("0F", new byte[] { 0x0F }), Arguments.of("deadbeef", new byte[] { (byte) 0xDE, (byte) 0xAD, (byte) 0xBE, (byte) 0xEF }), // additional cases already present in the original test suite
        Arguments.of("ABCDEF", new byte[] { (byte) 0xAB, (byte) 0xCD, (byte) 0xEF }), Arguments.of(STR1, ARRAY1), Arguments.of(STR2, ARRAY2), // lower‑case variant
        Arguments.of("ff00", ARRAY1), Arguments.of("AaBbCc", new byte[] { (byte) 0xAA, (byte) 0xBB, (byte) 0xCC }), Arguments.of("aBcDeF", new byte[] { (byte) 0xAB, (byte) 0xCD, (byte) 0xEF }));
    }

    private static Stream<Arguments> invalidHexProvider() {
        return Stream.of(// Both chars invalid → (-1*16)+(-1) = -17 (0xEF)
        Arguments.of("ZZ", new byte[] { (byte) 0xEF, (byte) 0xEF }), // First valid (0), second invalid (G) → (0*16)+(-1) = -1
        Arguments.of("0G", new byte[] { (byte) -1 }), // First invalid (g), second valid (0) → (-1*16)+0 = -16
        Arguments.of("g0", new byte[] { (byte) -16 }), // New‑line character is invalid
        Arguments.of("0\nF", new byte[] { (byte) -1 }));
    }

    private static Stream<Arguments> boundaryValuesProvider() {
        return Stream.of(Arguments.of("00", new byte[] { 0 }), // -128 in signed byte
        Arguments.of("7F", new byte[] { 0x7F }), // -1 in signed byte
        Arguments.of("80", new byte[] { (byte) 0x80 }), Arguments.of("FF", new byte[] { (byte) 0xFF }));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testConstructorIsPrivate() throws Exception {
        Class<?> clazz = ByteUtilities.class;
        assertTrue((clazz.getModifiers() & java.lang.reflect.Modifier.PRIVATE) != 0, "Constructor should be private");
        java.lang.reflect.Constructor<?> con = clazz.getDeclaredConstructor();
        assertTrue((con.getModifiers() & java.lang.reflect.Modifier.PRIVATE) != 0, "Declared constructor must be private");
        con.setAccessible(true);
        assertNotNull(con.newInstance(), "Instantiating via reflection should succeed (even though the class is a utility)");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDecodeValidHexStrings() {
        assertArrayEquals(ARRAY1, ByteUtilities.decode(STR1), "Decoding \"FF00\" should produce {0xFF,0x00}");
        assertArrayEquals(ARRAY2, ByteUtilities.decode(STR2), "Decoding \"01234567\" should produce {0x01,0x23,0x45,0x67}");
    }

    @Test
    void testDecodeLowerCaseHex() {
        // Hex strings are case‑insensitive; lower‑case should work the same
        assertArrayEquals(ARRAY1, ByteUtilities.decode("ff00"));
        assertArrayEquals(ARRAY2, ByteUtilities.decode("01234567"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDecodeOddLengthReturnsNull() {
        assertNull(ByteUtilities.decode("456"), "An odd‑length string should result in null");
        assertNull(ByteUtilities.decode("A"), "Single character (odd length) should result in null");
    }

    @Test
    void testDecodeInvalidHexCharacters() {
        // Character.digit returns -1 for non‑hex chars; the method does not guard against it.
        // The resulting byte will be ( -1 * 16 + -1 ) = -17 (0xEF) for each pair.
        byte[] expected = new byte[] { (byte) 0xEF, (byte) 0xEF };
        assertArrayEquals(expected, ByteUtilities.decode("ZZZZ"), "Non‑hex characters are interpreted as -1 by Character.digit");
    }

    @Test
    void testDecodeEmptyString() {
        assertArrayEquals(new byte[0], ByteUtilities.decode(""), "Empty string should decode to an empty byte array");
    }

    @Test
    void testDecodeNullInput() {
        // The original implementation does not check for null, so a NPE is expected.
        assertThrows(NullPointerException.class, () -> ByteUtilities.decode(null));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] decode(\"{0}\") → {1}")
    @MethodSource("boundaryValuesProvider")
    void testDecodeBoundaryByteValues(String hex, byte[] expected) {
        assertArrayEquals(expected, ByteUtilities.decode(hex), () -> "Boundary value test failed for input \"" + hex + "\"");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDecodeLargeEvenLengthHexString() {
        // Build a string consisting of 1000 'A' characters ("AA" repeated 500 times)
        StringBuilder sb = new StringBuilder(1000);
        for (int i = 0; i < 1000; i++) {
            sb.append('A');
        }
        String largeHex = sb.toString();
        byte[] result = ByteUtilities.decode(largeHex);
        assertNotNull(result, "Result should not be null for a valid even‑length string");
        assertEquals(500, result.length, "Decoded array length should be 500 bytes");
        // Each pair "AA" → 0xAA → -86 as a signed byte
        byte expectedByte = (byte) 0xAA;
        for (int i = 0; i < result.length; i++) {
            assertEquals(expectedByte, result[i], "Byte at index " + i + " does not match expected value -86");
        }
    }
}
