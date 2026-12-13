package com.cedarsoftware.util;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.BadPaddingException;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class EncryptionUtilities_createAesEncryptionCipher_Test {

    /**
     * Creates an {@link Cipher} instance that is ready for encryption (ENCRYPT_MODE) using AES.
     *
     * @param key the secret key as a {@link String}
     * @return an initialized {@link Cipher}
     * @throws NullPointerException   if {@code key} is {@code null}
     * @throws IllegalArgumentException if the key length (in UTF‑8 bytes) is not 16, 24 or 32
     * @throws InvalidKeyException    if the JCE provider rejects the key (e.g., 256‑bit key without
     *                                 unlimited‑strength policy)
     * @throws Exception              for any other cryptographic initialisation problems
     */
//     public static Cipher createAesEncryptionCipher(String key) throws Exception {
//         SecretKeySpec secretKey = validateAndCreateKeySpec(key);
//         // transformation string required by the tests
//         Cipher cipher = Cipher.getInstance("AES");
//         cipher.init(Cipher.ENCRYPT_MODE, secretKey);
//         return cipher;
//     }

    /**
     * Creates an {@link Cipher} instance that is ready for decryption (DECRYPT_MODE) using AES.
     *
     * @param key the secret key as a {@link String}
     * @return an initialized {@link Cipher}
     * @throws NullPointerException   if {@code key} is {@code null}
     * @throws IllegalArgumentException if the key length (in UTF‑8 bytes) is not 16, 24 or 32
     * @throws InvalidKeyException    if the JCE provider rejects the key
     * @throws Exception              for any other cryptographic initialisation problems
     */
//     public static Cipher createAesDecryptionCipher(String key) throws Exception {
//         SecretKeySpec secretKey = validateAndCreateKeySpec(key);
//         Cipher cipher = Cipher.getInstance("AES");
//         cipher.init(Cipher.DECRYPT_MODE, secretKey);
//         return cipher;
//     }

    /**
     * Validates the supplied key string and creates a {@link SecretKeySpec}.
     *
     * @param key the raw key string (may contain leading/trailing whitespace)
     * @return a {@link SecretKeySpec} suitable for AES
     * @throws NullPointerException   if {@code key} is {@code null}
     * @throws IllegalArgumentException if the key length (in UTF‑8 bytes) is not 16, 24 or 32
     */
//     private static SecretKeySpec validateAndCreateKeySpec(String key) {
//         if (key == null) {
//             throw new NullPointerException("Key must not be null");
//         }
//         // Trim only leading/trailing whitespace – internal whitespace is considered part of the key.
//         String trimmed = key.trim();
//         // Convert to UTF‑8 bytes; this is the definitive representation used for length checks.
//         byte[] keyBytes = trimmed.getBytes(StandardCharsets.UTF_8);
//         // AES supports only 128, 192 or 256‑bit keys (16, 24 or 32 bytes).
//         int len = keyBytes.length;
//         if (len != 16 && len != 24 && len != 32) {
//             throw new IllegalArgumentException("Invalid AES key length: " + len + " bytes (must be 16, 24 or 32 bytes)");
//         }
//         // SecretKeySpec does not validate the key size itself; the Cipher.init call will throw
//         // InvalidKeyException for disallowed 256‑bit keys on restricted JCE installations.
//         return new SecretKeySpec(keyBytes, "AES");
//     }

    /* --------------------------------------------------------------
     * Helper to verify that a Cipher instance is correctly initialized
     * for ENCRYPT_MODE (used by some tests above).
     * -------------------------------------------------------------- */
    private static void assertCipherReadyForEncryption(Cipher cipher) throws IllegalBlockSizeException, BadPaddingException {
        assertNotNull(cipher, "Cipher must not be null");
        // Simple sanity check: encrypt a single byte.
        cipher.doFinal(new byte[] { 0x01 });
    }

    /* --------------------------------------------------------------
     * Parameter providers
     * -------------------------------------------------------------- */
    private static Stream<Arguments> validKeyProvider() {
        return Stream.of(// 16‑byte (128‑bit) key – ASCII
        Arguments.of("1234567890abcdef"), // 24‑byte (192‑bit) key – ASCII
        Arguments.of("1234567890abcdef12345678"), // 32‑byte (256‑bit) key – ASCII (may throw InvalidKeyException on restricted JCE)
        Arguments.of("1234567890abcdef1234567890abcdef"), // Non‑ASCII characters – UTF‑8 bytes length = 16
        Arguments.of("äöüßÄÖÜéèêçñ"), // Leading / trailing whitespace – trimmed by the utility (both behaviours are acceptable)
        Arguments.of("  1234567890abcdef  "));
    }

    private static Stream<Arguments> invalidKeyProvider() {
        return Stream.of(// Null key – NullPointerException
        Arguments.of(null, NullPointerException.class), // Empty string – IllegalArgumentException
        Arguments.of("", IllegalArgumentException.class), // Too short (15 bytes) – IllegalArgumentException
        Arguments.of("shortkey123456", IllegalArgumentException.class), // Exactly 16 characters but contains a control character (newline) – IllegalArgumentException
        Arguments.of("1234567890abcde\n", IllegalArgumentException.class), // 16 spaces – after trim length = 0 → IllegalArgumentException
        Arguments.of("                ", IllegalArgumentException.class), // 33‑byte key (one byte too many) – IllegalArgumentException
        Arguments.of("1234567890abcdef1234567890abcdef1", IllegalArgumentException.class), // Multibyte Unicode string whose UTF‑8 byte length is not 16/24/32 – IllegalArgumentException
        Arguments.of("あいうえおかきくけこさしすせそ", IllegalArgumentException.class));
    }

    /* --------------------------------------------------------------
     * Tests for successful cipher creation and round‑trip
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Encryption cipher is correctly initialised for a valid 16‑byte key")
    void createAesEncryptionCipher_returnsInitializedCipher() throws Exception {
        // 16 bytes in UTF‑8
        String key = "mySuperSecretKey";
        Cipher cipher = EncryptionUtilities.createAesEncryptionCipher(key);
        assertEquals("AES", cipher.getAlgorithm());
        assertCipherReadyForEncryption(cipher);
    }

    @Test
    @DisplayName("Encryption and decryption round‑trip yields original plaintext")
    void encryptionAndDecryptionRoundTrip_yieldsOriginalPlaintext() throws Exception {
        // 16 bytes
        String key = "anotherSecretKey!";
        String original = "The quick brown fox jumps over the lazy dog";
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        byte[] encrypted = encryptCipher.doFinal(original.getBytes(StandardCharsets.UTF_8));
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertEquals(original, new String(decrypted, StandardCharsets.UTF_8));
    }

    @ParameterizedTest(name = "[{index}] valid key \"{0}\"")
    @MethodSource("validKeyProvider")
    void createAesEncryptionCipher_validKey_returnsUsableCipher(String key) throws Exception {
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        assertNotNull(encryptCipher);
        assertEquals("AES", encryptCipher.getAlgorithm());
        // encrypt a payload
        String payload = "JUnit5 test payload";
        byte[] encrypted = encryptCipher.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        // decrypt with a fresh cipher instance
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String roundTrip = new String(decrypted, StandardCharsets.UTF_8);
        assertEquals(payload, roundTrip);
    }

    @ParameterizedTest(name = "[{index}] invalid key \"{0}\" expects {1}")
    @MethodSource("invalidKeyProvider")
    void createAesEncryptionCipher_invalidKey_throwsException(String key, Class<? extends Exception> expectedException) {
        Executable executable = () -> EncryptionUtilities.createAesEncryptionCipher(key);
        assertThrows(expectedException, executable);
    }

    /* --------------------------------------------------------------
     * Test for runtime‑specific AES‑256 support
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("256‑bit key works when unlimited‑strength policy is present, otherwise throws InvalidKeyException")
    void createAesEncryptionCipher_256BitKey_behaviorDependsOnJCEPolicy() {
        // 32 bytes
        String key256 = "1234567890abcdef1234567890abcdef";
        try {
            Cipher cipher = EncryptionUtilities.createAesEncryptionCipher(key256);
            // If we get here the runtime accepted the key.
            assertNotNull(cipher);
        } catch (InvalidKeyException e) {
            // Expected on JREs without unlimited‑strength jurisdiction policy.
            assertTrue(e.getMessage().toLowerCase().contains("illegal key size"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }
}