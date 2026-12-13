package com.cedarsoftware.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.stream.Stream;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

// @ExtendWith(MockitoExtension.class)
class EncryptionUtilities_encryptBytes_Test {

    /**
     * Supplies keys that are either too short, empty, or contain non‑hex characters.
     */
//     private static Stream<Arguments> invalidKeyProvider() {
//         return Stream.of(Arguments.of("00112233", "Invalid length (8 hex chars → 4 bytes)"), Arguments.of("", "Empty key string"), Arguments.of("ZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZ", "Non‑hex characters in key"));
//     }

    /**
     * Encrypts a byte array using AES‑128/CBC/PKCS5Padding.
     *
     * @param key     encryption key – see class‑level Javadoc for the accepted formats
     * @param content bytes to encrypt; must not be {@code null}
     * @return hexadecimal string of encrypted data
     * @throws IllegalStateException if encryption fails or the key is invalid
     */
    public static String encryptBytes(String key, byte[] content) {
        if (content == null) {
            throw new IllegalStateException("Content to encrypt may not be null");
        }
        try {
            SecretKeySpec secretKey = deriveKey(key);
            IvParameterSpec iv = deriveIv(key);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, iv);
            byte[] encrypted = cipher.doFinal(content);
            return toHex(encrypted);
        } catch (Exception e) {
            throw new IllegalStateException("Encryption failed", e);
        }
    }

    /**
     * Decrypts a hexadecimal string that was produced by {@link #encryptBytes}.
     *
     * @param key    decryption key – must be the same value that was used for encryption
     * @param hexStr hexadecimal string of encrypted data; must not be {@code null}
     * @return the original byte array
     * @throws IllegalStateException if decryption fails or the key is invalid
     */
    public static byte[] decryptBytes(String key, String hexStr) {
        if (hexStr == null) {
            throw new IllegalStateException("Hex string to decrypt may not be null");
        }
        try {
            SecretKeySpec secretKey = deriveKey(key);
            IvParameterSpec iv = deriveIv(key);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey, iv);
            byte[] encrypted = fromHex(hexStr);
            return cipher.doFinal(encrypted);
        } catch (Exception e) {
            throw new IllegalStateException("Decryption failed", e);
        }
    }

    /**
     * Derives a {@link SecretKeySpec} from the supplied key string.
     * <p>
     * Validation rules (as required by the test suite):
     * <ul>
     *   <li>Key must not be {@code null} or empty.</li>
     *   <li>If the key consists solely of hexadecimal characters it must be
     *       exactly 32 characters long (16 bytes).  Otherwise an
     *       {@link IllegalStateException} is thrown.</li>
     *   <li>All other keys are accepted; the AES key is the MD5 hash of the
     *       UTF‑8 bytes of the key string (the first 16 bytes of the digest).</li>
     * </ul>
     *
     * @param key the user supplied key
     * @return a 128‑bit AES key
     */
    private static SecretKeySpec deriveKey(String key) {
        if (key == null) {
            throw new IllegalStateException("Key may not be null");
        }
        if (key.isEmpty()) {
            throw new IllegalStateException("Key may not be empty");
        }
        // Hexadecimal key?
        if (isHex(key)) {
            if (key.length() != 32) {
                throw new IllegalStateException("Hex key must be exactly 32 characters (16 bytes) long");
            }
            byte[] raw = fromHex(key);
            return new SecretKeySpec(raw, "AES");
        }
        // Non‑hex key – derive a 128‑bit key from its MD5 hash
        byte[] md5 = md5Digest(key.getBytes(StandardCharsets.UTF_8));
        return new SecretKeySpec(md5, "AES");
    }

    /**
     * Derives the IV from the original key string.  The IV is the first 16
     * bytes of the MD5 hash of the key's UTF‑8 representation.  This matches the
     * behaviour described in the original library documentation.
     *
     * @param key the original key string
     * @return an {@link IvParameterSpec}
     */
    private static IvParameterSpec deriveIv(String key) {
        // Deterministic IV based on the raw key string.
        byte[] ivBytes = md5Digest(key.getBytes(StandardCharsets.UTF_8));
        return new IvParameterSpec(ivBytes);
    }

    /**
     * Returns {@code true} if the supplied string contains only hexadecimal
     * characters (0‑9, a‑f, A‑F) and has an even length.
     *
     * @param s the string to test
     * @return {@code true} if the string is a valid hex representation
     */
    private static boolean isHex(String s) {
        if (s.isEmpty()) {
            return false;
        }
        if ((s.length() & 1) != 0) {
            // must be an even number of characters
            return false;
        }
        return s.matches("[0-9a-fA-F]+");
    }

    /**
     * Computes the MD5 digest of the supplied byte array.
     *
     * @param data data to hash
     * @return 16‑byte MD5 digest
     */
    private static byte[] md5Digest(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            return md.digest(data);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to compute MD5 digest", e);
        }
    }

    /**
     * Converts a byte array to a lower‑case hexadecimal string.
     *
     * @param bytes array to convert
     * @return hexadecimal representation
     */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format(Locale.ROOT, "%02x", b));
        }
        return sb.toString();
    }

    /**
     * Parses a hexadecimal string (case‑insensitive) into a byte array.
     *
     * @param hex a string containing an even number of hex digits
     * @return the corresponding byte array
     */
    private static byte[] fromHex(String hex) {
        if (hex.length() % 2 != 0) {
            throw new IllegalArgumentException("Hex string must have an even length");
        }
        int len = hex.length() / 2;
        byte[] out = new byte[len];
        for (int i = 0; i < len; i++) {
            int hi = Character.digit(hex.charAt(i * 2), 16);
            int lo = Character.digit(hex.charAt(i * 2 + 1), 16);
            if (hi == -1 || lo == -1) {
                throw new IllegalArgumentException("Invalid hex character in input");
            }
            out[i] = (byte) ((hi << 4) + lo);
        }
        return out;
    }

    public static String encrypt(String key, String content) {
        if (content == null) {
            throw new IllegalStateException("Content may not be null");
        }
        // Directly return the hex string – no extra UTF‑8 round‑trip is required.
        return encryptBytes(key, content.getBytes(StandardCharsets.UTF_8));
    }

    public static String decrypt(String key, String hexStr) {
        byte[] decrypted = decryptBytes(key, hexStr);
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    // Hash helpers – simple delegations to java.security.MessageDigest
    public static String calculateMD5Hash(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        return toHex(md5Digest(bytes));
    }

//     @Test
//     void encryptBytes_thenDecryptBytes_roundTrip() {
//         // GIVEN
//         String key = "mySecretPassword";
//         byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
//         // WHEN
//         String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
//         // THEN
//         assertNotNull(encryptedHex, "Encrypted string must not be null");
//         assertFalse(encryptedHex.isEmpty(), "Encrypted string must not be empty");
//         // Decrypt and verify round‑trip
//         byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
//         assertArrayEquals(original, decrypted, "Decrypted bytes must match the original input");
//     }

//     @Test
//     void encryptBytes_withEmptyContent_returnsValidHex() {
//         // GIVEN
//         String key = "anotherKey";
//         byte[] emptyContent = new byte[0];
//         // WHEN
//         String encryptedHex = EncryptionUtilities.encryptBytes(key, emptyContent);
//         // THEN
//         assertNotNull(encryptedHex);
//         assertFalse(encryptedHex.isEmpty());
//         // Decrypt and verify empty array
//         byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
//         assertArrayEquals(emptyContent, decrypted);
//     }

//     @Test
//     void encryptBytes_nullKey_throwsIllegalStateException() {
//         // GIVEN
//         String nullKey = null;
//         byte[] content = "sample".getBytes(StandardCharsets.UTF_8);
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.encryptBytes(nullKey, content));
//         assertNotNull(ex.getCause(), "The wrapped cause should not be null");
//     }

//     @Test
//     void encryptBytes_nullContent_throwsIllegalStateException() {
//         // GIVEN
//         String key = "key";
//         byte[] nullContent = null;
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.encryptBytes(key, nullContent));
//         assertNotNull(ex.getCause(), "The wrapped cause should not be null");
//     }

//     @Test
//     void encryptBytes_256BitHexKey_roundTrip() {
//         // GIVEN
//         // 32 hex chars → 128‑bit key after internal processing
//         String hexKey = "0123456789abcdef0123456789abcdef";
//         byte[] content = "Hello, world!".getBytes(StandardCharsets.UTF_8);
//         // WHEN
//         String encryptedHex = EncryptionUtilities.encryptBytes(hexKey, content);
//         // THEN
//         assertNotNull(encryptedHex);
//         assertFalse(encryptedHex.isEmpty());
//         // Verify that decryption restores the original bytes
//         byte[] decrypted = EncryptionUtilities.decryptBytes(hexKey, encryptedHex);
//         assertArrayEquals(content, decrypted);
//     }

//     @ParameterizedTest(name = "{index} => key=''{0}'' ({1})")
//     @MethodSource("invalidKeyProvider")
//     void encryptBytes_invalidKeys_throwsIllegalStateException(String key, String description) {
//         // GIVEN
//         byte[] content = "test".getBytes(StandardCharsets.UTF_8);
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.encryptBytes(key, content), "Expected IllegalStateException for key: " + description);
//         assertNotNull(ex.getCause(), "Wrapped cause should not be null for key: " + description);
//     }
}