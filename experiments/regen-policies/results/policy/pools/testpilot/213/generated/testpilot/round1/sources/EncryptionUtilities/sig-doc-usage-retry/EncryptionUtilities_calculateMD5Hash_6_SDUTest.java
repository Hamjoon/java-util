package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Unit tests for {@link EncryptionUtilities#calculateMD5Hash(byte[])}.
 */
public class EncryptionUtilities_calculateMD5Hash_6_SDUTest {

    @Test
    public void testCalculateMD5Hash() {
        // Test a known input string and its MD5 hash.
        String input = "The quick brown fox jumps over the lazy dog";
        byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
        // The MD5 implementation returns the hash in upper‑case hexadecimal.
        String expectedMd5 = "9E107D9D372BB6826BD81D3542A419D6";

        String actualMd5 = EncryptionUtilities.calculateMD5Hash(bytes);
        assertEquals("MD5 hash should match the known value", expectedMd5, actualMd5);

        // Test that a null input returns null.
        assertNull("MD5 hash of null should be null", EncryptionUtilities.calculateMD5Hash(null));
    }
}
