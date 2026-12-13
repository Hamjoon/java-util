package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Modifier;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ByteUtilities_decode_Test {

    /**
     * Sample data used by several tests.
     */
    private static final byte[] ARRAY1 = new byte[] { (byte) 0xFF, (byte) 0x00 };

    private static final byte[] ARRAY2 = new byte[] { 0x01, 0x23, 0x45, 0x67 };

    private static final String HEX1_UPPER = "FF00";

    private static final String HEX2_UPPER = "01234567";

    private static final String HEX1_LOWER = "ff00";

    private static Stream<Arguments> validHexProvider() {
        return Stream.of(// Empty string → empty array
        arguments("", new byte[] {}), // Simple single‑byte values
        arguments("00", new byte[] { 0 }), // -1 as signed byte
        arguments("FF", new byte[] { (byte) 0xFF }), arguments("0A", new byte[] { 0x0A }), // -96 as signed byte
        arguments("a0", new byte[] { (byte) 0xA0 }), // Multiple bytes
        arguments("123456", new byte[] { 0x12, 0x34, 0x56 }), arguments("abcdef", new byte[] { (byte) 0xAB, (byte) 0xCD, (byte) 0xEF }), arguments("AaBbCc", new byte[] { (byte) 0xAA, (byte) 0xBB, (byte) 0xCC }), // Full nibble range (0x00 … 0x0F)
        arguments("000102030405060708090A0B0C0D0E0F", new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15 }));
    }

    private static Stream<Arguments> invalidHexProvider() {
        return Stream.of(// Odd length
        arguments("0"), arguments("ABC"), // Non‑hex characters
        arguments("GG"), arguments("0G"), arguments("Z1"), arguments("12*4"), // Non‑ASCII characters (code point > 127)
        // contains 'é' (0xE9)
        arguments("00\u00E90"), // contains character with code point 128
        arguments("00\u0080"));
    }

    /**
     * Verify that the utility class constructor is private and can be instantiated via reflection.
     */
    @Test
    void testConstructorIsPrivate() throws Exception {
        Class<?> clazz = ByteUtilities.class;
        assertTrue((clazz.getModifiers() & java.lang.reflect.Modifier.PRIVATE) != 0, "Constructor should be private");
        java.lang.reflect.Constructor<?> con = clazz.getDeclaredConstructor();
        assertTrue((con.getModifiers() & java.lang.reflect.Modifier.PRIVATE) != 0, "Declared constructor should be private");
        con.setAccessible(true);
        assertNotNull(con.newInstance(), "Private constructor should be invokable via reflection");
    }

    /**
     * Valid hexadecimal strings should be decoded to the expected byte arrays.
     */
    @Test
    void testDecodeValidUpperCase() {
        assertArrayEquals(ARRAY1, ByteUtilities.decode(HEX1_UPPER), "Upper‑case hex string \"FF00\" should decode to {0xFF,0x00}");
        assertArrayEquals(ARRAY2, ByteUtilities.decode(HEX2_UPPER), "Upper‑case hex string \"01234567\" should decode correctly");
    }

    /**
     * Lower‑case hexadecimal strings should be treated the same as upper‑case.
     */
    @Test
    void testDecodeValidLowerCase() {
        assertArrayEquals(ARRAY1, ByteUtilities.decode(HEX1_LOWER), "Lower‑case hex string \"ff00\" should decode to the same bytes as \"FF00\"");
    }

    /**
     * An odd‑length string cannot be parsed and must result in {@code null}.
     */
    @Test
    void testDecodeOddLength() {
        assertNull(ByteUtilities.decode("ABC"), "Odd‑length input should return null");
        assertNull(ByteUtilities.decode("1"), "Single‑character input should return null");
    }

    /**
     * Strings containing characters outside the hexadecimal range must return {@code null}.
     */
    @Test
    void testDecodeInvalidCharacters() {
        assertNull(ByteUtilities.decode("GG"), "Non‑hex characters should cause null result");
        assertNull(ByteUtilities.decode("12XZ34"), "Mixed invalid characters should cause null result");
    }

    /**
     * Null input is not explicitly handled by the method and will throw NPE – this test documents that behaviour.
     */
    @Test
    void testDecodeNullInput() {
        assertThrows(NullPointerException.class, () -> ByteUtilities.decode(null), "Passing null should throw NullPointerException");
    }

    /**
     * Valid hexadecimal strings (including empty string) that must be decoded
     * to the expected byte array.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
    @MethodSource("validHexProvider")
    void testDecodeValidHexStrings(String hex, byte[] expected) {
        assertArrayEquals(expected, ByteUtilities.decode(hex), "Valid hex string should decode to expected byte array");
    }

    /**
     * Inputs that are expected to result in {@code null} because they are
     * either odd‑length, contain non‑hex characters or contain characters
     * outside the ASCII range used by the lookup table.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\" → null")
    @MethodSource("invalidHexProvider")
    void testDecodeInvalidHexStrings(String hex) {
        assertNull(ByteUtilities.decode(hex), "Invalid input should cause decode() to return null");
    }
}
