package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateHash_24_SBTest {

    @Test
    public void testCalculateHash() throws Exception {
        // 1. Verify that a null byte array returns null
        MessageDigest mdNull = MessageDigest.getInstance("MD5");
        assertNull("calculateHash should return null when the input byte array is null",
                EncryptionUtilities.calculateHash(mdNull, null));

        // 2. Verify that a known input produces the expected MD5 hash string
        // The MD5 hash of the ASCII string "abc" is
        // 900150983CD24FB0D6963F7D28E17F72 (hex, upper‑case) – this matches the current implementation
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] input = "abc".getBytes(StandardCharsets.UTF_8);
        String actualHash = EncryptionUtilities.calculateHash(md, input);
        String expectedHash = "900150983CD24FB0D6963F7D28E17F72";

        assertEquals("calculateHash should return the correct MD5 hex string for the input",
                expectedHash, actualHash);
    }
}
