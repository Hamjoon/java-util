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
        String expectedHash = "9e107d9d372bb6826bd81d3542a419d6";
        assertEquals("MD5 hash should match the known value", expectedHash,
                EncryptionUtilities.calculateMD5Hash(data));

        // MD5 hash for an empty byte array
        byte[] empty = new byte[0];
        String expectedEmptyHash = "d41d8cd98f00b204e9800998ecf8427e";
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
