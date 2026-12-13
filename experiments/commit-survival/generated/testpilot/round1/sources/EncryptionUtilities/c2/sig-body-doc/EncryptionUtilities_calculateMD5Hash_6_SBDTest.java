package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateMD5Hash_6_SBDTest {

    @Test
    public void testCalculateMD5Hash() {
        // Test known string "The quick brown fox jumps over the lazy dog"
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes();
        String expected = "9e107d9d372bb6826bd81d3542a419d6";
        String actual = EncryptionUtilities.calculateMD5Hash(data);
        assertEquals("MD5 hash of the classic pangram should match", expected, actual);

        // Test empty byte array (MD5 of empty string)
        byte[] empty = new byte[0];
        String expectedEmpty = "d41d8cd98f00b204e9800998ecf8427e";
        String actualEmpty = EncryptionUtilities.calculateMD5Hash(empty);
        assertEquals("MD5 hash of an empty byte array should match", expectedEmpty, actualEmpty);
    }
}
