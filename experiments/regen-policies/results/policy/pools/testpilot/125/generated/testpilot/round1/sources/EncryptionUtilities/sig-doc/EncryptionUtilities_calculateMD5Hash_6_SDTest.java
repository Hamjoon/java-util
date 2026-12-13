package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateMD5Hash_6_SDTest {

    @Test
    public void testCalculateMD5Hash() {
        // Test a known non‑empty input
        byte[] helloBytes = "hello".getBytes();
        String helloHash = EncryptionUtilities.calculateMD5Hash(helloBytes);
        assertEquals("5d41402abc4b2a76b9719d911017c592", helloHash);

        // Test empty array – MD5 of zero‑length data is a well‑known constant
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateMD5Hash(empty);
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", emptyHash);

        // Test null input – should return null per the contract
        assertNull(EncryptionUtilities.calculateMD5Hash(null));
    }
}
