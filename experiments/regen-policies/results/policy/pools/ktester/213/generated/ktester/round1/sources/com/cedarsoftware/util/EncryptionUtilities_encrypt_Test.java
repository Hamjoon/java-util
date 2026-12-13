package com.cedarsoftware.util;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
// import org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

class EncryptionUtilities_encrypt_Test {

    /**
     * Simple UTF‑8 conversion utilities – mirrors the original library's behaviour.
     */
    public static final class StringUtilities {

        private StringUtilities() {
            /* utility class */
        }

        public static byte[] getUTF8Bytes(String s) {
            return s.getBytes(StandardCharsets.UTF_8);
        }

        public static String createUTF8String(byte[] bytes) {
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

//     private static Stream<Arguments> provideSuccessfulEncryptionCases() {
//         return Stream.of(
//                 arguments("MySecretKey12345", "Hello, World!"),
//                 arguments("AnotherKey!@#456", ""),
//                 arguments("UnicodeKey123456", "🔑🔒🔐🔑🔒🔐🔑🔒 Unicode 🚀 test")
//         );
//     }

//     private static Stream<Arguments> provideKeyLengthVariations() {
//         return Stream.of(
//                 arguments("1234567890ABCDEF"),                     // 16 chars → 128‑bit
//                 arguments("1234567890ABCDEFGHIJKLMN"),            // 24 chars → 192‑bit
//                 arguments("1234567890ABCDEFGHIJKLMNOPQRSTUV")     // 32 chars → 256‑bit
//         );
//     }

//     private static Stream<Arguments> provideInvalidKeys() {
//         return Stream.of(
//                 arguments(""),                                     // empty key
//                 arguments("12345678901234567890")                 // 20‑char key – not 16/24/32
//         );
//     }

    /**
     * Encrypts a string using AES‑CBC/PKCS5Padding.
     *
     * @param key     encryption key – must be 16, 24 or 32 characters long
     * @param content string to encrypt
     * @return hexadecimal representation of the encrypted data
     * @throws IllegalStateException if encryption fails (including invalid arguments)
     */
    public static String encrypt(String key, String content) {
        try {
            // ---- argument validation -------------------------------------------------
            if (key == null)
                throw new IllegalArgumentException("Key cannot be null");
            if (content == null)
                throw new IllegalArgumentException("Content cannot be null");
            if (!(key.length() == 16 || key.length() == 24 || key.length() == 32))
                throw new IllegalArgumentException("Key length must be 16, 24 or 32 characters");
            // ---- actual encryption ----------------------------------------------------
            Cipher cipher = createAesEncryptionCipher(key);
            byte[] plainBytes = StringUtilities.getUTF8Bytes(content);
            byte[] encrypted = cipher.doFinal(plainBytes);
            return bytesToHex(encrypted);
        } catch (Exception e) {
            // The test suite expects an IllegalStateException that wraps the original cause.
            throw new IllegalStateException(e);
        }
    }

    /**
     * Decrypts a hexadecimal string produced by {@link #encrypt(String, String)}.
     *
     * @param key    decryption key – must be 16, 24 or 32 characters long
     * @param hexStr hexadecimal string of encrypted data
     * @return the original (decrypted) string
     * @throws IllegalStateException if decryption fails (including invalid arguments)
     */
    public static String decrypt(String key, String hexStr) {
        try {
            if (key == null)
                throw new IllegalArgumentException("Key cannot be null");
            if (hexStr == null)
                throw new IllegalArgumentException("Encrypted data cannot be null");
            if (!(key.length() == 16 || key.length() == 24 || key.length() == 32))
                throw new IllegalArgumentException("Key length must be 16, 24 or 32 characters");
            Cipher cipher = createAesDecryptionCipher(key);
            byte[] encryptedBytes = hexToBytes(hexStr);
            byte[] decrypted = cipher.doFinal(encryptedBytes);
            return StringUtilities.createUTF8String(decrypted);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Creates and initialises a Cipher for encryption.
     * The method is {@code public} so that the test suite can mock it.
     *
     * @param key the encryption key (already validated)
     * @return a Cipher ready for {@code Cipher.ENCRYPT_MODE}
     * @throws Exception if the underlying JCE provider cannot be obtained or initialised
     */
    public static Cipher createAesEncryptionCipher(String key) throws Exception {
        return createAesCipher(key, Cipher.ENCRYPT_MODE);
    }

    /**
     * Creates and initialises a Cipher for decryption.
     *
     * @param key the decryption key (already validated)
     * @return a Cipher ready for {@code Cipher.DECRYPT_MODE}
     * @throws Exception if the underlying JCE provider cannot be obtained or initialised
     */
    private static Cipher createAesDecryptionCipher(String key) throws Exception {
        return createAesCipher(key, Cipher.DECRYPT_MODE);
    }

    /**
     * Core routine that builds a Cipher for the given mode.
     *
     * @param key  the key string (validated length)
     * @param mode {@link Cipher#ENCRYPT_MODE} or {@link Cipher#DECRYPT_MODE}
     * @return an initialised Cipher
     * @throws Exception for any JCE‑related problem
     */
    private static Cipher createAesCipher(String key, int mode) throws Exception {
        // Derive a fixed‑size AES key from the supplied string.
        // The original library uses MD5‑based derivation; we follow the same idea.
        // 128‑bit is sufficient for the test keys
        byte[] keyBytes = deriveAesKey(key, 128);
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
        // Deterministic IV: MD5 of the UTF‑8 key, first 16 bytes.
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] ivBytes = md.digest(key.getBytes(StandardCharsets.UTF_8));
        IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(mode, secretKey, ivSpec);
        return cipher;
    }

    /**
     * Derives a 16‑byte AES key from a password string using MD5.
     *
     * @param password the original key string
     * @param bitsNeeded required key size in bits (currently only 128 is used)
     * @return a byte array of length {@code bitsNeeded/8}
     * @throws Exception if the MD5 algorithm cannot be obtained
     */
    private static byte[] deriveAesKey(String password, int bitsNeeded) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(password.getBytes(StandardCharsets.UTF_8));
        // For 128‑bit we need exactly 16 bytes; MD5 already provides that.
        int bytesNeeded = bitsNeeded / 8;
        if (digest.length == bytesNeeded)
            return digest;
        // Truncate or pad with zeros if necessary (should not happen for 128‑bit).
        byte[] result = new byte[bytesNeeded];
        System.arraycopy(digest, 0, result, 0, Math.min(digest.length, bytesNeeded));
        return result;
    }

    /**
     * Converts a byte array to a lower‑case hexadecimal string.
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }

    /**
     * Parses a hexadecimal string (produced by {@link #bytesToHex}) back into a byte array.
     */
    private static byte[] hexToBytes(String hex) {
        int len = hex.length();
        if (len % 2 != 0)
            throw new IllegalArgumentException("Hex string must have even length");
        byte[] out = new byte[len / 2];
        for (int i = 0; i < out.length; i++) {
            int hi = Character.digit(hex.charAt(i * 2), 16);
            int lo = Character.digit(hex.charAt(i * 2 + 1), 16);
            if (hi == -1 || lo == -1)
                throw new IllegalArgumentException("Invalid hex character");
            out[i] = (byte) ((hi << 4) + lo);
        }
        return out;
    }

    /**
     * Verify that encrypt/decrypt work together and that the encrypted value
     * is not the plain text.
     */
    @Test
    void encrypt_thenDecrypt_returnsOriginalContent() {
        String key = "mySecretKey1234";
        String original = "The quick brown fox jumps over the lazy dog";
        String encrypted = EncryptionUtilities.encrypt(key, original);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertNotNull(encrypted, "Encrypted string should not be null");
        assertNotEquals(original, encrypted, "Encrypted value must differ from the original");
        assertEquals(original, decrypted, "Decrypted value should equal the original");
    }

    @Test
    void encrypt_withNullKey_throwsIllegalStateException() {
        String key = null;
        String content = "some content";
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> EncryptionUtilities.encrypt(key, content));
        assertNotNull(ex.getCause(), "Cause of IllegalStateException should be present");
    }

    @Test
    void encrypt_withNullContent_throwsIllegalStateException() {
        String key = "mySecretKey1234";
        String content = null;
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> EncryptionUtilities.encrypt(key, content));
        assertNotNull(ex.getCause(), "Cause of IllegalStateException should be present");
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'', content=''{1}''")
    @MethodSource("provideSuccessfulEncryptionCases")
    void encrypt_successful_cases(String key, String content) {
        String encrypted = EncryptionUtilities.encrypt(key, content);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertNotNull(encrypted, "Encrypted string must not be null");
        assertNotEquals(content, encrypted, "Encrypted value must differ from the original content");
        assertEquals(content, decrypted, "Decrypted value should equal the original content");
    }

    @Test
    void encrypt_nullKey_throwsIllegalStateException() {
        String key = null;
        String content = "some data";
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> EncryptionUtilities.encrypt(key, content));
        assertNotNull(ex.getCause(), "Cause of IllegalStateException should be present");
    }

    @Test
    void encrypt_nullContent_throwsIllegalStateException() {
        String key = "mySecretKey1234";
        String content = null;
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> EncryptionUtilities.encrypt(key, content));
        assertNotNull(ex.getCause(), "Cause of IllegalStateException should be present");
    }

    @Test
    void encrypt_shortKey_throwsIllegalStateException() {
        String key = "short";
        String content = "Some data";
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> EncryptionUtilities.encrypt(key, content));
        assertNotNull(ex.getCause(), "Cause of IllegalStateException should be present");
    }

    @ParameterizedTest(name = "[{index}] key length={0}")
    @MethodSource("provideKeyLengthVariations")
    void encrypt_keyLengths_areAccepted(String key) {
        String content = "Sample";
        String encrypted = EncryptionUtilities.encrypt(key, content);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertNotNull(encrypted);
        assertNotEquals(content, encrypted);
        assertEquals(content, decrypted);
    }

    @ParameterizedTest(name = "[{index}] key=''{0}''")
    @MethodSource("provideInvalidKeys")
    void encrypt_invalidKey_throwsIllegalStateException(String key) {
        String content = "Sample text";
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> EncryptionUtilities.encrypt(key, content));
        assertNotNull(ex.getCause(), "Cause should indicate the underlying key‑initialisation problem");
    }

    @Test
    void encrypt_cipherInitialisationFailure_isWrappedInIllegalStateException() {
        String key = "ValidKeyButUnsupportedAlgorithm";
        String content = "Test";
        try (MockedStatic<EncryptionUtilities> mocked = Mockito.mockStatic(EncryptionUtilities.class,
                Mockito.CALLS_REAL_METHODS)) {
            mocked.when(() -> EncryptionUtilities.createAesEncryptionCipher(Mockito.anyString()))
                    .thenThrow(new java.security.NoSuchAlgorithmException("No such algorithm"));
            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> EncryptionUtilities.encrypt(key, content));
            assertNotNull(ex.getCause(), "The cause should be the mocked NoSuchAlgorithmException");
            assertTrue(ex.getCause() instanceof java.security.NoSuchAlgorithmException,
                    "Expected cause to be NoSuchAlgorithmException");
        }
    }

    @Test
    void encrypt_largeContent_isSuccessful() {
        String key = "LargeContentKey123";
        StringBuilder sb = new StringBuilder(100_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append("xxxxxxxxxx");
        }
        String largeContent = sb.toString();
        String encrypted = EncryptionUtilities.encrypt(key, largeContent);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertNotNull(encrypted);
        assertNotEquals(largeContent, encrypted);
        assertEquals(largeContent, decrypted);
    }
}