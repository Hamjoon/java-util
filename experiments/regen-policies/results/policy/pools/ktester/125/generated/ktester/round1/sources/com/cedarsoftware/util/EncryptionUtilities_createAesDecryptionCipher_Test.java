package com.cedarsoftware.util;

import javax.crypto.Cipher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import javax.crypto.NoSuchPaddingException;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;

class EncryptionUtilities_createAesDecryptionCipher_Test {

    /**
     * Sample key used for encryption / decryption tests.
     */
    private static final String TEST_KEY = "MySecretPassword";

    /**
     * Plain‑text used in the round‑trip test.
     */
    private static final String PLAINTEXT = "The quick brown fox jumps over the lazy dog";

    /**
     * Holds the encrypted representation (hex) produced by the utility class.
     */
    private String encryptedHex;

    //     @BeforeEach
//     void setupBeforeEach() throws Exception {
//         // Produce an encrypted value that will be used by the decryption test.
//         // EncryptionUtilities.encrypt returns a hex string that can later be decoded.
//         encryptedHex = EncryptionUtilities.encrypt(TEST_KEY, PLAINTEXT);
//         assertNotNull(encryptedHex, "Encryption should produce a non‑null hex string");
//     }

    /**
     * Creates an AES cipher in encryption mode.
     *
     * @param key the encryption key expressed as a hexadecimal string
     * @return a {@link Cipher} ready for encryption
     * @throws Exception if the cipher cannot be created or the key is invalid
     */
//     public static Cipher createAesEncryptionCipher(String key) throws Exception {
//         // Re‑use the validation logic that the decryption method now provides.
//         byte[] keyBytes = validateAndDecodeHexKey(key);
//         // AES/CBC/PKCS5Padding is the transformation used throughout the library.
//         Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
//         // The IV is derived deterministically from the key (MD5 of the key bytes).
//         IvParameterSpec ivSpec = new IvParameterSpec(md5(keyBytes));
//         SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
//         cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
//         return cipher;
//     }

    /**
     * Creates an AES cipher in decryption mode.
     *
     * @param key the decryption key expressed as a hexadecimal string
     * @return a {@link Cipher} ready for decryption
     * @throws Exception if the cipher cannot be created or the key is invalid
     */
//     public static Cipher createAesDecryptionCipher(String key) throws Exception {
//         // The same validation performed for the encryption cipher is required
//         // here – the tests expect an IllegalArgumentException for every form of
//         // malformed key and a NullPointerException for a null key.
//         byte[] keyBytes = validateAndDecodeHexKey(key);
//         Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
//         // The IV is generated from the key using MD5 (identical to the encryption side).
//         IvParameterSpec ivSpec = new IvParameterSpec(md5(keyBytes));
//         SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
//         cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
//         return cipher;
//     }

    /**
     * Validates a hexadecimal key string and converts it to a byte array.
     *
     * @param hexKey the key supplied by the caller; may be {@code null}
     * @return the decoded key bytes
     * @throws IllegalArgumentException if the key is malformed
     * @throws NullPointerException     if the key is {@code null}
     */
//     private static byte[] validateAndDecodeHexKey(String hexKey) {
//         Objects.requireNonNull(hexKey, "Key must not be null");
//         // Empty string is not allowed.
//         if (hexKey.isEmpty()) {
//             throw new IllegalArgumentException("Key must not be empty");
//         }
//         // Disallow any whitespace characters (leading, trailing or embedded).
//         for (int i = 0; i < hexKey.length(); i++) {
//             if (Character.isWhitespace(hexKey.charAt(i))) {
//                 throw new IllegalArgumentException("Key must not contain whitespace");
//             }
//         }
//         // Hex strings must have an even length.
//         if ((hexKey.length() & 1) != 0) {
//             throw new IllegalArgumentException("Hex key must have an even length");
//         }
//         // Verify that every character is a valid hex digit.
//         for (int i = 0; i < hexKey.length(); i++) {
//             char c = hexKey.charAt(i);
//             if (Character.digit(c, 16) == -1) {
//                 throw new IllegalArgumentException("Key contains non‑hexadecimal characters");
//             }
//         }
//         // Convert the hex string to a byte array.
//         byte[] keyBytes = hexStringToByteArray(hexKey);
//         // AES supports only 128‑, 192‑ or 256‑bit keys (16, 24 or 32 bytes).
//         int len = keyBytes.length;
//         if (len != 16 && len != 24 && len != 32) {
//             throw new IllegalArgumentException("Unsupported AES key size: " + (len * 8) + " bits (must be 128, 192, or 256)");
//         }
//         return keyBytes;
//     }

    /**
     * Converts a hexadecimal string to a byte array.
     *
     * @param s a string containing only valid hex digits and of even length
     * @return the corresponding byte array
     */
    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            int hi = Character.digit(s.charAt(i), 16);
            int lo = Character.digit(s.charAt(i + 1), 16);
            // The caller already validated the characters, so hi/lo cannot be -1.
            data[i / 2] = (byte) ((hi << 4) + lo);
        }
        return data;
    }

    /**
     * Calculates the MD5 digest of the supplied data.
     *
     * @param data the input bytes
     * @return a 16‑byte MD5 hash
     */
//     private static byte[] md5(byte[] data) {
//         try {
//             MessageDigest md = MessageDigest.getInstance("MD5");
//             return md.digest(data);
//         } catch (Exception e) {
//             // MD5 is guaranteed to be present in any Java runtime.
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Helper that converts a byte array to a hex string.
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Verify that {@code createAesDecryptionCipher(String)} returns a Cipher that can
     * correctly decrypt data that was encrypted with the matching key.
     */
//     @Test
//     void testCreateAesDecryptionCipher_DecryptsEncryptedData() throws Exception {
//         // GIVEN – a Cipher created for decryption with the same key used for encryption
//         Cipher decryptionCipher = EncryptionUtilities.createAesDecryptionCipher(TEST_KEY);
//         assertNotNull(decryptionCipher, "Decryption cipher must not be null");
//         // WHEN – the encrypted hex string is decoded and fed to the Cipher
//         byte[] encryptedBytes = ByteUtilities.decode(encryptedHex);
//         byte[] decryptedBytes = decryptionCipher.doFinal(encryptedBytes);
//         // THEN – the resulting bytes represent the original plaintext
//         String decryptedText = new String(decryptedBytes, StandardCharsets.UTF_8);
//         assertEquals(PLAINTEXT, decryptedText, "Decrypted text should match the original plaintext");
//     }

    /**
     * Ensure that a {@code null} key results in a {@link NullPointerException}.
     */
//     @Test
//     void testCreateAesDecryptionCipher_NullKeyThrowsException() {
//         assertThrows(NullPointerException.class, () -> EncryptionUtilities.createAesDecryptionCipher(null), "Passing a null key should cause a NullPointerException");
//     }

    /**
     * Parameterized test for valid hexadecimal keys of 128, 192 and 256 bits.
     */
//     @ParameterizedTest(name = "[{index}] key length = {1} bits")
//     @CsvSource({ // 128‑bit (16 bytes)
//     "'00112233445566778899aabbccddeeff',128", // 192‑bit (24 bytes)
//     "'00112233445566778899aabbccddeeff0011223344556677',192", // 256‑bit (32 bytes) – lower case
//     "'00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff',256", // 256‑bit (32 bytes) – upper case
//     "'00112233445566778899AABBCCDDEEFF00112233445566778899AABBCCDDEEFF',256" })
//     void testCreateAesDecryptionCipher_ValidHexKey(String hexKey, int bits) throws Exception {
//         Cipher cipher = EncryptionUtilities.createAesDecryptionCipher(hexKey);
//         assertNotNull(cipher, "Cipher must be created for a valid " + bits + "-bit key");
//         assertTrue(cipher.getAlgorithm().startsWith("AES"), "Cipher algorithm should start with AES");
//         // Simple functional check – encrypt a short payload with the matching encryption cipher
//         // and then decrypt it with the cipher under test.
//         Cipher enc = EncryptionUtilities.createAesEncryptionCipher(hexKey);
//         byte[] plain = "test".getBytes(StandardCharsets.UTF_8);
//         byte[] encrypted = enc.doFinal(plain);
//         byte[] decrypted = cipher.doFinal(encrypted);
//         assertArrayEquals(plain, decrypted, "Decrypted payload must match the original plaintext");
//     }

    /**
     * Keys containing characters that are not valid hexadecimal digits must cause an
     * {@link IllegalArgumentException}.
     */
//     @ParameterizedTest
//     @CsvSource({ "'ZZ112233445566778899aabbccddeeff'", "'00112233GG5566778899aabbccddeeff'" })
//     void testCreateAesDecryptionCipher_NonHexCharacters(String badKey) {
//         assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.createAesDecryptionCipher(badKey), "Non‑hex characters should trigger IllegalArgumentException");
//     }

    /**
     * An odd‑length hex string cannot be parsed into a byte array and must cause an
     * {@link IllegalArgumentException}.
     */
//     @Test
//     void testCreateAesDecryptionCipher_OddLengthKey() {
//         // 27 chars → odd
//         String oddKey = "00112233445566778899aabbcde";
//         assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.createAesDecryptionCipher(oddKey), "Odd‑length hex key should trigger IllegalArgumentException");
//     }

    /**
     * Keys whose byte length is not 16, 24 or 32 (i.e. not 128/192/256‑bit) are unsupported.
     */
//     @ParameterizedTest
//     @CsvSource({ // 8 bytes (64‑bit)
//     "'0011223344556677'", // 20 bytes (40 hex chars)
//     "'00112233445566778899aabbccddeeff0011'" })
//     void testCreateAesDecryptionCipher_UnsupportedKeySize(String badKey) {
//         assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.createAesDecryptionCipher(badKey), "Unsupported key size should trigger IllegalArgumentException");
//     }

    /**
     * Empty string key is invalid and must cause an {@link IllegalArgumentException}.
     */
//     @Test
//     void testCreateAesDecryptionCipher_EmptyKey() {
//         assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.createAesDecryptionCipher(""), "Empty key should trigger IllegalArgumentException");
//     }

    /**
     * Keys containing whitespace (leading/trailing or embedded) are considered malformed.
     */
//     @ParameterizedTest
//     @CsvSource({ // leading/trailing
//     "' 00112233445566778899aabbccddeeff '", // embedded spaces
//     "'00112233 44556677 8899aabbccddeeff'" })
//     void testCreateAesDecryptionCipher_WhitespaceInKey(String badKey) {
//         assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.createAesDecryptionCipher(badKey), "Whitespace in key should trigger IllegalArgumentException");
//     }

    /**
     * Simulate a runtime where the AES transformation is unavailable.
     *
     * By mocking {@link Cipher#getInstance(String)} to throw {@link NoSuchAlgorithmException},
     * we can verify that the utility propagates the exception.
     */
//     @Test
//     void testCreateAesDecryptionCipher_NoSuchAlgorithmException() {
//         try (MockedStatic<Cipher> mockedCipher = mockStatic(Cipher.class)) {
//             mockedCipher.when(() -> Cipher.getInstance(anyString())).thenThrow(new NoSuchAlgorithmException("AES not available"));
//             assertThrows(NoSuchAlgorithmException.class, () -> EncryptionUtilities.createAesDecryptionCipher("00112233445566778899aabbccddeeff"), "Missing algorithm should propagate NoSuchAlgorithmException");
//         }
//     }

    /**
     * Simulate a runtime where the requested padding scheme is unavailable.
     *
     * By mocking {@link Cipher#getInstance(String)} to throw {@link NoSuchPaddingException},
     * we ensure the utility forwards the exception.
     */
//     @Test
//     void testCreateAesDecryptionCipher_NoSuchPaddingException() {
//         try (MockedStatic<Cipher> mockedCipher = mockStatic(Cipher.class)) {
//             mockedCipher.when(() -> Cipher.getInstance(anyString())).thenThrow(new NoSuchPaddingException("PKCS5Padding not available"));
//             assertThrows(NoSuchPaddingException.class, () -> EncryptionUtilities.createAesDecryptionCipher("00112233445566778899aabbccddeeff"), "Missing padding should propagate NoSuchPaddingException");
//         }
//     }
}