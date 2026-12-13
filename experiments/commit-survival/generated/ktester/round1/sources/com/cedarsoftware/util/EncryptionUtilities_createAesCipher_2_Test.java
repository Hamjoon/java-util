package com.cedarsoftware.util;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import javax.crypto.NoSuchPaddingException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_createAesCipher_2_Test {

    /**
     * Helper to create a SecretKeySpec of the given length (filled with zeroes).
     */
    private static SecretKeySpec keyOfLength(int bytes) {
        return new SecretKeySpec(new byte[bytes], "AES");
    }

    /**
     * Helper that creates a 128‑bit AES key from the supplied byte array.
     */
    private static Key toAesKey(byte[] keyBytes) {
        // Ensure the key is exactly 16 bytes (128 bits) – the method under test expects a valid AES key.
        if (keyBytes.length != 16) {
            throw new IllegalArgumentException("Key must be 16 bytes for AES‑128");
        }
        return new SecretKeySpec(keyBytes, "AES");
    }

    @Test
    void testEncryptionDecryptionRoundTrip() throws Exception {
        // Given
        // 16‑byte key
        byte[] rawKey = "0123456789abcdef".getBytes();
        Key key = toAesKey(rawKey);
        String plainText = "The quick brown fox jumps over the lazy dog";
        // When – create an encrypting cipher, encrypt the data
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        byte[] encrypted = encryptCipher.doFinal(plainText.getBytes());
        // And – create a decrypting cipher with the same key, decrypt the data
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String roundTrip = new String(decrypted);
        // Then – the decrypted text must match the original plain text
        assertEquals(plainText, roundTrip, "Decrypted text should equal the original plain text");
    }

    @Test
    void testIvIsDerivedFromKeyAndIsConsistent() throws Exception {
        // Given two distinct keys
        // 16‑byte key
        byte[] keyBytes1 = "aaaaaaaaaaaaaaaa".getBytes();
        // 16‑byte key
        byte[] keyBytes2 = "bbbbbbbbbbbbbbbb".getBytes();
        Key key1 = toAesKey(keyBytes1);
        Key key2 = toAesKey(keyBytes2);
        // When – create ciphers for both keys (any mode works, we use ENCRYPT_MODE)
        Cipher cipher1 = EncryptionUtilities.createAesCipher(key1, Cipher.ENCRYPT_MODE);
        Cipher cipher2 = EncryptionUtilities.createAesCipher(key2, Cipher.ENCRYPT_MODE);
        // Then – the IVs must be the MD5 digest of the respective key bytes
        MessageDigest md5 = EncryptionUtilities.getMD5Digest();
        md5.update(keyBytes1);
        byte[] expectedIv1 = md5.digest();
        md5.reset();
        md5.update(keyBytes2);
        byte[] expectedIv2 = md5.digest();
        assertArrayEquals(expectedIv1, cipher1.getIV(), "IV for key1 should be the MD5 digest of key1's bytes");
        assertArrayEquals(expectedIv2, cipher2.getIV(), "IV for key2 should be the MD5 digest of key2's bytes");
        // And the two IVs must be different because the keys differ
        assertFalse(Arrays.equals(cipher1.getIV(), cipher2.getIV()), "IVs derived from different keys must not be equal");
    }

    @Test
    void normalOperationEncryptionMode_128BitKey() throws Exception {
        Key key = keyOfLength(16);
        Cipher cipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertNotNull(cipher, "Cipher should not be null for valid 128‑bit key");
        assertEquals("AES/CBC/PKCS5Padding", cipher.getAlgorithm(), "Cipher algorithm must be AES/CBC/PKCS5Padding");
    }

    @Test
    void normalOperationDecryptionMode_256BitKey() throws Exception {
        Key key = keyOfLength(32);
        Cipher cipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertNotNull(cipher, "Cipher should not be null for valid 256‑bit key");
        assertEquals("AES/CBC/PKCS5Padding", cipher.getAlgorithm(), "Cipher algorithm must be AES/CBC/PKCS5Padding");
    }

    @Test
    void aes192EncryptionMode() throws Exception {
        Key key = keyOfLength(24);
        Cipher cipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertNotNull(cipher);
    }

    @Test
    void aes192DecryptionMode() throws Exception {
        Key key = keyOfLength(24);
        Cipher cipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertNotNull(cipher);
    }

    @Test
    void wrapModeSupported() throws Exception {
        Key key = keyOfLength(16);
        Cipher cipher = EncryptionUtilities.createAesCipher(key, Cipher.WRAP_MODE);
        assertNotNull(cipher);
    }

    @Test
    void unwrapModeSupported() throws Exception {
        Key key = keyOfLength(16);
        Cipher cipher = EncryptionUtilities.createAesCipher(key, Cipher.UNWRAP_MODE);
        assertNotNull(cipher);
    }

    @Test
    void invalidKeyLength_10Bytes() {
        Key key = keyOfLength(10);
        assertThrows(InvalidKeyException.class, () -> EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE), "Invalid key length should cause InvalidKeyException");
    }

    @Test
    void nullKeyParameter() {
        // Cast null to Key to disambiguate the overload.
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.createAesCipher((Key) null, Cipher.ENCRYPT_MODE), "Null key should cause NullPointerException");
    }

    @Test
    void invalidOperationMode_999() {
        Key key = keyOfLength(16);
        assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.createAesCipher(key, 999), "Undefined opmode should cause IllegalArgumentException");
    }

    @Test
    void keyWithNullEncodedBytes() {
        Key nullEncodedKey = new Key() {

            @Override
            public String getAlgorithm() {
                return "AES";
            }

            @Override
            public String getFormat() {
                return null;
            }

            @Override
            public byte[] getEncoded() {
                return null;
            }
        };
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.createAesCipher(nullEncodedKey, Cipher.ENCRYPT_MODE), "Key returning null from getEncoded() should cause NullPointerException");
    }

    @Test
    void zeroLengthKey() {
        Key key = new SecretKeySpec(new byte[0], "AES");
        assertThrows(InvalidKeyException.class, () -> EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE), "Zero‑length key should cause InvalidKeyException");
    }

    @Test
    void invalidKeyAlgorithm_DES() {
        Key key = new SecretKeySpec(new byte[16], "DES");
        assertThrows(InvalidKeyException.class, () -> EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE), "Non‑AES algorithm should cause InvalidKeyException");
    }

    @Test
    void consistentIvGenerationForIdenticalKeys() throws Exception {
        Key key = new SecretKeySpec(new byte[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16 }, "AES");
        Cipher c1 = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        Cipher c2 = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertArrayEquals(c1.getIV(), c2.getIV(), "IVs derived from the same key must be identical");
    }

    @Test
    void differentKeysProduceDifferentIvs() throws Exception {
        Key key1 = new SecretKeySpec(new byte[16], "AES");
        Key key2 = new SecretKeySpec(new byte[] { 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1 }, "AES");
        Cipher c1 = EncryptionUtilities.createAesCipher(key1, Cipher.ENCRYPT_MODE);
        Cipher c2 = EncryptionUtilities.createAesCipher(key2, Cipher.ENCRYPT_MODE);
        assertFalse(Arrays.equals(c1.getIV(), c2.getIV()), "IVs for different keys must differ");
    }

    @Test
    void unsupportedAlgorithm_simulatedByMockingGetMD5Digest() {
        // Mock EncryptionUtilities.getMD5Digest() to throw NoSuchAlgorithmException
        try (MockedStatic<EncryptionUtilities> mocked = Mockito.mockStatic(EncryptionUtilities.class)) {
            mocked.when(EncryptionUtilities::getMD5Digest).thenThrow(new NoSuchAlgorithmException("MD5 not available"));
            Key key = keyOfLength(16);
            assertThrows(NoSuchAlgorithmException.class, () -> EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE), "Propagation of NoSuchAlgorithmException from getMD5Digest()");
        }
    }

    @Test
    void cipherGetInstanceThrowsNoSuchAlgorithmException() {
        // Mock Cipher.getInstance to throw NoSuchAlgorithmException
        try (MockedStatic<Cipher> mockedCipher = Mockito.mockStatic(Cipher.class)) {
            mockedCipher.when(() -> Cipher.getInstance(anyString())).thenThrow(new NoSuchAlgorithmException("Algorithm not found"));
            Key key = keyOfLength(16);
            assertThrows(NoSuchAlgorithmException.class, () -> EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE), "Propagation of NoSuchAlgorithmException from Cipher.getInstance()");
        }
    }

    @Test
    void cipherGetInstanceThrowsNoSuchPaddingException() {
        // Mock Cipher.getInstance to throw NoSuchPaddingException
        try (MockedStatic<Cipher> mockedCipher = Mockito.mockStatic(Cipher.class)) {
            mockedCipher.when(() -> Cipher.getInstance(anyString())).thenThrow(new NoSuchPaddingException("Padding not supported"));
            Key key = keyOfLength(16);
            assertThrows(NoSuchPaddingException.class, () -> EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE), "Propagation of NoSuchPaddingException from Cipher.getInstance()");
        }
    }
}
