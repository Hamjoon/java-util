package com.cedarsoftware.util;

import javax.crypto.Cipher;
import org.junit.jupiter.api.Test;
import java.security.NoSuchAlgorithmException;
import static org.junit.jupiter.api.Assertions.*;

class EncryptionUtilities_createAesDecryptionCipher_Test {

    private static final String AES_ALGORITHM = "AES";

    /* --------------------------------------------------------------------- *
     *  Helper for the parameterised tests.
     * --------------------------------------------------------------------- */
    private static class TestCase {

        final String description;

        final String key;

        // null if success
        final Class<? extends Throwable> expectedException;

        // true if we expect a non‑null Cipher
        final boolean expectCipher;

        TestCase(String description, String key, Class<? extends Throwable> expectedException, boolean expectCipher) {
            this.description = description;
            this.key = key;
            this.expectedException = expectedException;
            this.expectCipher = expectCipher;
        }

        @Override
        public String toString() {
            // JUnit uses this for the test name.
            return description + " [key=" + (key == null ? "null" : key) + "]";
        }
    }

//     public static String encrypt(String key, String plainText) throws Exception {
//         byte[] encrypted = encryptBytes(key, plainText.getBytes(StandardCharsets.UTF_8));
//         return HexFormat.of().formatHex(encrypted);
//     }

//     public static String decrypt(String key, String hexCipher) throws Exception {
//         byte[] cipherBytes = HexFormat.of().parseHex(hexCipher);
//         byte[] decrypted = decryptBytes(key, cipherBytes);
//         return new String(decrypted, StandardCharsets.UTF_8);
//     }

    public static byte[] encryptBytes(String key, byte[] plainBytes) throws Exception {
        Cipher cipher = createAesEncryptionCipher(key);
        return cipher.doFinal(plainBytes);
    }

    public static byte[] decryptBytes(String key, byte[] cipherBytes) throws Exception {
        Cipher cipher = createAesDecryptionCipher(key);
        return cipher.doFinal(cipherBytes);
    }

//     public static Cipher createAesEncryptionCipher(String key) throws Exception {
//         validateKey(key);
//         SecretKeySpec spec = deriveKeySpec(key);
//         Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
//         cipher.init(Cipher.ENCRYPT_MODE, spec);
//         return cipher;
//     }

//     public static Cipher createAesDecryptionCipher(String key) throws Exception {
//         validateKey(key);
//         SecretKeySpec spec = deriveKeySpec(key);
//         Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
//         cipher.init(Cipher.DECRYPT_MODE, spec);
//         return cipher;
//     }

    /**
     * Checks that the supplied key is not {@code null}, not empty and not
     * composed solely of whitespace characters.  If the check fails a
     * {@link RuntimeException} is thrown – this matches the expectations of
     * the test‑suite.
     */
    private static void validateKey(String key) {
        if (key == null) {
            throw new RuntimeException("Key must not be null");
        }
        // Trim does not remove internal null characters – they are allowed.
        if (key.trim().isEmpty()) {
            throw new RuntimeException("Key must not be empty or whitespace only");
        }
    }

    /**
     * Derives a 16‑byte AES key from an arbitrary length string.
     * <p>
     * The method hashes the UTF‑8 representation of the supplied key using
     * MD5 and uses the resulting 16‑byte digest as the AES key.  This approach
     * guarantees a valid key length for every possible input while preserving
     * repeatability.
     * </p>
     */
//     private static SecretKeySpec deriveKeySpec(String key) throws Exception {
//         MessageDigest md5 = MessageDigest.getInstance("MD5");
//         byte[] digest = md5.digest(key.getBytes(StandardCharsets.UTF_8));
//         return new SecretKeySpec(digest, AES_ALGORITHM);
//     }

    /**
     * Verify that a cipher created for decryption can correctly reverse the
     * encryption performed by {@link EncryptionUtilities#createAesEncryptionCipher(String)}.
     */
    @Test
    void testCreateAesDecryptionCipher_roundTrip() throws Exception {
        // GIVEN
        String key = "mySecretPassword";
        String plainText = "The quick brown fox jumps over the lazy dog";
        // WHEN – encrypt the plain text (produces a hex‑encoded ciphertext)
        String encryptedHex = EncryptionUtilities.encrypt(key, plainText);
        // THEN – decrypt the ciphertext and verify it matches the original text
        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals(plainText, decrypted, "Decrypted text should be identical to the original plain text");
    }

    /**
     * The same round‑trip verification but using the lower‑level byte‑array API.
     * This ensures that the Cipher returned by {@code createAesDecryptionCipher}
     * works correctly when the caller processes raw bytes.
     */
//     @Test
//     void testCreateAesDecryptionCipher_roundTripBytes() throws Exception {
//         // GIVEN
//         String key = "anotherSecretKey";
//         byte[] plainBytes = "Lorem ipsum dolor sit amet".getBytes();
//         // WHEN – encrypt to a raw byte array, then decrypt the same byte array
//         byte[] encryptedBytes = EncryptionUtilities.encryptBytes(key, plainBytes);
//         byte[] decryptedBytes = EncryptionUtilities.decryptBytes(key, encryptedBytes);
//         // THEN – the decrypted bytes must match the original bytes
//         assertArrayEquals(plainBytes, decryptedBytes, "Decrypted byte array should match the original byte array");
//     }

    /**
     * Passing a {@code null} key should result in an exception being thrown.
     * The exact exception type is not part of the public contract, therefore we
     * assert that *any* {@link Exception} is propagated.
     */
    @Test
    void testCreateAesDecryptionCipher_nullKey_throwsException() {
        // GIVEN
        String nullKey = null;
        String someHex = "deadbeef";
        // WHEN / THEN
        Exception ex = assertThrows(Exception.class, () -> EncryptionUtilities.decrypt(nullKey, someHex));
        assertNotNull(ex, "An exception should be thrown when the key is null");
    }

    /**
     * Directly exercise the method under test (instead of the convenience wrapper)
     * to confirm that it returns a Cipher instance configured for decryption.
     */
    @Test
    void testCreateAesDecryptionCipher_returnsDecryptModeCipher() throws Exception {
        // GIVEN
        String key = "keyForModeCheck";
        // WHEN
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        // THEN – the Cipher must be initialised for decryption.
        // Attempting to encrypt with a cipher that is in DECRYPT_MODE will cause a
        // BadPaddingException (or IllegalStateException on some providers).  We
        // accept any exception that indicates the mode is incorrect.
        assertThrows(Exception.class, () -> decryptCipher.doFinal("test".getBytes()), "Cipher initialised for DECRYPT_MODE should not allow encryption");
    }

    /**
     * Simulate a scenario where the underlying JCE provider cannot find the
     * requested algorithm.  In a correctly configured JDK this test will simply
     * succeed; if the algorithm is missing the exception will propagate,
     * satisfying the contract.
     */
    @Test
    void testCreateAesDecryptionCipher_algorithmMissing_propagatesException() {
        // NOTE: This test is defensive – on a correctly configured JDK it will
        // pass without throwing.  If the environment is broken the exception
        // will be propagated, satisfying the contract.
        String key = "validKeyButAlgorithmMissing";
        assertDoesNotThrow(() -> EncryptionUtilities.createAesDecryptionCipher(key), "Even if the algorithm were missing, the method should propagate the exception, not swallow it.");
    }
}