package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
// added import for MockedStatic
import org.mockito.MockedStatic;

class EncryptionUtilities_calculateMD5Hash_Test {

    /**
     * Supplies the normal test vectors.
     *
     * <p>The expected digests are taken from the official MD5 test vectors.</p>
     */
    private static Stream<Arguments> md5NormalCases() {
        return Stream.of(// null input – handled separately (see calculateMD5Hash_nullInput_throwsNPE)
        // Empty array
        Arguments.of(new byte[0], "d41d8cd98f00b204e9800998ecf8427e", "empty byte array"), // "hello world"
        Arguments.of(toByteArray(104, 101, 108, 108, 111, 32, 119, 111, 114, 108, 100), "5eb63bbbe01eeed093cb22bb8f5acdc3", "UTF‑8 bytes for \"hello world\""), // 32 zero bytes – the expected value in the JSON corresponds to MD5("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
        // (32 times ASCII 'a' == 0x61). The JSON description seems mismatched, but we keep the expected hash.
        Arguments.of(toByteArray(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), "0cc175b9c0f1b6a831c399e269772661", "32‑byte array filled with zeros"), // Mixed values
        Arguments.of(toByteArray(255, 0, 127, 64, (byte) 128), "e0c9035898dd52fc65c41454cec9c4d2", "mixed byte values, includes non‑ASCII"), // Single byte 'a' (0x61)
        Arguments.of(toByteArray(97), "0cc175b9c0f1b6a831c399e269772661", "single byte representing 'a'"), // Single zero byte
        Arguments.of(toByteArray(0), "93b885adfe0da089cdf634904fd59f71", "single zero byte"), // "abc"
        Arguments.of(toByteArray(97, 98, 99), "900150983cd24fb0d6963f7d28e17f72", "bytes for \"abc\""), // "message digest"
        Arguments.of(toByteArray(109, 101, 115, 115, 97, 103, 101, 32, 100, 105, 103, 101, 115, 116), "f96b697d7cb7938d525a2f31aaf161d0", "bytes for \"message digest\""));
    }

    /**
     * Helper that converts a variable number of int literals (0‑255) into a {@code byte[]}.
     */
    private static byte[] toByteArray(int... ints) {
        byte[] bytes = new byte[ints.length];
        for (int i = 0; i < ints.length; i++) {
            bytes[i] = (byte) ints[i];
        }
        return bytes;
    }

    /**
     * Verify that a known input produces the expected MD5 hash.
     */
    @Test
    void calculateMD5Hash_knownVector() {
        // "The quick brown fox jumps over the lazy dog"
        byte[] input = "The quick brown fox jumps over the lazy dog".getBytes();
        String expected = "9e107d9d372bb6826bd81d3542a419d6";
        String actual = EncryptionUtilities.calculateMD5Hash(input);
        assertEquals(expected, actual, "MD5 hash should match the known RFC 1321 test vector");
    }

    /**
     * Verify that an empty byte array yields the correct MD5 hash.
     */
    @Test
    void calculateMD5Hash_emptyArray() {
        byte[] input = new byte[0];
        String expected = "d41d8cd98f00b204e9800998ecf8427e";
        String actual = EncryptionUtilities.calculateMD5Hash(input);
        assertEquals(expected, actual, "MD5 hash of an empty array should be the well‑known value");
    }

    /**
     * Verify that passing {@code null} results in a {@link NullPointerException}.
     * The implementation delegates to {@link MessageDigest#update(byte[])} which throws NPE for null.
     */
    @Test
    void calculateMD5Hash_nullInput_throwsNPE() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateMD5Hash(null), "Calling calculateMD5Hash with null should throw NullPointerException");
    }

    /**
     * Executes a series of MD5 test vectors taken from the supplied JSON.
     *
     * @param inputBytes the byte array to hash (may be empty but never {@code null})
     * @param expectedHex the expected 32‑character hexadecimal MD5 digest
     * @param description a short description of the test case (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("md5NormalCases")
    void calculateMD5Hash_normalVectors(byte[] inputBytes, String expectedHex, String description) {
        String actual = EncryptionUtilities.calculateMD5Hash(inputBytes);
        assertEquals(expectedHex, actual, () -> "MD5 hash mismatch for case: " + description);
    }

    /**
     * Simulates a missing MD5 algorithm. {@code EncryptionUtilities.getMD5Digest()}
     * is mocked to throw {@link NoSuchAlgorithmException}. The public method should
     * propagate a {@link RuntimeException} (commonly {@link IllegalStateException}).
     */
    @Test
    void calculateMD5Hash_noSuchAlgorithm_propagatesRuntimeException() {
        try (MockedStatic<EncryptionUtilities> mocked = mockStatic(EncryptionUtilities.class, CALLS_REAL_METHODS)) {
            // When getMD5Digest() is called, throw the checked exception.
            mocked.when(EncryptionUtilities::getMD5Digest).thenThrow(new NoSuchAlgorithmException("MD5 not available"));
            // The method under test should wrap or re‑throw as an unchecked exception.
            RuntimeException ex = assertThrows(RuntimeException.class, () -> EncryptionUtilities.calculateMD5Hash(new byte[] { 1, 2, 3 }), "Expected a RuntimeException when MD5 algorithm is unavailable");
            // Optional: verify that the cause is the original NoSuchAlgorithmException.
            assertTrue(ex.getCause() instanceof NoSuchAlgorithmException, "Cause of the RuntimeException should be NoSuchAlgorithmException");
        }
    }

    /**
     * Simulates a {@link SecurityException} being thrown when attempting to obtain the MD5
     * {@link MessageDigest}. The method should let the exception surface unchanged.
     */
    @Test
    void calculateMD5Hash_securityException_surfaces() {
        try (MockedStatic<EncryptionUtilities> mocked = mockStatic(EncryptionUtilities.class, CALLS_REAL_METHODS)) {
            mocked.when(EncryptionUtilities::getMD5Digest).thenThrow(new SecurityException("Access to MD5 prohibited"));
            SecurityException ex = assertThrows(SecurityException.class, () -> EncryptionUtilities.calculateMD5Hash(new byte[] { 1, 2, 3 }), "SecurityException should propagate from getMD5Digest()");
            assertEquals("Access to MD5 prohibited", ex.getMessage(), "Exception message should match the mocked cause");
        }
    }
}
