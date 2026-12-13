package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateMD5Hash_6_SBTest {

    @Test
    public void testCalculateMD5Hash() {
        // Test a known non‑empty input
        byte[] helloWorld = "hello world".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateMD5Hash(helloWorld);
        assertEquals("5eb63bbbe01eeed093cb22bb8f5acdc3", helloHash);

        // Test the empty byte array (MD5 of zero‑length input)
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateMD5Hash(empty);
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", emptyHash);
    }
}
