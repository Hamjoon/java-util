package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateMD5Hash_6_SBDTest {

    @Test
    public void testCalculateMD5Hash() {
        // Test known string "The quick brown fox jumps over the lazy dog"
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes();
        // EncryptionUtilities returns the hash in upper‑case, so the expected value must match that format
        String expected = "9E107D9D372BB6826BD81D3542A419D6";
        String actual = EncryptionUtilities.calculateMD5Hash(data);
        assertEquals("MD5 hash of the classic pangram should match", expected, actual);

        // Test empty byte array (MD5 of empty string)
        byte[] empty = new byte[0];
        String expectedEmpty = "D41D8CD98F00B204E9800998ECF8427E";
        String actualEmpty = EncryptionUtilities.calculateMD5Hash(empty);
        assertEquals("MD5 hash of an empty byte array should match", expectedEmpty, actualEmpty);
    }
}
