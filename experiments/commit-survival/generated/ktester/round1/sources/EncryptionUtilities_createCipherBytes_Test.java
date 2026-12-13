package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_createCipherBytes_Test {

    /**
     * Helper that computes the expected byte array for a given key and bitsNeeded.
     */
    private static byte[] expectedCipherBytes(String key, int bitsNeeded) throws NoSuchAlgorithmException {
        // Compute MD5 hash of the key bytes.
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] md5bytes = md.digest(key.getBytes(StandardCharsets.UTF_8));
        // Convert the raw MD5 bytes to a lower‑case hex string (the implementation of
        // EncryptionUtilities.calculateMD5Hash does exactly this).
        StringBuilder sb = new StringBuilder(md5bytes.length * 2);
        for (byte b : md5bytes) {
            sb.append(String.format("%02x", b));
        }
        String md5Hex = sb.toString();
        // Take the required number of characters (bitsNeeded/8 bytes → that many characters)
        int chars = bitsNeeded / 8;
        String sub = md5Hex.substring(0, chars);
        return sub.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Group: Valid inputs **
     */
    private static Stream<Arguments> validInputsProvider() {
        return Stream.of(Arguments.of("password123", 128), Arguments.of("αβγδ", 64), Arguments.of("", 32), Arguments.of("test", 0), // bitsNeeded not a multiple of 8 (15/8 = 1)
        Arguments.of("test", 15));
    }

    /**
     * Group: Boundary bitsNeeded **
     */
    private static Stream<Arguments> boundaryBitsProvider() {
        return Stream.of(Arguments.of("test", 8), Arguments.of("test", 20), Arguments.of("test", 24), Arguments.of("test", 256), Arguments.of("test", 248), Arguments.of("test", 250), Arguments.of("test", 255));
    }

    /**
     * Group: Invalid bitsNeeded **
     */
    private static Stream<Arguments> invalidBitsProvider() {
        return Stream.of(Arguments.of("any", -8), Arguments.of("any", 264), Arguments.of("any", Integer.MAX_VALUE), Arguments.of("any", Integer.MIN_VALUE), Arguments.of("any", -9));
    }

    @Test
    void createsCorrectCipherBytesFor128Bits() throws Exception {
        String key = "mySecretKey";
        // 16 bytes
        int bitsNeeded = 128;
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        byte[] expected = expectedCipherBytes(key, bitsNeeded);
        assertArrayEquals(expected, actual, "Cipher bytes for 128 bits should match the first 16 bytes of the MD5 hex string");
    }

    @Test
    void createsCorrectCipherBytesFor64Bits() throws Exception {
        String key = "anotherKey";
        // 8 bytes
        int bitsNeeded = 64;
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        byte[] expected = expectedCipherBytes(key, bitsNeeded);
        assertArrayEquals(expected, actual, "Cipher bytes for 64 bits should match the first 8 bytes of the MD5 hex string");
    }

    @Test
    void createsEmptyArrayWhenBitsNeededIsZero() {
        String key = "anyKey";
        int bitsNeeded = 0;
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        assertNotNull(actual, "Result should not be null");
        assertEquals(0, actual.length, "Result length should be zero when bitsNeeded is 0");
    }

    @Test
    void throwsNullPointerExceptionWhenKeyIsNull() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.createCipherBytes(null, 128), "Passing a null key should result in a NullPointerException");
    }

    @Test
    void bitsNeededNotMultipleOfEightIsTruncated() throws Exception {
        // bitsNeeded = 20 → 20/8 = 2 (integer division). Expect only first 2 bytes.
        String key = "truncateTest";
        int bitsNeeded = 20;
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        byte[] expected = expectedCipherBytes(key, bitsNeeded);
        assertArrayEquals(expected, actual, "bitsNeeded not divisible by 8 should be truncated via integer division");
        assertEquals(2, actual.length, "Length should be bitsNeeded/8 (integer division)");
    }

    @ParameterizedTest(name = "Valid input – key=''{0}'', bitsNeeded={1}")
    @MethodSource("validInputsProvider")
    void testValidInputs(String key, int bitsNeeded) throws Exception {
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        byte[] expected = expectedCipherBytes(key, bitsNeeded);
        assertArrayEquals(expected, actual, () -> "Cipher bytes differ for key='" + key + "' and bitsNeeded=" + bitsNeeded);
    }

    @ParameterizedTest(name = "Boundary bits – key=''{0}'', bitsNeeded={1}")
    @MethodSource("boundaryBitsProvider")
    void testBoundaryBitsNeeded(String key, int bitsNeeded) throws Exception {
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        byte[] expected = expectedCipherBytes(key, bitsNeeded);
        assertArrayEquals(expected, actual, () -> "Boundary test failed for bitsNeeded=" + bitsNeeded);
    }

    @ParameterizedTest(name = "Invalid bits – key=''{0}'', bitsNeeded={1}")
    @MethodSource("invalidBitsProvider")
    void testInvalidBitsNeededThrows(String key, int bitsNeeded) {
        assertThrows(StringIndexOutOfBoundsException.class, () -> EncryptionUtilities.createCipherBytes(key, bitsNeeded), () -> "Expected StringIndexOutOfBoundsException for bitsNeeded=" + bitsNeeded);
    }

    /**
     * Group: Invalid key **
     */
    @Test
    void testNullKeyThrows() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.createCipherBytes(null, 64), "Passing a null key should throw NullPointerException");
    }
}
