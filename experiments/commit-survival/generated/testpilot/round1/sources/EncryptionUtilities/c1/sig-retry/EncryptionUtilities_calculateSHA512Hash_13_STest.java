package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateSHA512Hash(byte[])}.
 */
public class EncryptionUtilities_calculateSHA512Hash_13_STest {

    @Test
    public void testCalculateSHA512Hash() throws Exception {
        // Arrange – a known input
        byte[] input = "OpenAI".getBytes(StandardCharsets.UTF_8);

        // Act – compute the hash using the method under test
        String actualHash = EncryptionUtilities.calculateSHA512Hash(input);

        // Assert – compute the expected hash with the JDK MessageDigest and compare
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] expectedBytes = md.digest(input);
        String expectedHash = bytesToHex(expectedBytes).toLowerCase();

        // EncryptionUtilities returns the hash in upper‑case; normalise both strings to lower‑case
        assertEquals("SHA‑512 hash does not match the expected value",
                     expectedHash,
                     actualHash.toLowerCase());
    }

    /**
     * Helper that converts a byte array to a lower‑case hexadecimal string.
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            // mask with 0xff to treat the byte as unsigned
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }
}
