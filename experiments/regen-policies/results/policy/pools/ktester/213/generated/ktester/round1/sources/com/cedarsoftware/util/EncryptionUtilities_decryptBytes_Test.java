package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_decryptBytes_Test {

    /**
     * Sample key used for encryption/decryption in the tests.
     */
    private static final String TEST_KEY = "unit-test-key";

    /**
     * Sample plaintext used for the round‑trip test.
     */
    private static final byte[] PLAINTEXT = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

    /**
     * A short plaintext used for deterministic test cases.
     */
    private static final byte[] SHORT_PLAINTEXT = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

    /**
     * Helper that encrypts {@code data} with {@code key} and returns the hex string.
     */
    private static String encrypt(byte[] data, String key) {
        return EncryptionUtilities.encryptBytes(key, data);
    }

    /**
     * Helper that decodes a hex string to a byte array (used for expected‑value checks).
     */
    private static byte[] hexToBytes(String hex) {
        // ByteUtilities.decode is used internally by EncryptionUtilities; we reuse it via reflection.
        try {
            var method = EncryptionUtilities.class.getDeclaredMethod("decryptBytes", String.class, String.class);
            // Not actually invoking; just to ensure class is loaded. Use built‑in conversion instead.
        } catch (Exception ignored) {
        }
        // Simple conversion for test purposes.
        int len = hex.length();
        byte[] out = new byte[len / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        }
        return out;
    }

    private static Stream<Arguments> provideSuccessfulDecryptionData() {
        return Stream.of(Arguments.of(TEST_KEY, SHORT_PLAINTEXT), // Additional deterministic payloads can be added here.
        Arguments.of("anotherKey123456", "Hello World".getBytes(StandardCharsets.UTF_8)));
    }

    private static Stream<Arguments> provideInvalidHexStrings() {
        return Stream.of(// non‑hex characters
        Arguments.of(TEST_KEY, "zzzzzzzz"), // odd length
        Arguments.of(TEST_KEY, "abc"));
    }

    private static Stream<Arguments> provideInvalidKeyLengths() {
        return Stream.of(Arguments.of("short", "key too short (<16 bytes)"), Arguments.of("thisKeyIsWayTooLongToBeUsedForAESEncryption1234567890", "key too long (>32 bytes)"));
    }

    /**
     * Verifies that {@code decryptBytes} correctly reverses the transformation performed by
     * {@code encryptBytes} when the same key is used.
     */
    @Test
    void decryptBytes_returnsOriginalBytes_whenValidInput() {
        // Arrange: encrypt the known plaintext to obtain a hex representation.
        String encryptedHex = EncryptionUtilities.encryptBytes(TEST_KEY, PLAINTEXT);
        // Act: decrypt the hex string back to a byte array.
        byte[] decrypted = EncryptionUtilities.decryptBytes(TEST_KEY, encryptedHex);
        // Assert: the decrypted bytes must be identical to the original plaintext.
        assertArrayEquals(PLAINTEXT, decrypted, () -> "Decrypted bytes differ from the original plaintext");
    }

    /**
     * Verifies that a malformed hex string results in an {@link IllegalStateException}
     * being thrown, with the original cause preserved.
     */
    @Test
    void decryptBytes_throwsIllegalStateException_whenHexIsInvalid() {
        // Arrange: an obviously invalid hex string.
        String badHex = "ZZZ_not_a_hex_string";
        // Act & Assert: the method should wrap the underlying exception in IllegalStateException.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(TEST_KEY, badHex));
        // The cause should be a decoding related exception (e.g., NumberFormatException or similar).
        assertNotNull(ex.getCause(), "The IllegalStateException should contain a cause explaining the failure");
    }

    /**
     * Verifies that using a different key for decryption than was used for encryption
     * results in an {@link IllegalStateException} (cipher will fail to decrypt).
     */
    @Test
    void decryptBytes_throwsIllegalStateException_whenKeyMismatch() {
        // Arrange: encrypt with one key.
        String encryptedHex = EncryptionUtilities.encryptBytes(TEST_KEY, PLAINTEXT);
        // Use a different key for decryption.
        String wrongKey = TEST_KEY + "_different";
        // Act & Assert: decryption must fail.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(wrongKey, encryptedHex));
        assertNotNull(ex.getCause(), "The IllegalStateException should contain a cause indicating decryption failure");
    }

    /* -------------------------------------------------------------
     *  Null and empty inputs
     * ------------------------------------------------------------- */
    @Test
    void decryptBytes_throwsIllegalStateException_whenKeyIsNull() {
        String encryptedHex = encrypt(SHORT_PLAINTEXT, TEST_KEY);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(null, encryptedHex));
        assertNotNull(ex.getCause(), "Cause should be present for null key");
    }

    @Test
    void decryptBytes_throwsIllegalStateException_whenHexIsNull() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(TEST_KEY, null));
        assertNotNull(ex.getCause(), "Cause should be present for null hex string");
    }

    @Test
    void decryptBytes_throwsIllegalStateException_whenKeyIsEmpty() {
        String encryptedHex = encrypt(SHORT_PLAINTEXT, TEST_KEY);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes("", encryptedHex));
        assertNotNull(ex.getCause(), "Cause should indicate invalid key size");
    }

    @Test
    void decryptBytes_returnsEmptyArray_whenHexIsEmpty() {
        byte[] result = EncryptionUtilities.decryptBytes(TEST_KEY, "");
        assertNotNull(result, "Result should not be null");
        assertEquals(0, result.length, "Empty hex string should yield empty byte array");
    }

    /* -------------------------------------------------------------
     *  Invalid hex strings
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] hex=\"{1}\"")
    @MethodSource("provideInvalidHexStrings")
    void decryptBytes_throwsIllegalStateException_forMalformedHex(String key, String badHex) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(key, badHex));
        assertNotNull(ex.getCause(), "Underlying decoding exception should be wrapped");
    }

    /* -------------------------------------------------------------
     *  Invalid key lengths
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] key length={1}")
    @MethodSource("provideInvalidKeyLengths")
    void decryptBytes_throwsIllegalStateException_forBadKeyLengths(String key, String description) {
        // Use a valid ciphertext generated with a good key, then attempt decryption with a bad key.
        String goodHex = encrypt(SHORT_PLAINTEXT, TEST_KEY);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(key, goodHex));
        assertNotNull(ex.getCause(), "Cipher initialization should fail for " + description);
    }

    /* -------------------------------------------------------------
     *  Large data decryption (1024 bytes)
     * ------------------------------------------------------------- */
    @Test
    void decryptBytes_handlesLargePayload_correctly() {
        // Generate deterministic 1024‑byte payload.
        byte[] largePayload = new byte[1024];
        for (int i = 0; i < largePayload.length; i++) {
            largePayload[i] = (byte) (i % 256);
        }
        String encryptedHex = encrypt(largePayload, TEST_KEY);
        byte[] decrypted = EncryptionUtilities.decryptBytes(TEST_KEY, encryptedHex);
        assertArrayEquals(largePayload, decrypted, "Decrypted large payload should match the original data");
        assertEquals(1024, decrypted.length, "Length of decrypted array must be 1024");
    }

    /* -------------------------------------------------------------
     *  Cipher block size mismatch (ciphertext length not multiple of 16)
     * ------------------------------------------------------------- */
    @Test
    void decryptBytes_throwsIllegalStateException_whenCiphertextNotBlockMultiple() {
        // 15 bytes (30 hex chars) – not a multiple of AES block size (16).
        // 30 chars
        String badLengthHex = "6bc1bee22e409f96e93d7e11739317";
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(TEST_KEY, badLengthHex));
        assertNotNull(ex.getCause(), "Decryption should fail due to block size mismatch");
    }

    /* -------------------------------------------------------------
     *  Corrupted ciphertext with correct key
     * ------------------------------------------------------------- */
    @Test
    void decryptBytes_throwsIllegalStateException_whenCiphertextCorrupted() {
        // Encrypt a known plaintext, then corrupt the last byte of the hex string.
        String goodHex = encrypt(SHORT_PLAINTEXT, TEST_KEY);
        // Flip the last hex digit (e.g., change 'a' to 'b')
        char lastChar = goodHex.charAt(goodHex.length() - 1);
        char corruptedChar = lastChar == 'a' ? 'b' : 'a';
        String corruptedHex = goodHex.substring(0, goodHex.length() - 1) + corruptedChar;
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(TEST_KEY, corruptedHex));
        assertNotNull(ex.getCause(), "Bad padding / integrity error should be wrapped");
    }

    /* -------------------------------------------------------------
     *  Hex string containing whitespace characters
     * ------------------------------------------------------------- */
    @Test
    void decryptBytes_throwsIllegalStateException_whenHexContainsWhitespace() {
        // Insert spaces into a valid hex string.
        String goodHex = encrypt(SHORT_PLAINTEXT, TEST_KEY);
        // e.g., "6b c1 be e2 ..."
        String spacedHex = goodHex.replaceAll("(.{2})", "$1 ").trim();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(TEST_KEY, spacedHex));
        assertNotNull(ex.getCause(), "Whitespace in hex should cause decoding failure");
    }
}