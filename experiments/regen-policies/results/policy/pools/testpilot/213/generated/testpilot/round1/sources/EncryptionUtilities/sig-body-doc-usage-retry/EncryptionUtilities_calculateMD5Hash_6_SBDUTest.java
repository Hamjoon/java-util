package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateMD5Hash_6_SBDUTest {

    @Test
    public void testCalculateMD5Hash() {
        // 1. Typical non‑empty input
        byte[] abcBytes = "abc".getBytes();
        String abcMd5 = EncryptionUtilities.calculateMD5Hash(abcBytes);
        // EncryptionUtilities returns the hash in upper‑case hexadecimal
        assertEquals("900150983CD24FB0D6963F7D28E17F72", abcMd5);

        // 2. Empty array should produce the well‑known MD5 for empty input
        byte[] empty = new byte[0];
        String emptyMd5 = EncryptionUtilities.calculateMD5Hash(empty);
        assertEquals("D41D8CD98F00B204E9800998ECF8427E", emptyMd5);

        // 3. Null input should return null (as documented)
        assertNull(EncryptionUtilities.calculateMD5Hash(null));
    }
}
