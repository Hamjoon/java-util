package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateMD5Hash_6_SDTest {

    @Test
    public void testCalculateMD5Hash() {
        // Known MD5 hash for "hello world" (uppercase, as returned by EncryptionUtilities)
        byte[] helloWorld = "hello world".getBytes(StandardCharsets.UTF_8);
        String helloWorldHash = EncryptionUtilities.calculateMD5Hash(helloWorld);
        assertEquals("5EB63BBBE01EEED093CB22BB8F5ACDC3", helloWorldHash);

        // Known MD5 hash for an empty byte array (uppercase)
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateMD5Hash(empty);
        assertEquals("D41D8CD98F00B204E9800998ECF8427E", emptyHash);
    }
}
