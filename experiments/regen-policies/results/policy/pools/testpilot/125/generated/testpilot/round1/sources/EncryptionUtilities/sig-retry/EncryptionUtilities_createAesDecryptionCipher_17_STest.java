package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#createAesDecryptionCipher(String)}.
 */
public class EncryptionUtilities_createAesDecryptionCipher_17_STest {

    /**
     * Helper that converts a hex‑encoded string (e.g. "0A1B") into the corresponding byte array.
     */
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
        // Arrange – a 16‑byte AES key expressed as a hex string (128‑bit).
        // EncryptionUtilities expects the key string to be hex‑encoded, so we use that format.
        String keyHex = "00112233445566778899AABBCCDDEEFF"; // 32 hex chars = 16 bytes
        byte[] keyBytes = hexStringToByteArray(keyHex);
        SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");

        // Create a standard encryption cipher that we know works.
        Cipher encryptCipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        encryptCipher.init(Cipher.ENCRYPT_MODE, keySpec);

        // Sample plaintext.
        String plainText = "The quick brown fox jumps over the lazy dog";
        byte[] plainBytes = plainText.getBytes(StandardCharsets.UTF_8);

        // Act – encrypt the plaintext.
        byte[] encrypted = encryptCipher.doFinal(plainBytes);

        // Use the method under test to obtain a decryption cipher.
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(keyHex);

        // Assert – the returned cipher must be non‑null and configured for AES.
        assertNotNull("Decryption cipher should not be null", decryptCipher);
        assertTrue("Cipher algorithm should start with AES", decryptCipher.getAlgorithm().startsWith("AES"));

        // Decrypt the data and verify we get the original plaintext back.
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String recovered = new String(decrypted, StandardCharsets.UTF_8);
        assertEquals("Decrypted text must match original plaintext", plainText, recovered);
    }
}
