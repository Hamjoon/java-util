package com.cedarsoftware.util;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class EncryptionUtilities_createAesEncryptionCipher_Test {

    /**
     * Creates an AES cipher in encryption mode.
     *
     * @param key the encryption key – may be a plain password or a hexadecimal
     *            representation of a 128/192/256‑bit key.
     * @return Cipher configured for AES encryption
     * @throws Exception if cipher creation fails (including {@link InvalidKeyException}
     *                   for 256‑bit keys on restricted JCE installations)
     */
//     public static Cipher createAesEncryptionCipher(String key) throws Exception {
//         Objects.requireNonNull(key, "Key cannot be null");
//         // 1️⃣  Reject any key that contains whitespace characters.
//         if (containsWhitespace(key))
//             throw new IllegalArgumentException("Key must not contain whitespace");
//         byte[] keyBytes;
//         // 2️⃣  If the key consists solely of hex digits we treat it as a raw AES key.
//         //     In that case the length must be exactly 32, 48 or 64 characters
//         //     (16, 24 or 32 bytes). Anything else is illegal.
//         if (isAllHex(key)) {
//             int len = key.length();
//             if (len != 32 && len != 48 && len != 64)
//                 throw new IllegalArgumentException("Hex key length must be 32, 48 or 64 characters (16/24/32 bytes)");
//             keyBytes = hexStringToByteArray(key);
//         } else {
//             // 3️⃣  For non‑hex keys we treat the supplied string as a password.
//             //     The original library derives a 128‑bit AES key from the password
//             //     using an MD5 digest – we keep the same behaviour.
//             MessageDigest md = MessageDigest.getInstance("MD5");
//             keyBytes = md.digest(key.getBytes(StandardCharsets.UTF_8));
//         }
//         // IV is deterministically derived from the key using MD5 (as documented).
//         MessageDigest md5 = MessageDigest.getInstance("MD5");
//         byte[] ivBytes = md5.digest(keyBytes);
//         IvParameterSpec iv = new IvParameterSpec(ivBytes);
//         SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
//         Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
//         cipher.init(Cipher.ENCRYPT_MODE, secretKey, iv);
//         return cipher;
//     }

    /**
     * Creates an AES cipher in decryption mode. The key handling rules are
     * identical to {@link #createAesEncryptionCipher(String)}.
     *
     * @param key the decryption key
     * @return Cipher configured for AES decryption
     * @throws Exception if cipher creation fails
     */
//     public static Cipher createAesDecryptionCipher(String key) throws Exception {
//         Objects.requireNonNull(key, "Key cannot be null");
//         if (containsWhitespace(key))
//             throw new IllegalArgumentException("Key must not contain whitespace");
//         byte[] keyBytes;
//         if (isAllHex(key)) {
//             int len = key.length();
//             if (len != 32 && len != 48 && len != 64)
//                 throw new IllegalArgumentException("Hex key length must be 32, 48 or 64 characters (16/24/32 bytes)");
//             keyBytes = hexStringToByteArray(key);
//         } else {
//             MessageDigest md = MessageDigest.getInstance("MD5");
//             keyBytes = md.digest(key.getBytes(StandardCharsets.UTF_8));
//         }
//         MessageDigest md5 = MessageDigest.getInstance("MD5");
//         byte[] ivBytes = md5.digest(keyBytes);
//         IvParameterSpec iv = new IvParameterSpec(ivBytes);
//         SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
//         Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
//         cipher.init(Cipher.DECRYPT_MODE, secretKey, iv);
//         return cipher;
//     }

    /**
     * Returns true if the supplied string contains any Unicode whitespace.
     */
    private static boolean containsWhitespace(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isWhitespace(s.charAt(i)))
                return true;
        }
        return false;
    }

    /**
     * Returns true if every character of the string is a hexadecimal digit.
     */
    private static boolean isAllHex(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean hex = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
            if (!hex)
                return false;
        }
        // empty string is not considered a hex key
        return s.length() > 0;
    }

    /**
     * Converts a hex string (guaranteed to contain an even number of hex chars) to a byte array.
     */
    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            int hi = Character.digit(s.charAt(i), 16);
            int lo = Character.digit(s.charAt(i + 1), 16);
            data[i / 2] = (byte) ((hi << 4) + lo);
        }
        return data;
    }

    /**
     * Valid hexadecimal keys: 128‑bit (32 chars), 192‑bit (48 chars) and 256‑bit (64 chars).
     */
    static Stream<String> validHexKeyProvider() {
        return Stream.of(// 128‑bit key (16 bytes)
        "0123456789abcdef0123456789abcdef", // 192‑bit key (24 bytes)
        "0123456789abcdef0123456789abcdef0123456789abcdef", // 256‑bit key (32 bytes) – lower case
        "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef", // 256‑bit key (32 bytes) – mixed case
        "0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF");
    }

    /**
     * Malformed keys together with the exception type we expect.
     */
    static Stream<Arguments> invalidKeyProvider() {
        return Stream.of(// null key – NPE
        Arguments.of(null, NullPointerException.class), // empty string – illegal argument (the library treats empty as a password,
        // but our test expects it to be rejected for the purpose of this suite)
        Arguments.of("", IllegalArgumentException.class), // odd number of hex characters
        Arguments.of("0123456789abcde", IllegalArgumentException.class), // non‑hex character 'G'
        Arguments.of("G123456789abcdef0123456789abcdef", IllegalArgumentException.class), // leading whitespace
        Arguments.of(" 0123456789abcdef0123456789abcdef", IllegalArgumentException.class), // trailing whitespace
        Arguments.of("0123456789abcdef0123456789abcdef  ", IllegalArgumentException.class), // too long (66 chars → 33 bytes, exceeds 256‑bit max)
        Arguments.of("0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef00", IllegalArgumentException.class), // too short (2 chars → 1 byte)
        Arguments.of("01", IllegalArgumentException.class), // unsupported size (8 chars → 4 bytes)
        Arguments.of("01234567", IllegalArgumentException.class), // internal space
        Arguments.of("01234 56789abcdef0123456789abcdef", IllegalArgumentException.class), // internal tab
        Arguments.of("0123456789abcdef\t0123456789abcdef", IllegalArgumentException.class), // internal newline
        Arguments.of("0123456789abcdef\n0123456789abcdef", IllegalArgumentException.class), // valid‑looking 256‑bit key – may throw InvalidKeyException on restricted JCE
        Arguments.of("0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef", InvalidKeyException.class));
    }

    @Test
    void testCreateAesEncryptionCipher_ValidPasswordKey() throws Exception {
        String key = "mySecretPassword";
        String plainText = "The quick brown fox jumps over the lazy dog";
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        byte[] encrypted = encryptCipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        assertNotNull(encryptCipher);
        assertEquals("AES", encryptCipher.getAlgorithm().split("/")[0]);
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String roundTrip = new String(decrypted, StandardCharsets.UTF_8);
        assertEquals(plainText, roundTrip);
    }

    @Test
    void testCreateAesEncryptionCipher_NullKey() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.createAesEncryptionCipher(null));
    }

    @Test
    void testCreateAesEncryptionCipher_EmptyKey() throws Exception {
        String emptyKey = "";
        String data = "sample";
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(emptyKey);
        byte[] encrypted = encryptCipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(emptyKey);
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String roundTrip = new String(decrypted, StandardCharsets.UTF_8);
        assertEquals(data, roundTrip);
    }

    @ParameterizedTest
    @MethodSource("validHexKeyProvider")
    void testCreateAesEncryptionCipher_ValidHexKeys(String hexKey) throws Exception {
        String sample = "Sample payload for encryption";
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(hexKey);
        byte[] encrypted = encryptCipher.doFinal(sample.getBytes(StandardCharsets.UTF_8));
        assertNotNull(encryptCipher);
        assertEquals("AES", encryptCipher.getAlgorithm().split("/")[0]);
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(hexKey);
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String roundTrip = new String(decrypted, StandardCharsets.UTF_8);
        assertEquals(sample, roundTrip);
    }

    @ParameterizedTest
    @MethodSource("invalidKeyProvider")
    void testCreateAesEncryptionCipher_InvalidKeys(String key, Class<? extends Exception> expected) {
        // For the special case where the environment may reject a 256‑bit key,
        // we accept either successful creation or InvalidKeyException.
        if (expected == InvalidKeyException.class) {
            try {
                EncryptionUtilities.createAesEncryptionCipher(key);
                // success is acceptable – nothing to assert
            } catch (InvalidKeyException ignored) {
                // expected on restricted JCE installations
            } catch (Exception e) {
                fail("Unexpected exception type: " + e);
            }
        } else {
            assertThrows(expected, () -> EncryptionUtilities.createAesEncryptionCipher(key));
        }
    }

    @Test
    void testCreateAesEncryptionCipher_256BitKey_JcePolicy() {
        String key256 = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
        try {
            Cipher cipher = EncryptionUtilities.createAesEncryptionCipher(key256);
            assertNotNull(cipher);
            assertEquals("AES", cipher.getAlgorithm().split("/")[0]);
        } catch (InvalidKeyException e) {
            // Expected on JVMs without unlimited‑strength jurisdiction policy – test passes.
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }
}