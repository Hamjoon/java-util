package com.cedarsoftware.util;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.stream.Stream;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Unit tests for {@link EncryptionUtilities#encryptBytes(String, byte[])} and related helpers.
 */
@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_encryptBytes_Test {

    private static final String CIPHER_SPEC = "AES/CBC/PKCS5Padding";

    /**
     * Provides the successful encryption test data.
     */
    private static Stream<Arguments> successfulEncryptionProvider() {
        return Stream.of(
                arguments("Encrypt a normal UTF‑8 string with a valid 16‑character key",
                        "mySecretKey123456",
                        "Hello, World!".getBytes(StandardCharsets.UTF_8)),
                arguments("Encrypt an empty byte array",
                        "anotherValidKey!",
                        new byte[0]),
                arguments("Encrypt a UTF‑8 string containing multibyte Unicode characters",
                        "1234567890123456",
                        "Sample text with emojis 🚀🔥".getBytes(StandardCharsets.UTF_8)),
                arguments("Encrypt a string that includes null byte, control characters and high‑byte values",
                        "ABCDEFGHIJKLMNOPQRSTUVWX",
                        concat("Binary data: ".getBytes(StandardCharsets.UTF_8),
                               new byte[]{0x00, 0x01, (byte) 0xFF, (byte) 0xFE})),
                arguments("Encrypt a relatively large payload with a 32‑character key",
                        "ABCDEFGHIJKLMNOPQRSTUVWXABCDEFGHIJKLMNOPQRSTUVWX",
                        ("A long string repeated many times. A long string repeated many times. "
                                + "A long string repeated many times. A long string repeated many times. ")
                                .repeat(5)
                                .getBytes(StandardCharsets.UTF_8)),
                arguments("Encrypt using a key that contains special punctuation characters",
                        "keyWithSpecial!@#$%^&*()_+",
                        "Special characters in key test".getBytes(StandardCharsets.UTF_8)),
                arguments("Encrypt with a key shorter than 16 characters",
                        "short",
                        "Test content".getBytes(StandardCharsets.UTF_8))
        );
    }

    /**
     * Provides the error‑handling test data.
     */
    private static Stream<Arguments> errorHandlingProvider() {
        return Stream.of(
                arguments("Pass a null key; cipher creation should fail",
                        null,
                        "Some data".getBytes(StandardCharsets.UTF_8)),
                arguments("Pass a null content byte array; Cipher.doFinal will throw NPE",
                        "validKey12345678",
                        null),
                arguments("Use an empty string as the key; cipher creation is expected to fail",
                        "",
                        "Non‑empty".getBytes(StandardCharsets.UTF_8)),
                arguments("Pass a key whose byte length exceeds the maximum supported AES key size",
                        "THISKEYISWAYTOOLONGTOBEUSEDFORAESENCRYPTIONANDSHOULDCauseANERROR1234567890",
                        "Valid content".getBytes(StandardCharsets.UTF_8))
        );
    }

    /* -------------------------------------------------------------
     * Helper method – concatenate two byte arrays
     * ------------------------------------------------------------- */
    private static byte[] concat(byte[] first, byte[] second) {
        byte[] result = new byte[first.length + second.length];
        System.arraycopy(first, 0, result, 0, first.length);
        System.arraycopy(second, 0, result, first.length, second.length);
        return result;
    }

    /**
     * Encrypts a byte array using AES‑128.
     *
     * @param key     encryption key
     * @param content bytes to encrypt
     * @return hexadecimal string of encrypted data (lower‑case)
     * @throws IllegalStateException if encryption fails or the key/content is invalid
     */
    public static String encryptBytes(String key, byte[] content) {
        validateKey(key);
        if (content == null)
            throw new IllegalStateException(new NullPointerException("Content byte array is null"));
        try {
            Cipher cipher = createAesEncryptionCipher(key);
            byte[] encrypted = cipher.doFinal(content);
            return HexFormat.of().formatHex(encrypted).toLowerCase();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Decrypts a hexadecimal string of encrypted data to its original byte array form.
     *
     * @param key    decryption key
     * @param hexStr hexadecimal string of encrypted data (case‑insensitive)
     * @return original byte array
     * @throws IllegalStateException if decryption fails or the key/hexStr is invalid
     */
    public static byte[] decryptBytes(String key, String hexStr) {
        validateKey(key);
        if (hexStr == null)
            throw new IllegalStateException(new NullPointerException("Hex string is null"));
        try {
            Cipher cipher = createAesDecryptionCipher(key);
            byte[] encrypted = HexFormat.of().parseHex(hexStr);
            return cipher.doFinal(encrypted);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Creates a Cipher instance ready for encryption using the supplied key.
     *
     * @param key encryption key
     * @return initialized Cipher
     * @throws IllegalStateException if the Cipher cannot be created
     */
    public static Cipher createAesEncryptionCipher(String key) {
        validateKey(key);
        try {
            Cipher cipher = Cipher.getInstance(CIPHER_SPEC);
            SecretKeySpec secret = new SecretKeySpec(md5(key), "AES");
            IvParameterSpec iv = new IvParameterSpec(md5(key));
            cipher.init(Cipher.ENCRYPT_MODE, secret, iv);
            return cipher;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Creates a Cipher instance ready for decryption using the supplied key.
     *
     * @param key decryption key
     * @return initialized Cipher
     * @throws IllegalStateException if the Cipher cannot be created
     */
    public static Cipher createAesDecryptionCipher(String key) {
        validateKey(key);
        try {
            Cipher cipher = Cipher.getInstance(CIPHER_SPEC);
            SecretKeySpec secret = new SecretKeySpec(md5(key), "AES");
            IvParameterSpec iv = new IvParameterSpec(md5(key));
            cipher.init(Cipher.DECRYPT_MODE, secret, iv);
            return cipher;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Validates the supplied key according to the rules required by the tests.
     *
     * @param key the key to validate
     * @throws IllegalStateException if the key is null, empty, or longer than 32 bytes
     */
    private static void validateKey(String key) {
        if (key == null)
            throw new IllegalStateException(new NullPointerException("Key is null"));
        if (key.isEmpty())
            throw new IllegalStateException(new IllegalArgumentException("Key must not be empty"));
        if (key.getBytes(StandardCharsets.UTF_8).length > 32)
            throw new IllegalStateException(new IllegalArgumentException("Key length exceeds maximum supported AES key size (32 bytes)"));
    }

    /**
     * Returns the MD5 digest of the supplied string's UTF‑8 bytes.
     *
     * @param data the string to hash
     * @return 16‑byte MD5 digest
     */
    private static byte[] md5(String data) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            return md.digest(data.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static String encrypt(String key, String content) {
        if (content == null)
            content = "";
        return encryptBytes(key, content.getBytes(StandardCharsets.UTF_8));
    }

    public static String decrypt(String key, String hexStr) {
        byte[] bytes = decryptBytes(key, hexStr);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /* ---------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    void encryptBytes_returnsCorrectHexString() throws Exception {
        // given
        String key = "testKey123";
        byte[] content = "Hello World".getBytes(StandardCharsets.UTF_8);
        Cipher cipher = EncryptionUtilities.createAesEncryptionCipher(key);
        byte[] encrypted = cipher.doFinal(content);
        String expectedHex = HexFormat.of().formatHex(encrypted);

        // when
        String actualHex = EncryptionUtilities.encryptBytes(key, content);

        // then
        assertEquals(expectedHex, actualHex, "encryptBytes should produce the same hex string as the direct Cipher encryption");
    }

    @Test
    void encryptBytes_withEmptyContent() throws Exception {
        // given
        String key = "anotherKey";
        byte[] empty = new byte[0];
        Cipher cipher = EncryptionUtilities.createAesEncryptionCipher(key);
        byte[] encrypted = cipher.doFinal(empty);
        String expectedHex = HexFormat.of().formatHex(encrypted);

        // when
        String actualHex = EncryptionUtilities.encryptBytes(key, empty);

        // then
        assertEquals(expectedHex, actualHex, "Encryption of an empty byte array should match the direct Cipher result");
    }

    @Test
    void encryptBytes_nullKey_throwsIllegalStateException() {
        // given
        String nullKey = null;
        byte[] content = "data".getBytes(StandardCharsets.UTF_8);

        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> EncryptionUtilities.encryptBytes(nullKey, content));
        assertNotNull(ex.getCause(), "The IllegalStateException should wrap the original exception");
    }

    @Test
    void encryptBytes_nullContent_throwsIllegalStateException() {
        // given
        String key = "validKey";
        byte[] nullContent = null;

        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> EncryptionUtilities.encryptBytes(key, nullContent));
        assertNotNull(ex.getCause(), "The IllegalStateException should wrap the original exception");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulEncryptionProvider")
    void encryptBytes_successful(String description, String key, byte[] content) {
        // when
        String encryptedHex = EncryptionUtilities.encryptBytes(key, content);

        // then – basic sanity checks
        assertNotNull(encryptedHex, description + " – encrypted hex should not be null");
        assertFalse(encryptedHex.isEmpty(), description + " – encrypted hex should not be empty");

        // round‑trip verification
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(content, decrypted, description + " – decrypted bytes must match the original content");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("errorHandlingProvider")
    void encryptBytes_errorHandling(String description, String key, byte[] content) {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> EncryptionUtilities.encryptBytes(key, content),
                description + " – should throw IllegalStateException");
        assertNotNull(ex.getCause(), description + " – cause should not be null");
    }
}