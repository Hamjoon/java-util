package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Tests for {@link EncryptionUtilities#calculateHash(MessageDigest, byte[])}.
 */
public class EncryptionUtilities_calculateHash_24_SBDTest {

    @Test
    public void testCalculateHash() throws Exception {
        // ----- Test normal hashing -----
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Compute the expected hash using a fresh MessageDigest instance.
        MessageDigest expectedDigest = MessageDigest.getInstance("SHA-256");
        byte[] expectedBytes = expectedDigest.digest(data);
        // EncryptionUtilities.calculateHash returns an upper‑case hex string, so we normalise the expected value.
        String expectedHex = toHex(expectedBytes).toUpperCase();

        // Use the method under test.
        MessageDigest mdForMethod = MessageDigest.getInstance("SHA-256");
        String actualHex = EncryptionUtilities.calculateHash(mdForMethod, data);

        assertEquals("Hash produced by calculateHash should match manual digest", expectedHex, actualHex);

        // ----- Test null input handling -----
        MessageDigest mdForNull = MessageDigest.getInstance("SHA-256");
        assertNull("calculateHash should return null when the byte array is null",
                EncryptionUtilities.calculateHash(mdForNull, null));
    }

    /** Helper to convert a byte array to a lower‑case hex string. */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
