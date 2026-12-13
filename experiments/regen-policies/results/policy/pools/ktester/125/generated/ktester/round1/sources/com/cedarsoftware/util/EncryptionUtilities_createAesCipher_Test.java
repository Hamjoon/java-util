package com.cedarsoftware.util;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import javax.crypto.Cipher;
import java.security.Key;
import java.util.Base64;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.ParameterizedTest;
// import org.junit.jupiter.api.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.api.Assertions.*;

class EncryptionUtilities_createAesCipher_Test {

    /**
     * Sample key used for all tests – the actual value is not important as long as it is consistent.
     */
    private static final String SAMPLE_KEY = "mySuperSecretKey";

    /**
     * Plain‑text used for the round‑trip encryption / decryption test.
     */
    private static final String PLAINTEXT = "The quick brown fox jumps over the lazy dog";

    /**
     * Simple round‑trip test used by many parameterized cases.
     */
    private static void assertEncryptionRoundTrip(String key) throws Exception {
        Cipher enc = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        byte[] encrypted = enc.doFinal(PLAINTEXT.getBytes(StandardCharsets.UTF_8));
        Cipher dec = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        byte[] decrypted = dec.doFinal(encrypted);
        assertEquals(PLAINTEXT, new String(decrypted, StandardCharsets.UTF_8), "Round‑trip with key [" + key + "] must return original plaintext");
    }

    /**
     * Data provider for a handful of valid key / mode combinations.
     */
    private static Stream<Arguments> validKeyAndModeProvider() {
        return Stream.of(Arguments.of("mySecretKey12345", Cipher.ENCRYPT_MODE, "Standard happy‑path encryption"), Arguments.of("anotherSecretKey", Cipher.DECRYPT_MODE, "Decryption mode – will be paired with encryption"), Arguments.of("wrapKeyExample12", Cipher.WRAP_MODE, "Wrap mode"), Arguments.of("unwrapKeyExample", Cipher.UNWRAP_MODE, "Unwrap mode"));
    }

    @Test
    void createAesCipher_EncryptionMode_InitialisesCipherCorrectly() throws Exception {
        Cipher cipher = EncryptionUtilities.createAesCipher(SAMPLE_KEY, Cipher.ENCRYPT_MODE);
        assertNotNull(cipher, "Cipher should not be null");
        assertEquals("AES", cipher.getAlgorithm(), "Cipher algorithm should be AES");
        // Verify that the cipher can actually encrypt.
        byte[] encrypted = cipher.doFinal(PLAINTEXT.getBytes(StandardCharsets.UTF_8));
        assertNotNull(encrypted, "Encryption should produce a non‑null byte array");
        assertTrue(encrypted.length > 0, "Encryption should produce data");
    }

    @Test
    void createAesCipher_DecryptionMode_RoundTripEncryptionDecryption() throws Exception {
        // Encrypt
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(SAMPLE_KEY, Cipher.ENCRYPT_MODE);
        byte[] encryptedBytes = encryptCipher.doFinal(PLAINTEXT.getBytes(StandardCharsets.UTF_8));
        // Decrypt
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(SAMPLE_KEY, Cipher.DECRYPT_MODE);
        byte[] decryptedBytes = decryptCipher.doFinal(encryptedBytes);
        String decrypted = new String(decryptedBytes, StandardCharsets.UTF_8);
        assertEquals(PLAINTEXT, decrypted, "Decrypted text must match the original plaintext");
    }

    @Test
    void createAesCipher_InvalidMode_ThrowsException() {
        int invalidMode = -999;
        Exception exception = assertThrows(Exception.class, () -> {
            EncryptionUtilities.createAesCipher(SAMPLE_KEY, invalidMode);
        });
        assertNotNull(exception, "An exception should be thrown for an invalid mode");
    }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validKeyAndModeProvider")
//     void createAesCipher_ValidKeyAndMode_Succeeds(String key, int mode, String description) throws Exception {
//         Cipher cipher = EncryptionUtilities.createAesCipher(key, mode);
//         assertNotNull(cipher, "Cipher should not be null for key: " + key);
//         assertEquals("AES", cipher.getAlgorithm(), "Algorithm must be AES");
//         switch(mode) {
//             case Cipher.ENCRYPT_MODE:
//             case Cipher.DECRYPT_MODE:
//                 // Simple encrypt‑then‑decrypt round‑trip
//                 assertEncryptionRoundTrip(key);
//                 break;
//             case Cipher.WRAP_MODE:
//                 // Wrap a dummy secret key and ensure no exception is thrown.
//                 Key dummy = new SecretKeySpec("dummyKey1234567".getBytes(StandardCharsets.UTF_8), "AES");
//                 byte[] wrapped = cipher.wrap(dummy);
//                 assertNotNull(wrapped, "Wrapped key bytes must not be null");
//                 assertTrue(wrapped.length > 0, "Wrapped key must contain data");
//                 break;
//             case Cipher.UNWRAP_MODE:
//                 // First wrap using the same key material, then unwrap.
//                 Cipher wrapCipher = EncryptionUtilities.createAesCipher(key, Cipher.WRAP_MODE);
//                 Key dummyKey = new SecretKeySpec("dummyKey1234567".getBytes(StandardCharsets.UTF_8), "AES");
//                 byte[] wrappedKey = wrapCipher.wrap(dummyKey);
//                 Key unwrapped = cipher.unwrap(wrappedKey, "AES", Cipher.SECRET_KEY);
//                 assertNotNull(unwrapped, "Unwrapped key must not be null");
//                 assertArrayEquals(dummyKey.getEncoded(), unwrapped.getEncoded(), "Unwrapped key bytes must match the original");
//                 break;
//             default:
//                 fail("Unexpected mode constant: " + mode);
//         }
//     }

    @Test
    void createAesCipher_NullKey_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.createAesCipher((String) null, Cipher.ENCRYPT_MODE), "Null key should cause NullPointerException");
    }

    @Test
    void createAesCipher_EmptyKey_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.createAesCipher("", Cipher.ENCRYPT_MODE), "Empty key string should cause IllegalArgumentException");
    }

    @Test
    void createAesCipher_WhitespaceOnlyKey_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.createAesCipher("    ", Cipher.ENCRYPT_MODE), "Whitespace‑only key should be rejected");
    }

    @Test
    void createAesCipher_UnicodeKey_RoundTripSucceeds() throws Exception {
        assertEncryptionRoundTrip("pässwörd🔑");
    }

    @Test
    void createAesCipher_KeyWithEmbeddedNullCharacter_RoundTripSucceeds() throws Exception {
        assertEncryptionRoundTrip("abc\u0000defghijklmnop");
    }

    @Test
    void createAesCipher_ExtremelyLongKey_ProducesUsableCipher() throws Exception {
        String longKey = "aVeryLongKey".repeat(100);
        assertEncryptionRoundTrip(longKey);
    }

    /**
     * Helper that converts a byte array to a Base64 string – useful for debugging failures.
     */
    @SuppressWarnings("unused")
    private static String toBase64(byte[] data) {
        return Base64.getEncoder().encodeToString(data);
    }
}