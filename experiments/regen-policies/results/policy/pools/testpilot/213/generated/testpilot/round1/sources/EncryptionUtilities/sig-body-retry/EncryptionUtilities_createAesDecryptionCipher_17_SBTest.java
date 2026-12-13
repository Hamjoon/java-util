package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertArrayEquals;

/**
 * Fixed test – the {@link EncryptionUtilities#createAesDecryptionCipher(String)} method expects the
 * key to be supplied as a hexadecimal string (each two characters represent one byte). The original
 * test passed a plain‑text string, which resulted in a key of the wrong length and caused a
 * {@code BadPaddingException}. This version supplies a proper 32‑character hex string (16 bytes)
 * and decodes it before using it for encryption, ensuring that the same key is used for both
 * encryption and decryption.
 */
public class EncryptionUtilities_createAesDecryptionCipher_17_SBTest {

    /** Helper that converts a hex string (e.g. "0A1B") into the corresponding byte array. */
    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        if (len % 2 != 0) {
            throw new IllegalArgumentException("Hex string must have an even length");
        }
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            int hi = Character.digit(s.charAt(i), 16);
            int lo = Character.digit(s.charAt(i + 1), 16);
            if (hi == -1 || lo == -1) {
                throw new IllegalArgumentException("Invalid hex character in: " + s);
            }
            data[i / 2] = (byte) ((hi << 4) + lo);
        }
        return data;
    }

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange – a 16‑byte key expressed as a 32‑character hex string (AES‑128)
        String hexKey = "00112233445566778899AABBCCDDEEFF"; // 16 bytes when decoded
        byte[] keyBytes = hexStringToByteArray(hexKey);

        // Plaintext to encrypt/decrypt
        byte[] plainBytes = "HelloWorld".getBytes(StandardCharsets.UTF_8);

        // Build an encryption cipher using the same key and the standard AES/ECB/PKCS5Padding transformation
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
        Cipher encryptCipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        encryptCipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] cipherBytes = encryptCipher.doFinal(plainBytes);

        // Act – obtain the decryption cipher from the method under test (expects a hex string)
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(hexKey);
        byte[] recoveredBytes = decryptCipher.doFinal(cipherBytes);

        // Assert – the recovered plaintext must match the original
        assertArrayEquals("Decrypted bytes should equal the original plaintext", plainBytes, recoveredBytes);
    }
}
