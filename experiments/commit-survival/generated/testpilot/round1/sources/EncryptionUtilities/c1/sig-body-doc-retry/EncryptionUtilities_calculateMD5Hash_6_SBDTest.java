package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateMD5Hash_6_SBDTest {

    @Test
    public void testCalculateMD5Hash() {
        // Test known MD5 hash for the string "hello"
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateMD5Hash(helloBytes);
        // The implementation returns uppercase hex; normalize to lowercase for comparison
        assertEquals("5d41402abc4b2a76b9719d911017c592", helloHash.toLowerCase());

        // Test MD5 hash for an empty byte array (should be the hash of an empty string)
        byte[] emptyBytes = new byte[0];
        String emptyHash = EncryptionUtilities.calculateMD5Hash(emptyBytes);
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", emptyHash.toLowerCase());
    }
}
