package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateMD5Hash_6_SDTest {

    @Test
    public void testCalculateMD5Hash() {
        // Verify MD5 hash for a known non‑empty input
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateMD5Hash(helloBytes);
        assertEquals("5d41402abc4b2a76b9719d911017c592", helloHash);

        // Verify MD5 hash for an empty byte array
        String emptyHash = EncryptionUtilities.calculateMD5Hash(new byte[0]);
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", emptyHash);

        // Verify that a null input yields null
        assertNull(EncryptionUtilities.calculateMD5Hash(null));
    }
}
