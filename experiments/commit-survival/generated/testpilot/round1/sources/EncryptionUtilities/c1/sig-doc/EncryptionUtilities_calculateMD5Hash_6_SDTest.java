package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateMD5Hash_6_SDTest {

    @Test
    public void testCalculateMD5Hash() {
        // Known MD5 hash for "hello world"
        byte[] helloWorld = "hello world".getBytes(StandardCharsets.UTF_8);
        String helloWorldHash = EncryptionUtilities.calculateMD5Hash(helloWorld);
        assertEquals("5eb63bbbe01eeed093cb22bb8f5acdc3", helloWorldHash);

        // Known MD5 hash for an empty byte array
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateMD5Hash(empty);
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", emptyHash);
    }
}
