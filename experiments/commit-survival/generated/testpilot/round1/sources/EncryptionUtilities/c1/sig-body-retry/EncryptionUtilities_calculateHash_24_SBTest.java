package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateHash(MessageDigest, byte[])}.
 */
public class EncryptionUtilities_calculateHash_24_SBTest {

    @Test
    public void testCalculateHash() throws NoSuchAlgorithmException {
        // Prepare a MessageDigest instance (SHA‑256 is widely available)
        MessageDigest md = MessageDigest.getInstance("SHA-256");

        // 1️⃣ Null input should yield null
        assertNull("Hash of null byte array must be null",
                EncryptionUtilities.calculateHash(md, null));

        // 2️⃣ Non‑null input – verify the returned string matches a manually computed hash
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Compute the expected hash using the same algorithm and a simple hex encoder
        MessageDigest mdForExpected = MessageDigest.getInstance("SHA-256");
        byte[] expectedDigest = mdForExpected.digest(data);
        String expectedHex = toHex(expectedDigest);

        // Call the method under test
        String actualHex = EncryptionUtilities.calculateHash(md, data);

        // Assert that the calculated hash matches the expected hex string (case‑insensitive)
        assertTrue("Calculated hash does not match expected value (case‑insensitive)",
                expectedHex.equalsIgnoreCase(actualHex));
    }

    /**
     * Simple utility to convert a byte array to a lower‑case hexadecimal string.
     */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            // mask with 0xFF to treat the byte as unsigned, then format as two hex digits
            sb.append(String.format("%02x", b & 0xFF));
        }
        return sb.toString();
    }
}
