package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#getSHA1Digest()}.
 */
public class EncryptionUtilities_getSHA1Digest_10_STest {

    @Test
    public void testGetSHA1Digest() throws Exception {
        // First call – verify non‑null, correct algorithm and correct digest output
        MessageDigest md1 = EncryptionUtilities.getSHA1Digest();
        assertNotNull("Digest instance should not be null", md1);
        assertEquals("Algorithm name should be SHA-1", "SHA-1", md1.getAlgorithm());

        String input = "The quick brown fox jumps over the lazy dog";
        byte[] result = md1.digest(input.getBytes(StandardCharsets.UTF_8));
        String hexResult = toHex(result);
        assertEquals("SHA‑1 of known string should match expected value",
                "2fd4e1c67a2d28fced849ee1bb76e7391b93eb12", hexResult);

        // Second call – ensure a new instance is returned but with the same algorithm
        MessageDigest md2 = EncryptionUtilities.getSHA1Digest();
        assertNotNull("Second digest instance should not be null", md2);
        assertNotSame("Each call should return a distinct MessageDigest instance", md1, md2);
        assertEquals("Algorithm of second instance should also be SHA-1", "SHA-1", md2.getAlgorithm());

        // Verify the second instance also produces the correct digest
        byte[] result2 = md2.digest(input.getBytes(StandardCharsets.UTF_8));
        assertEquals("Second instance must produce identical SHA‑1 digest",
                hexResult, toHex(result2));
    }

    /**
     * Helper that converts a byte array to a lower‑case hex string.
     */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
