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
public class EncryptionUtilities_calculateHash_24_STest {

    @Test
    public void testCalculateHash() throws NoSuchAlgorithmException {
        // Test vector 1 – a regular string
        MessageDigest md1 = MessageDigest.getInstance("SHA-256");
        byte[] data1 = "hello world".getBytes(StandardCharsets.UTF_8);
        String expected1 = toHex(md1.digest(data1));
        // calculateHash creates its own digest, so we need a fresh instance for the call
        MessageDigest md1ForMethod = MessageDigest.getInstance("SHA-256");
        String actual1 = EncryptionUtilities.calculateHash(md1ForMethod, data1);
        assertEquals("SHA‑256 hash of \"hello world\" does not match", expected1, actual1);

        // Test vector 2 – empty input
        MessageDigest md2 = MessageDigest.getInstance("SHA-256");
        byte[] data2 = new byte[0];
        String expected2 = toHex(md2.digest(data2));
        MessageDigest md2ForMethod = MessageDigest.getInstance("SHA-256");
        String actual2 = EncryptionUtilities.calculateHash(md2ForMethod, data2);
        assertEquals("SHA‑256 hash of empty byte array does not match", expected2, actual2);
    }

    /**
     * Helper that converts a byte array to an upper‑case hexadecimal string.
     * The original test expected lower‑case output, but {@link EncryptionUtilities#calculateHash}
     * returns upper‑case hex, causing a case‑sensitivity mismatch. Converting to upper‑case
     * aligns the expected value with the actual implementation.
     */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            // Use %02X to get two‑digit upper‑case hex for each byte
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }
}
