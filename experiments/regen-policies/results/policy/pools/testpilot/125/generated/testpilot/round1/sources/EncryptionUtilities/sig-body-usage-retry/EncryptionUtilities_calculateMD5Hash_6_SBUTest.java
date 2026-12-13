package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateMD5Hash_6_SBUTest {

    @Test
    public void testCalculateMD5Hash() {
        // Known MD5 hash for "The quick brown fox jumps over the lazy dog"
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        String expectedHash = "9E107D9D372BB6826BD81D3542A419D6";
        assertEquals("MD5 hash should match the known value", expectedHash,
                EncryptionUtilities.calculateMD5Hash(data));

        // MD5 hash for an empty byte array
        byte[] empty = new byte[0];
        String expectedEmptyHash = "D41D8CD98F00B204E9800998ECF8427E";
        assertEquals("MD5 hash of empty array should match the known value", expectedEmptyHash,
                EncryptionUtilities.calculateMD5Hash(empty));

        // Verify that a null argument results in a NullPointerException
        try {
            EncryptionUtilities.calculateMD5Hash(null);
            fail("Expected NullPointerException when input byte array is null");
        } catch (NullPointerException ignored) {
            // Expected exception
        }
    }
}
