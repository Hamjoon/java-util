package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#createCipherBytes(String, int)}.
 */
public class EncryptionUtilities_createCipherBytes_15_SBTest {

    @Test
    public void testCreateCipherBytes() throws Exception {
        // Arrange – a deterministic key and two different bit‑length requests
        String key = "mySecretKey";

        // First request: 64 bits (8 characters of the hex MD5 string)
        int bits64 = 64;
        byte[] result64 = EncryptionUtilities.createCipherBytes(key, bits64);

        // Second request: 128 bits (16 characters of the hex MD5 string)
        int bits128 = 128;
        byte[] result128 = EncryptionUtilities.createCipherBytes(key, bits128);

        // Compute the expected MD5 hash in **uppercase** hex form (matches the implementation)
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(key.getBytes(StandardCharsets.UTF_8));

        StringBuilder hexBuilder = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            // Use uppercase hex to be consistent with EncryptionUtilities implementation
            hexBuilder.append(String.format("%02X", b));
        }
        String hex = hexBuilder.toString(); // 32‑character uppercase hex string

        // Expected byte arrays derived from the same logic used in the implementation
        String expected64Str = hex.substring(0, bits64 / 8);
        byte[] expected64 = expected64Str.getBytes(StandardCharsets.UTF_8);

        String expected128Str = hex.substring(0, bits128 / 8);
        byte[] expected128 = expected128Str.getBytes(StandardCharsets.UTF_8);

        // Assert – the method returns exactly the same bytes as the manual calculation
        assertArrayEquals("Cipher bytes for 64 bits are incorrect", expected64, result64);
        assertArrayEquals("Cipher bytes for 128 bits are incorrect", expected128, result128);
    }
}
