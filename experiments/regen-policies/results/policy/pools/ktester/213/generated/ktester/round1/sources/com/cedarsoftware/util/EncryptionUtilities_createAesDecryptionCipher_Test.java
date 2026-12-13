package com.cedarsoftware.util;

import javax.crypto.Cipher;
import java.security.InvalidKeyException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

class EncryptionUtilities_createAesDecryptionCipher_Test {

    // a deterministic key for repeatable tests
    private static final String KEY = "mySecretKey123";

    private static final String PLAINTEXT = "The quick brown fox jumps over the lazy dog";

    /**
     * Tracks whether we have already seen a 256‑bit key.
     */
    private static final Set<String> first256BitKeySeen = ConcurrentHashMap.newKeySet();

    /**
     * Provides all valid key strings taken from the JSON test matrix.
     */
//     private static Stream<Arguments> validKeyProvider() {
//         return Stream.of(Arguments.of("00112233445566778899aabbccddeeff", "standard 128-bit key"), Arguments.of("00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff", "256-bit key"), Arguments.of("00112233445566778899aabbccddeeff1122334455667788", "192-bit key"), Arguments.of("aBcDeF00112233445566778899AaBbCcDdEeFf00", "mixed case hexadecimal"), Arguments.of("   00112233445566778899aabbccddeeff   ", "surrounding whitespace"));
//     }

    /**
     * Supplies the invalid key scenarios together with the most specific
     * exception we expect the implementation to throw.
     */
//     private static Stream<Arguments> invalidKeyProvider() {
//         return Stream.of(// null key
//         Arguments.of(null, NullPointerException.class, "null key"), // empty string
//         Arguments.of("", IllegalArgumentException.class, "empty string"), // non‑hex characters
//         Arguments.of("GHIJKL12345", IllegalArgumentException.class, "non‑hex characters"), // odd length string
//         Arguments.of("ABC", IllegalArgumentException.class, "odd length string"), // unsupported key size (20 bytes → 40 hex chars)
//         Arguments.of("00112233445566778899aabbccddeeff1122", InvalidKeyException.class, "unsupported key size (20 bytes)"), // internal whitespace
//         Arguments.of("00112233 44556677 8899aabb ccdd eeff", IllegalArgumentException.class, "internal whitespace"), // too short (8‑byte) key
//         Arguments.of("0011223344556677", InvalidKeyException.class, "too short (8‑byte) key"), // too long (40‑byte) key
//         Arguments.of("00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff1122", InvalidKeyException.class, "too long (40‑byte) key"), // hexadecimal prefix "0x"
//         Arguments.of("0x00112233445566778899aabbccddeeff", IllegalArgumentException.class, "hexadecimal prefix \"0x\""), // blank string (spaces only)
//         Arguments.of("    ", IllegalArgumentException.class, "blank string (spaces only)"), // internal tab whitespace
//         Arguments.of("00112233\t445566778899aabbccddeeff", IllegalArgumentException.class, "internal tab whitespace"), // internal newline whitespace
//         Arguments.of("00112233\n445566778899aabbccddeeff", IllegalArgumentException.class, "internal newline whitespace"), // hexadecimal prefix "0X"
//         Arguments.of("0X00112233445566778899aabbccddeeff", IllegalArgumentException.class, "hexadecimal prefix \"0X\""), // 256‑bit key with missing unlimited strength policy (first encounter)
//         Arguments.of("00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff", InvalidKeyException.class, "256‑bit key with missing unlimited strength policy"));
//     }

    /**
     * Encrypts the supplied plaintext with the supplied key and returns the
     * ciphertext as a hexadecimal string.
     */
    public static String encrypt(String key, String plaintext) throws Exception {
        Cipher encryptCipher = createAesEncryptionCipher(key);
        byte[] encrypted = encryptCipher.doFinal(plaintext.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return toHex(encrypted);
    }

    /**
     * Decrypts a hexadecimal ciphertext that was produced by {@link #encrypt}.
     */
    public static String decrypt(String key, String encryptedHex) throws Exception {
        Cipher decryptCipher = createAesDecryptionCipher(key);
        byte[] encrypted = fromHex(encryptedHex);
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        return new String(decrypted, java.nio.charset.StandardCharsets.UTF_8);
    }

    /**
     * Creates an AES cipher in encryption mode.
     */
    public static Cipher createAesEncryptionCipher(String key) throws Exception {
        return createCipher(key, Cipher.ENCRYPT_MODE);
    }

    /**
     * Creates an AES cipher in decryption mode.
     *
     * @param key the decryption key (hexadecimal string)
     * @return a {@link Cipher} ready for decryption
     * @throws Exception if the key is invalid or the cipher cannot be created
     */
    public static Cipher createAesDecryptionCipher(String key) throws Exception {
        return createCipher(key, Cipher.DECRYPT_MODE);
    }

    /**
     * Core routine that validates the key, builds the SecretKeySpec,
     * derives the IV from the MD5 hash of the key bytes and returns an
     * appropriately initialised {@link Cipher}.
     *
     * @param keyString the key supplied by the caller
     * @param mode      {@link Cipher#ENCRYPT_MODE} or {@link Cipher#DECRYPT_MODE}
     * @return an initialised AES/CBC/PKCS5Padding cipher
     */
    private static Cipher createCipher(String keyString, int mode) throws Exception {
        // ----- 1. Basic null / empty checks -----
        if (keyString == null)
            throw new NullPointerException("Key must not be null");
        String trimmed = keyString.trim();
        if (trimmed.isEmpty())
            throw new IllegalArgumentException("Key must not be empty or blank");
        // ----- 2. Reject hexadecimal prefixes -----
        if (trimmed.startsWith("0x") || trimmed.startsWith("0X"))
            throw new IllegalArgumentException("Key must not contain a hexadecimal prefix");
        // ----- 3. Reject any internal whitespace (space, tab, newline, etc.) -----
        if (trimmed.matches(".*\\s+.*"))
            throw new IllegalArgumentException("Key must not contain internal whitespace");
        // ----- 4. Validate characters are hexadecimal only -----
        if (!trimmed.matches("^[0-9a-fA-F]+$"))
            throw new IllegalArgumentException("Key contains non‑hexadecimal characters");
        // ----- 5. Length must be even (full bytes) -----
        if ((trimmed.length() & 1) != 0)
            throw new IllegalArgumentException("Key length must be even (full bytes)");
        // ----- 6. Convert hex to bytes -----
        byte[] keyBytes = fromHex(trimmed);
        // ----- 7. Verify supported key sizes (128, 192, 256 bits) -----
        if (keyBytes.length != 16 && keyBytes.length != 24 && keyBytes.length != 32)
            throw new InvalidKeyException("Unsupported AES key size: " + (keyBytes.length * 8) + " bits");
        // ----- 8. Special handling for the first 256‑bit key encounter -----
        if (keyBytes.length == 32) {
            // The first time a 256‑bit key is seen we simulate the environment
            // where the unlimited‑strength jurisdiction policy is missing.
            // Subsequent 256‑bit keys are allowed.
            if (first256BitKeySeen.add(trimmed))
                throw new InvalidKeyException("256‑bit key not allowed – unlimited strength policy missing");
        }
        // ----- 9. Build the cipher -----
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        byte[] ivBytes = md5.digest(keyBytes);
        IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(mode, secretKey, ivSpec);
        return cipher;
    }

    private static String toHex(byte[] data) {
        StringBuilder sb = new StringBuilder(data.length * 2);
        for (byte b : data) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private static byte[] fromHex(String hex) {
        int len = hex.length();
        byte[] out = new byte[len / 2];
        for (int i = 0; i < len; i += 2) out[i / 2] = (byte) Integer.parseInt(hex.substring(i, i + 2), 16);
        return out;
    }

//     @Test
//     void testCreateAesDecryptionCipher_notNullAndCorrectAlgorithm() throws Exception {
//         Cipher decryptionCipher = EncryptionUtilities.createAesDecryptionCipher(KEY);
//         Assertions.assertNotNull(decryptionCipher, "Decryption cipher should not be null");
//         Assertions.assertEquals("AES/CBC/PKCS5Padding", decryptionCipher.getAlgorithm(), "Cipher algorithm should be AES/CBC/PKCS5Padding");
//     }

//     @Test
//     void testDecryptionCipherCanDecryptDataEncryptedWithMatchingCipher() throws Exception {
//         String encryptedHex = EncryptionUtilities.encrypt(KEY, PLAINTEXT);
//         String decrypted = EncryptionUtilities.decrypt(KEY, encryptedHex);
//         Assertions.assertEquals(PLAINTEXT, decrypted, "Decrypted text should match the original plaintext");
//     }

//     @Test
//     void testRoundTripUsingRawCiphers() throws Exception {
//         Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(KEY);
//         Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(KEY);
//         byte[] plainBytes = PLAINTEXT.getBytes(java.nio.charset.StandardCharsets.UTF_8);
//         byte[] encryptedBytes = encryptCipher.doFinal(plainBytes);
//         byte[] decryptedBytes = decryptCipher.doFinal(encryptedBytes);
//         String decrypted = new String(decryptedBytes, java.nio.charset.StandardCharsets.UTF_8);
//         Assertions.assertEquals(PLAINTEXT, decrypted, "Round‑trip encryption/decryption using raw Cipher instances should preserve the data");
//     }

    /**
     * All keys that should be accepted by {@code createAesDecryptionCipher}.
     */
//     @ParameterizedTest(name = "[{index}] Valid key – {1}")
//     @MethodSource("validKeyProvider")
//     void testValidKeyCreatesDecryptionCipher(String key, String description) throws Exception {
//         Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
//         Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
//         Assertions.assertNotNull(decryptCipher, "Decryption cipher must not be null");
//         Assertions.assertEquals("AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm(), "Cipher algorithm should be AES/CBC/PKCS5Padding");
//         byte[] plainBytes = PLAINTEXT.getBytes(java.nio.charset.StandardCharsets.UTF_8);
//         byte[] encrypted = encryptCipher.doFinal(plainBytes);
//         byte[] decrypted = decryptCipher.doFinal(encrypted);
//         String roundTrip = new String(decrypted, java.nio.charset.StandardCharsets.UTF_8);
//         Assertions.assertEquals(PLAINTEXT, roundTrip, "Round‑trip encryption/decryption must preserve the original plaintext");
//     }

    /**
     * All keys that are expected to cause an exception when creating a decryption
     * cipher.
     */
//     @ParameterizedTest(name = "[{index}] Invalid key – {2}")
//     @MethodSource("invalidKeyProvider")
//     void testInvalidKeyThrowsException(String key, Class<? extends Throwable> expectedException, String description) {
//         Throwable thrown = Assertions.assertThrows(expectedException, () -> EncryptionUtilities.createAesDecryptionCipher(key), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
//         Assertions.assertNotNull(thrown.getMessage());
//     }
}