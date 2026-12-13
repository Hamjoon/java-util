package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateMD5Hash_6_SBTest {

    @Test
    public void testCalculateMD5Hash() {
        // Known MD5 hashes for verification
        String text = "The quick brown fox jumps over the lazy dog";
        String expectedHash = "9e107d9d372bb6826bd81d3542a419d6";

        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        String actualHash = EncryptionUtilities.calculateMD5Hash(bytes);
        assertEquals("MD5 hash of typical string should match", expectedHash, actualHash);

        // Empty input should produce the well‑known MD5 of an empty byte array
        byte[] empty = new byte[0];
        String expectedEmptyHash = "d41d8cd98f00b204e9800998ecf8427e";
        assertEquals("MD5 hash of empty array should match", expectedEmptyHash,
                EncryptionUtilities.calculateMD5Hash(empty));

        // Null input should result in a NullPointerException
        try {
            EncryptionUtilities.calculateMD5Hash(null);
            fail("Expected NullPointerException when input byte array is null");
        } catch (NullPointerException e) {
            // Expected exception
        }
    }
}
