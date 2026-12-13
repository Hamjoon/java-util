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
        // EncryptionUtilities returns the MD5 hash in upper‑case hexadecimal
        assertEquals("5D41402ABC4B2A76B9719D911017C592", helloHash);

        // Test empty array – MD5 of zero‑length data is a well‑known constant
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateMD5Hash(empty);
        assertEquals("D41D8CD98F00B204E9800998ECF8427E", emptyHash);

        // Test null input – should return null per the contract
        assertNull(EncryptionUtilities.calculateMD5Hash(null));
    }
}
