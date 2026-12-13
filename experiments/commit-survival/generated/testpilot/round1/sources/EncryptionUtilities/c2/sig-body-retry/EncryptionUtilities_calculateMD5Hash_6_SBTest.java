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
        // EncryptionUtilities returns the hash in upper‑case hexadecimal
        assertEquals("5EB63BBBE01EEED093CB22BB8F5ACDC3", helloHash);

        // Test the empty byte array (MD5 of zero‑length input)
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateMD5Hash(empty);
        assertEquals("D41D8CD98F00B204E9800998ECF8427E", emptyHash);
    }
}
