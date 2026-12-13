package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Answers;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_decryptBytes_Test {

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// null key
        Arguments.of("Null key should be wrapped", null, "5f8d3c2a9b1e4f6d7a8c9b0e1d2c3b4a"), // null hex string
        Arguments.of("Null hexStr should be wrapped", "MySecretKey12345", null), // empty hex string
        Arguments.of("Empty hexStr should be wrapped", "MySecretKey12345", ""), // short key (invalid length)
        Arguments.of("Too‑short key should be wrapped", "short", "5f8d3c2a9b1e4f6d7a8c9b0e1d2c3b4a"), // non‑hex characters
        Arguments.of("Non‑hex characters should be wrapped", "MySecretKey12345", "ZZZZGGGG"), // key length 20 bytes (non‑standard)
        Arguments.of("20‑byte key should be wrapped", "TwentyByteKey1234567", "5f8d3c2a9b1e4f6d7a8c9b0e1d2c3b4a"), // key length 33 bytes (too long)
        Arguments.of("33‑byte key should be wrapped", "ThirtyThreeByteKey_ExceedsLimit123", "5f8d3c2a9b1e4f6d7a8c9b0e1d2c3b4a"), // odd‑length hex string
        Arguments.of("Odd‑length hex string should be wrapped", "MySecretKey12345", "abc"), // hex string with whitespace
        Arguments.of("Whitespace in hex string should be wrapped", "MySecretKey12345", " 5f8d3c2a9b1e4f6d7a8c9b0e1d2c3b4a "), // ciphertext length not multiple of block size (3 bytes)
        Arguments.of("Non‑block‑size multiple ciphertext should be wrapped", "MySecretKey12345", "a1b2c3"), // empty key string
        Arguments.of("Empty key string should be wrapped", "", "5f8d3c2a9b1e4f6d7a8c9b0e1d2c3b4a"));
    }

    /* --------------------------------------------------------------
     *  Helper method to generate a valid ciphertext for key‑length tests
     * -------------------------------------------------------------- */
    private static String encryptWithValidKey(String key, byte[] data) {
        return EncryptionUtilities.encryptBytes(key, data);
    }

    /**
     * Integration style test – encrypt a byte array and then decrypt it.
     * The decrypted bytes should be identical to the original bytes.
     */
    @Test
    void testDecryptBytesReturnsOriginalBytes() {
        // given
        // 16‑char (128‑bit) key
        String key = "0123456789abcdef";
        byte[] original = "Hello EncryptionUtilities!".getBytes(StandardCharsets.UTF_8);
        // when – encrypt first (uses the same internal AES utilities)
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        // then – decrypt and verify
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(original, decrypted, "Decrypted bytes should match the original input bytes");
    }

    /**
     * Verify that any exception thrown while creating the decryption cipher
     * is wrapped in an {@link IllegalStateException} with the original cause.
     */
    @Test
    void testDecryptBytesExceptionIsWrapped() {
        // given – mock the static method that creates the cipher to throw
        try (MockedStatic<EncryptionUtilities> mocked = mockStatic(EncryptionUtilities.class, Answers.CALLS_REAL_METHODS)) {
            mocked.when(() -> EncryptionUtilities.createAesDecryptionCipher(anyString())).thenThrow(new RuntimeException("simulated cipher failure"));
            // when / then
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes("anyKey", "deadbeef"), "decryptBytes should wrap underlying exceptions in IllegalStateException");
            assertTrue(ex.getMessage().contains("Error occurred decrypting data"), "Exception message should contain the wrapper description");
            assertNotNull(ex.getCause(), "Cause should not be null");
            assertEquals("simulated cipher failure", ex.getCause().getMessage(), "Cause message should match the simulated failure");
        }
    }

    /* --------------------------------------------------------------
     *  Successful decryption – known short plaintext
     * -------------------------------------------------------------- */
    @Test
    void testSuccessfulDecryptionKnownPlaintext() {
        // given
        // 16‑char key (128‑bit)
        String key = "MySecretKey12345";
        String plaintext = "Hello World!";
        // encrypt using the public API to obtain a valid hex string
        String encryptedHex = EncryptionUtilities.encrypt(key, plaintext);
        // when
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        // then
        assertArrayEquals(plaintext.getBytes(StandardCharsets.UTF_8), decrypted, "Decrypted bytes should equal the original plaintext bytes");
    }

    /* --------------------------------------------------------------
     *  Successful decryption – large data
     * -------------------------------------------------------------- */
    @Test
    void testSuccessfulDecryptionLargeData() {
        // given
        // 24‑char (192‑bit) key
        String key = "AnotherSecretKey9876543210";
        // create a long pattern (e.g., 10 KB)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1024; i++) {
            sb.append("Pattern1234");
        }
        String longPlaintext = sb.toString();
        // encrypt
        String encryptedHex = EncryptionUtilities.encrypt(key, longPlaintext);
        // when
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        // then
        assertArrayEquals(longPlaintext.getBytes(StandardCharsets.UTF_8), decrypted, "Decrypted bytes of large payload should match the original");
    }

    /* --------------------------------------------------------------
     *  Decryption with mismatched key – expect IllegalStateException
     * -------------------------------------------------------------- */
    @Test
    void testDecryptionWithMismatchedKeyThrows() {
        // given
        // 16 chars
        String originalKey = "OriginalKey123456";
        // also 16 chars
        String wrongKey = "WrongKey6543210";
        String plaintext = "SecretMessage";
        String encryptedHex = EncryptionUtilities.encrypt(originalKey, plaintext);
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(wrongKey, encryptedHex), "Decrypting with a wrong key should result in IllegalStateException");
        // The cause is typically a BadPaddingException or similar; we only assert wrapping.
        assertNotNull(ex.getCause(), "Cause should be present");
    }

    /* --------------------------------------------------------------
     *  Invalid input scenarios – all should result in IllegalStateException
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidInputProvider")
    void testInvalidInputs(String description, String key, String hexStr) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(key, hexStr), description);
        assertNotNull(ex.getCause(), description + " – cause should be non‑null");
    }
}
