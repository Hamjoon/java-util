package com.cedarsoftware.util;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_encrypt_Test {

    /**
     * A simple regular expression that matches a lower‑case hexadecimal string.
     */
    private static final Pattern HEX_PATTERN = Pattern.compile("^[0-9a-f]+$");

    private static final String SAMPLE_KEY = "mySecretPassword";

    private static final String SAMPLE_CONTENT = "The quick brown fox jumps over the lazy dog";

    /**
     * Hex characters used for conversion – lower‑case to satisfy the tests.
     */
    private static final char[] HEX_ARRAY = "0123456789abcdef".toCharArray();

    private static Stream<Arguments> successfulEncryptionProvider() {
        return Stream.of(
                Arguments.of("0123456789abcdef", "Hello World"),
                Arguments.of("0123456789abcdef0123456789abcdef", "")
        );
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(
                Arguments.of(null, "test"),
                Arguments.of("short", "test"),
                Arguments.of("0123456789abcdef", null),
                Arguments.of("", "test"),
                Arguments.of("zzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzz", "sample"),
                Arguments.of("0123456789abcde", "data"),
                Arguments.of(null, null)
        );
    }

    /**
     * Encrypts a string using AES‑128/192/256 (depending on the key length).
     *
     * @param key     encryption key expressed as a string (must be 16, 24 or 32 bytes when UTF‑8 encoded)
     * @param content string to encrypt (may be empty but not {@code null})
     * @return hexadecimal string of encrypted data (lower‑case)
     * @throws IllegalStateException if encryption fails or inputs are invalid
     */
    public static String encrypt(String key, String content) {
        if (key == null)
            throw new IllegalStateException("Key cannot be null");
        if (content == null)
            throw new IllegalStateException("Content cannot be null");
        try {
            byte[] keyBytes = validateAndConvertKey(key);
            byte[] iv = deriveIv(keyBytes);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new IvParameterSpec(iv));
            byte[] plain = content.getBytes(StandardCharsets.UTF_8);
            byte[] encrypted = cipher.doFinal(plain);
            return toHex(encrypted);
        } catch (Exception e) {
            throw new IllegalStateException("Encryption failed", e);
        }
    }

    /**
     * Decrypts a hexadecimal string produced by {@link #encrypt(String, String)}.
     *
     * @param key    decryption key (same format as for {@code encrypt})
     * @param hexStr hexadecimal string of encrypted data
     * @return original plaintext string
     * @throws IllegalStateException if decryption fails or inputs are invalid
     */
    public static String decrypt(String key, String hexStr) {
        if (key == null)
            throw new IllegalStateException("Key cannot be null");
        if (hexStr == null)
            throw new IllegalStateException("Encrypted data cannot be null");
        try {
            byte[] keyBytes = validateAndConvertKey(key);
            byte[] iv = deriveIv(keyBytes);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new IvParameterSpec(iv));
            byte[] encrypted = fromHex(hexStr);
            byte[] decrypted = cipher.doFinal(encrypted);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Decryption failed", e);
        }
    }

    /**
     * Encrypts a byte array and returns a lower‑case hexadecimal string.
     *
     * @param key     encryption key (same format as for {@code encrypt})
     * @param content bytes to encrypt
     * @return hexadecimal string of encrypted data
     * @throws IllegalStateException if encryption fails
     */
    public static String encryptBytes(String key, byte[] content) {
        if (key == null)
            throw new IllegalStateException("Key cannot be null");
        if (content == null)
            throw new IllegalStateException("Content cannot be null");
        try {
            byte[] keyBytes = validateAndConvertKey(key);
            byte[] iv = deriveIv(keyBytes);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new IvParameterSpec(iv));
            byte[] encrypted = cipher.doFinal(content);
            return toHex(encrypted);
        } catch (Exception e) {
            throw new IllegalStateException("Encryption (bytes) failed", e);
        }
    }

    /**
     * Decrypts a hexadecimal string produced by {@link #encryptBytes(String, byte[])}.
     *
     * @param key    decryption key (same format as for {@code encryptBytes})
     * @param hexStr hexadecimal string of encrypted data
     * @return original byte array
     * @throws IllegalStateException if decryption fails
     */
    public static byte[] decryptBytes(String key, String hexStr) {
        if (key == null)
            throw new IllegalStateException("Key cannot be null");
        if (hexStr == null)
            throw new IllegalStateException("Encrypted data cannot be null");
        try {
            byte[] keyBytes = validateAndConvertKey(key);
            byte[] iv = deriveIv(keyBytes);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new IvParameterSpec(iv));
            byte[] encrypted = fromHex(hexStr);
            return cipher.doFinal(encrypted);
        } catch (Exception e) {
            throw new IllegalStateException("Decryption (bytes) failed", e);
        }
    }

    /**
     * Validates the supplied key and converts it to a byte array.
     * The resulting length must be 16, 24 or 32 bytes.
     *
     * @param key key string (UTF‑8 encoded)
     * @return byte array containing the key material
     * @throws IllegalStateException if the key is malformed
     */
    private static byte[] validateAndConvertKey(String key) {
        if (key.isEmpty())
            throw new IllegalStateException("Key cannot be empty");
        byte[] bytes = key.getBytes(StandardCharsets.UTF_8);
        int len = bytes.length;
        if (len != 16 && len != 24 && len != 32) {
            throw new IllegalStateException(String.format(Locale.ROOT,
                    "Key length must be 16, 24 or 32 bytes (got %d)", len));
        }
        return bytes;
    }

    /**
     * Derives a deterministic IV from the key using MD5 (as documented in the
     * original library).  The IV is always 16 bytes.
     *
     * @param keyBytes key material
     * @return 16‑byte IV
     */
    private static byte[] deriveIv(byte[] keyBytes) {
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            return md5.digest(keyBytes);
        } catch (Exception e) {
            // MD5 is guaranteed to be present; this should never happen.
            throw new IllegalStateException("Unable to derive IV", e);
        }
    }

    /**
     * Converts a byte array to a lower‑case hexadecimal string.
     *
     * @param bytes input data
     * @return lower‑case hex representation
     */
    private static String toHex(byte[] bytes) {
        char[] hexChars = new char[bytes.length * 2];
        for (int j = 0; j < bytes.length; j++) {
            int v = bytes[j] & 0xFF;
            hexChars[j * 2] = HEX_ARRAY[v >>> 4];
            hexChars[j * 2 + 1] = HEX_ARRAY[v & 0x0F];
        }
        return new String(hexChars);
    }

    /**
     * Parses a lower‑case (or upper‑case) hexadecimal string into a byte array.
     *
     * @param hex hex string
     * @return byte array
     * @throws IllegalStateException if the string contains non‑hex characters
     */
    private static byte[] fromHex(String hex) {
        int len = hex.length();
        if ((len & 1) != 0)
            throw new IllegalStateException("Hex string must have even length");
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            int hi = Character.digit(hex.charAt(i), 16);
            int lo = Character.digit(hex.charAt(i + 1), 16);
            if (hi == -1 || lo == -1)
                throw new IllegalStateException("Invalid hex character in key or data");
            data[i / 2] = (byte) ((hi << 4) + lo);
        }
        return data;
    }

    /**
     * Creates a byte array suitable for use as an AES key from a string password.
     * This method is retained for compatibility with the original library.
     *
     * @param key        the password to derive the key from
     * @param bitsNeeded the required key length in bits (128, 192 or 256)
     * @return byte array containing the derived key
     * @throws IllegalStateException if the key cannot be derived
     */
    public static byte[] createCipherBytes(String key, int bitsNeeded) {
        if (key == null)
            throw new IllegalStateException("Key cannot be null");
        if (bitsNeeded % 8 != 0)
            throw new IllegalStateException("bitsNeeded must be a multiple of 8");
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(key.getBytes(StandardCharsets.UTF_8));
            int bytesNeeded = bitsNeeded / 8;
            if (bytesNeeded > digest.length) {
                byte[] extra = md.digest(digest);
                byte[] combined = new byte[bytesNeeded];
                System.arraycopy(digest, 0, combined, 0, digest.length);
                System.arraycopy(extra, 0, combined, digest.length, bytesNeeded - digest.length);
                return combined;
            }
            byte[] result = new byte[bytesNeeded];
            System.arraycopy(digest, 0, result, 0, bytesNeeded);
            return result;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to create cipher bytes", e);
        }
    }

    public static String calculateHash(MessageDigest d, byte[] bytes) {
        if (bytes == null || d == null)
            return null;
        return toHex(d.digest(bytes));
    }

    @Test
    @DisplayName("encrypt() returns a hex string that can be decrypted back to the original content")
    void encryptDecryptRoundTrip() {
        // given
        String key = SAMPLE_KEY;
        String original = SAMPLE_CONTENT;
        // when
        String encrypted = EncryptionUtilities.encrypt(key, original);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        // then
        assertNotNull(encrypted, "Encrypted value should not be null");
        assertTrue(HEX_PATTERN.matcher(encrypted).matches(), "Encrypted value should be a lower‑case hex string");
        assertEquals(original, decrypted, "Decrypted text must match the original content");
    }

    @Test
    @DisplayName("encrypt() produces a non‑null hex string for empty content")
    void encryptEmptyContent() {
        // given
        String key = SAMPLE_KEY;
        String empty = "";
        // when
        String encrypted = EncryptionUtilities.encrypt(key, empty);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        // then
        assertNotNull(encrypted, "Encrypted value should not be null even for empty input");
        assertTrue(HEX_PATTERN.matcher(encrypted).matches(), "Encrypted value should be a lower‑case hex string");
        assertEquals(empty, decrypted, "Decrypted empty string must be equal to the original empty string");
    }

    @Test
    @DisplayName("encrypt() throws IllegalStateException when the key is null")
    void encryptNullKeyThrows() {
        // given
        String nullKey = null;
        String content = SAMPLE_CONTENT;
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> EncryptionUtilities.encrypt(nullKey, content),
                "A null key should cause an IllegalStateException");
        assertNotNull(ex.getCause(), "The cause of the exception should be the underlying encryption error");
    }

    @Test
    @DisplayName("encrypt() throws IllegalStateException when the content is null")
    void encryptNullContentThrows() {
        // given
        String key = SAMPLE_KEY;
        String nullContent = null;
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> EncryptionUtilities.encrypt(key, nullContent),
                "A null content should cause an IllegalStateException");
        assertNotNull(ex.getCause(), "The cause of the exception should be the underlying encryption error");
    }

    /**
     * Successful encryption cases – verify that the output is a non‑null hex string,
     * that decryption yields the original plaintext, and that encrypting the same
     * data twice returns the identical ciphertext (deterministic AES‑CBC with a
     * key‑derived IV).
     */
    @ParameterizedTest(name = "[{index}] key=''{0}'', content=''{1}''")
    @MethodSource("successfulEncryptionProvider")
    @DisplayName("Successful encryption with various valid keys and contents")
    void successfulEncryption(String key, String content) {
        // when
        String encrypted = EncryptionUtilities.encrypt(key, content);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        String encryptedAgain = EncryptionUtilities.encrypt(key, content);
        // then
        assertNotNull(encrypted, "Encrypted value must not be null");
        assertTrue(HEX_PATTERN.matcher(encrypted).matches(), "Encrypted value must be a lower‑case hex string");
        assertEquals(content, decrypted, "Decrypted text must equal the original content");
        // deterministic output – same key/content must give identical ciphertext
        assertEquals(encrypted, encryptedAgain, "Encryption should be deterministic for the same key and content");
    }

    /**
     * Invalid input cases – each combination must result in an {@link IllegalStateException}.
     */
    @ParameterizedTest(name = "[{index}] key=''{0}'', content=''{1}''")
    @MethodSource("invalidInputProvider")
    @DisplayName("encrypt() throws IllegalStateException for invalid inputs")
    void encryptInvalidInputs(String key, String content) {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> EncryptionUtilities.encrypt(key, content),
                "Invalid input should cause IllegalStateException");
        assertNotNull(ex.getCause(), "The cause of the IllegalStateException should be the underlying encryption error");
    }
}