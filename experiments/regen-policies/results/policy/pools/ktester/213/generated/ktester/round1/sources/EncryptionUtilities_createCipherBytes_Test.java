package com.cedarsoftware.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class EncryptionUtilities_createCipherBytes_Test {

    /* --------------------------------------------------------------------- *
     *  Helper – compute the expected byte array using the same algorithm that *
     *  the production code uses (MD5 → hex string → UTF‑8 bytes).            *
     * --------------------------------------------------------------------- */
    private static byte[] expectedCipherBytes(String key, int bitsNeeded) throws NoSuchAlgorithmException {
        // Compute MD5 hash of the key bytes.
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        byte[] digest = md5.digest(key.getBytes(StandardCharsets.UTF_8));
        // Convert the raw digest to a lower‑case hex string (exactly what the
        // production code does via calculateMD5Hash).
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        String hex = sb.toString();
        // Take the required number of characters (bitsNeeded/8 bytes → that many
        // characters because each byte of the result is a UTF‑8 byte of the hex
        // characters).
        int chars = bitsNeeded / 8;
        String sub = hex.substring(0, chars);
        return sub.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Converts a hex string (e.g. "30ab") into a byte array {0x30, 0xAB}.
     *
     * @param hex string containing an even number of hex digits (case‑insensitive)
     * @return corresponding byte array
     */
    private static byte[] hexToBytes(String hex) {
        if (hex == null || hex.isEmpty()) {
            return new byte[0];
        }
        int len = hex.length();
        if (len % 2 != 0) {
            throw new IllegalArgumentException("Hex string must have an even length");
        }
        byte[] out = new byte[len / 2];
        for (int i = 0; i < out.length; i++) {
            int hi = Character.digit(hex.charAt(i * 2), 16);
            int lo = Character.digit(hex.charAt(i * 2 + 1), 16);
            out[i] = (byte) ((hi << 4) + lo);
        }
        return out;
    }

    private static Stream<Arguments> validScenarioProvider() {
        return Stream.of(
                // key = "a", bitsNeeded = 8  → first char "0" → 0x30
                Arguments.of("a", 8, "30"),
                // key = "a", bitsNeeded = 16 → "0c" → 0x30 0x63
                Arguments.of("a", 16, "3063"),
                // bitsNeeded = 20 (not multiple of 8) → same as 16
                Arguments.of("a", 20, "3063"),
                // bitsNeeded = 0 → empty result
                Arguments.of("a", 0, ""),
                // empty key, bitsNeeded = 8 → MD5 of "" starts with "d" → 0x64
                Arguments.of("", 8, "64"),
                // bitsNeeded = 256 (full MD5 hex string, 32 chars)
                Arguments.of("a", 256, "3063633137356239633066316236613833316333393965323639373732363631")
        );
    }

    /**
     * Creates a byte array suitable for use as an AES key from a string password.
     * The key is derived using MD5 and truncated to the specified bit length.
     *
     * @param key        the password to derive the key from
     * @param bitsNeeded the required key length in bits (typically 128, 192, or 256)
     * @return byte array containing the derived key
     * @throws NullPointerException          if {@code key} is {@code null}
     * @throws StringIndexOutOfBoundsException if {@code bitsNeeded} requests
     *                                         more bytes than the MD5 hex string provides
     */
    public static byte[] createCipherBytes(String key, int bitsNeeded) {
        if (key == null)
            throw new NullPointerException("key cannot be null");
        // Number of **bytes** required – integer division truncates any remainder.
        int bytesNeeded = bitsNeeded / 8;
        // Zero‑length request → empty array (no exception).
        if (bytesNeeded == 0)
            return new byte[0];
        // Compute MD5 hash of the UTF‑8 representation of the key.
        MessageDigest md5;
        try {
            md5 = MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            // MD5 is guaranteed to be present on every JDK; wrap as unchecked.
            throw new IllegalStateException("MD5 algorithm not available", e);
        }
        byte[] digest = md5.digest(key.getBytes(StandardCharsets.UTF_8));
        // Convert the raw digest to a **lower‑case** hex string.
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            // %02x forces lower‑case hex with leading zero.
            sb.append(String.format("%02x", b));
        }
        // length = 32 characters for MD5
        String hex = sb.toString();
        // Validate that the requested number of bytes does not exceed the hex string.
        if (bytesNeeded > hex.length())
            throw new StringIndexOutOfBoundsException("Requested " + bytesNeeded + " bytes but MD5 hex string is only " + hex.length());
        // Take the required prefix and return its UTF‑8 bytes.
        String sub = hex.substring(0, bytesNeeded);
        return sub.getBytes(StandardCharsets.UTF_8);
    }

    @Test
    void createCipherBytes_returnsCorrectBytesFor128Bits() throws Exception {
        // GIVEN
        String key = "mySecretPassword";
        // 16 bytes
        int bitsNeeded = 128;
        // WHEN
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        // THEN
        byte[] expected = expectedCipherBytes(key, bitsNeeded);
        assertArrayEquals(expected, actual,
                () -> "Cipher bytes for 128 bits did not match expected MD5‑derived value");
    }

    @Test
    void createCipherBytes_returnsCorrectBytesFor64Bits() throws Exception {
        // GIVEN
        String key = "anotherKey";
        // 8 bytes
        int bitsNeeded = 64;
        // WHEN
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        // THEN
        byte[] expected = expectedCipherBytes(key, bitsNeeded);
        assertArrayEquals(expected, actual,
                () -> "Cipher bytes for 64 bits did not match expected MD5‑derived value");
    }

    @Test
    void createCipherBytes_returnsEmptyArrayWhenBitsNeededIsZero() throws Exception {
        // GIVEN
        String key = "anyKey";
        int bitsNeeded = 0;
        // WHEN
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        // THEN
        assertNotNull(actual, "Result should never be null");
        assertEquals(0, actual.length, "Zero bits needed must produce an empty byte array");
    }

    @Test
    void createCipherBytes_throwsWhenBitsNeededExceedsHashLength() {
        // GIVEN
        String key = "short";
        // MD5 hex string length is 32 characters → 32 bytes when UTF‑8 encoded.
        // 40 bytes → exceeds 32
        int bitsNeeded = 40 * 8;
        // WHEN / THEN
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> EncryptionUtilities.createCipherBytes(key, bitsNeeded),
                "Requesting more bytes than the MD5 hex string provides should throw");
    }

    @Test
    void createCipherBytes_isDeterministicForSameInput() throws Exception {
        // GIVEN
        String key = "deterministicKey";
        // 12 bytes
        int bitsNeeded = 96;
        // WHEN
        byte[] first = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        byte[] second = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        // THEN
        assertArrayEquals(first, second, "Method must be deterministic for identical inputs");
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'', bitsNeeded={1}")
    @MethodSource("validScenarioProvider")
    void createCipherBytes_validScenarios(String key, int bitsNeeded, String expectedHex) throws Exception {
        // WHEN
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        // THEN
        byte[] expected = hexToBytes(expectedHex);
        assertArrayEquals(expected, actual,
                () -> String.format("Unexpected cipher bytes for key='%s', bitsNeeded=%d", key, bitsNeeded));
    }

    @Test
    void createCipherBytes_nullKey_throwsNullPointerException() {
        // GIVEN
        String key = null;
        int bitsNeeded = 8;
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> EncryptionUtilities.createCipherBytes(key, bitsNeeded),
                "Calling with a null key should throw NullPointerException");
    }

    @Test
    void createCipherBytes_negativeBitsNeeded_throwsStringIndexOutOfBoundsException() {
        // GIVEN
        String key = "test";
        // bitsNeeded/8 = -1 → substring(0, -1)
        int bitsNeeded = -8;
        // WHEN / THEN
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> EncryptionUtilities.createCipherBytes(key, bitsNeeded),
                "Negative bitsNeeded must result in StringIndexOutOfBoundsException");
    }

    @Test
    void createCipherBytes_bitsNeededExceedsHashLength_throwsStringIndexOutOfBoundsException() {
        // GIVEN
        String key = "a";
        // 33 bytes > MD5 hex length (32)
        int bitsNeeded = 264;
        // WHEN / THEN
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> EncryptionUtilities.createCipherBytes(key, bitsNeeded),
                "Requesting more bytes than the MD5 hex string provides should throw");
    }

    @Test
    void createCipherBytes_returnsFullHashWhenBitsNeededEqualsHashLength() throws Exception {
        // GIVEN
        String key = "fullHashKey";
        // MD5 hex string length is 32 characters → 32 bytes when UTF‑8 encoded
        int bitsNeeded = 32 * 8;
        // WHEN
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
        // THEN – compare with the helper that builds the expected value
        byte[] expected = expectedCipherBytes(key, bitsNeeded);
        assertArrayEquals(expected, actual,
                "Full‑length request should return the complete MD5 hex string as UTF‑8 bytes");
    }
}