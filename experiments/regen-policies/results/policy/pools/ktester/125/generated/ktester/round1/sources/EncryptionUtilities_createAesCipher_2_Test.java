package com.cedarsoftware.util;

import javax.crypto.Cipher;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_createAesCipher_2_Test {

    // 16‑byte key for AES‑128
    private static final String KEY_STRING = "testkey12345678";

    private static final byte[] KEY_BYTES = KEY_STRING.getBytes();

    private static final int ENCRYPT_MODE = Cipher.ENCRYPT_MODE;

    private static final int DECRYPT_MODE = Cipher.DECRYPT_MODE;

    private static Key secretKey;

    //     @BeforeAll
    static void setupBeforeAll() {
        // reuse the same key for the simple tests
        secretKey = new SecretKeySpec(KEY_BYTES, "AES");
    }

    /**
     * Helper that converts a hex string (e.g. "00112233") to a byte array.
     */
    private static byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] out = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            out[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4) + Character.digit(hex.charAt(i + 1), 16));
        }
        return out;
    }

    private static String toHex(byte[] data) {
        StringBuilder sb = new StringBuilder(data.length * 2);
        for (byte b : data) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    /**
     * Provide a few valid AES keys (16, 24 and 32 bytes) together with both cipher modes.
     */
    private static Stream<Arguments> validKeyProvider() {
        return Stream.of(// 16‑byte key (AES‑128)
        Arguments.of("00112233445566778899aabbccddeeff", Cipher.ENCRYPT_MODE, "ENCRYPT_MODE"), Arguments.of("00112233445566778899aabbccddeeff", Cipher.DECRYPT_MODE, "DECRYPT_MODE"), // 24‑byte key (AES‑192)
        Arguments.of("00112233445566778899aabbccddeeff1122334455667788", Cipher.ENCRYPT_MODE, "ENCRYPT_MODE"), Arguments.of("00112233445566778899aabbccddeeff1122334455667788", Cipher.DECRYPT_MODE, "DECRYPT_MODE"), // 32‑byte key (AES‑256)
        Arguments.of("00112233445566778899aabbccddeeff112233445566778899aabbccddeeff00", Cipher.ENCRYPT_MODE, "ENCRYPT_MODE"), Arguments.of("00112233445566778899aabbccddeeff112233445566778899aabbccddeeff00", Cipher.DECRYPT_MODE, "DECRYPT_MODE"));
    }

    @Test
    void testCreateAesCipher_InitializesCipherCorrectly() throws Exception {
        Cipher cipher = EncryptionUtilities.createAesCipher(secretKey, Cipher.ENCRYPT_MODE);
        assertEquals("AES/CBC/PKCS5Padding", cipher.getAlgorithm(), "Cipher algorithm should be AES/CBC/PKCS5Padding");
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(KEY_BYTES);
        byte[] expectedIv = md.digest();
        assertArrayEquals(expectedIv, cipher.getIV(), "IV should be the MD5 digest of the key bytes");
    }

    @Test
    void testCreateAesCipher_EncryptDecryptRoundTrip() throws Exception {
        String plainText = "The quick brown fox jumps over the lazy dog";
        byte[] plainBytes = plainText.getBytes();
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(secretKey, Cipher.ENCRYPT_MODE);
        byte[] encrypted = encryptCipher.doFinal(plainBytes);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(secretKey, Cipher.DECRYPT_MODE);
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertEquals(plainText, new String(decrypted), "Decrypted text should match the original plaintext");
    }

    @ParameterizedTest(name = "[{index}] {2} with key length {0}")
    @MethodSource("validKeyProvider")
    void testCreateAesCipher_ValidKey_InitializesCorrectly(String hexKey, int mode, String modeName) throws Exception {
        byte[] keyBytes = hexToBytes(hexKey);
        Key key = new SecretKeySpec(keyBytes, "AES");
        Cipher cipher = EncryptionUtilities.createAesCipher(key, mode);
        assertEquals("AES/CBC/PKCS5Padding", cipher.getAlgorithm(), "Algorithm must be AES/CBC/PKCS5Padding");
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(keyBytes);
        byte[] expectedIv = md.digest();
        assertArrayEquals(expectedIv, cipher.getIV(), "IV must be MD5 digest of the key bytes");
        // For encryption mode also verify a round‑trip
        if (mode == Cipher.ENCRYPT_MODE) {
            String payload = "payload-" + modeName;
            byte[] encrypted = cipher.doFinal(payload.getBytes());
            Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
            byte[] decrypted = decryptCipher.doFinal(encrypted);
            assertEquals(payload, new String(decrypted), "Round‑trip with same key must recover original payload");
        }
    }

    @Test
    void testCreateAesCipher_NullKey_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.createAesCipher((Key) null, Cipher.ENCRYPT_MODE), "Passing a null key should throw NullPointerException");
    }

    @Test
    void testCreateAesCipher_InvalidKeyLength_ThrowsInvalidKeyException() {
        // 4‑byte key – invalid for AES
        byte[] shortKey = new byte[] { 0x00, 0x11, 0x22, 0x33 };
        Key key = new SecretKeySpec(shortKey, "AES");
        assertThrows(InvalidKeyException.class, () -> EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE), "Invalid key length should result in InvalidKeyException");
    }

    @Test
    void testCreateAesCipher_InvalidMode_ThrowsIllegalArgumentException() {
        byte[] keyBytes = hexToBytes("00112233445566778899aabbccddeeff");
        Key key = new SecretKeySpec(keyBytes, "AES");
        // not ENCRYPT_MODE nor DECRYPT_MODE
        int invalidMode = 999;
        assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.createAesCipher(key, invalidMode), "Unsupported mode should cause IllegalArgumentException");
    }

    @Test
    void testCreateAesCipher_MD5AlgorithmUnavailable_ThrowsNoSuchAlgorithmException() throws Exception {
        byte[] keyBytes = hexToBytes("00112233445566778899aabbccddeeff");
        Key key = new SecretKeySpec(keyBytes, "AES");
        try (MockedStatic<EncryptionUtilities> mocked = mockStatic(EncryptionUtilities.class, CALLS_REAL_METHODS)) {
            mocked.when(EncryptionUtilities::getMD5Digest).thenThrow(new NoSuchAlgorithmException("MD5 not available"));
            assertThrows(NoSuchAlgorithmException.class, () -> EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE), "When MD5 is unavailable, createAesCipher must throw NoSuchAlgorithmException");
        }
    }
}
