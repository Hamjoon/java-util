package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EncryptionUtilities_calculateMD5Hash_6_SBDUTest {

    @Test
    public void testCalculateMD5Hash() {
        // 1. Typical non‑empty input
        byte[] abcBytes = "abc".getBytes();
        String abcMd5 = EncryptionUtilities.calculateMD5Hash(abcBytes);
        assertEquals("900150983cd24fb0d6963f7d28e17f72", abcMd5);

        // 2. Empty array should produce the well‑known MD5 for empty input
        byte[] empty = new byte[0];
        String emptyMd5 = EncryptionUtilities.calculateMD5Hash(empty);
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", emptyMd5);

        // 3. Null input should return null (as documented)
        assertNull(EncryptionUtilities.calculateMD5Hash(null));
    }
}
