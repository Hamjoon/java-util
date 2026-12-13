package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateMD5Hash(byte[])}.
 */
public class EncryptionUtilities_calculateMD5Hash_6_STest {

    @Test
    public void testCalculateMD5Hash() {
        // Test a known non‑empty input
        byte[] helloBytes = "test".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateMD5Hash(helloBytes);
        // MD5("test") = 098f6bcd4621d373cade4e832627b4f6
        assertEquals("098f6bcd4621d373cade4e832627b4f6", helloHash);

        // Test the empty byte array (MD5 of empty string)
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateMD5Hash(empty);
        // MD5("") = d41d8cd98f00b204e9800998ecf8427e
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", emptyHash);
    }
}
