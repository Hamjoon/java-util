package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateHash(MessageDigest, byte[])}.
 */
public class EncryptionUtilities_calculateHash_24_STest {

    @Test
    public void testCalculateHash() throws Exception {
        // Known SHA‑256 hash of the UTF‑8 string "hello"
        final String expectedHelloHash = "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824";

        // Compute hash using the utility method
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String actualHelloHash = EncryptionUtilities.calculateHash(sha256, helloBytes);

        assertEquals("Hash of \"hello\" does not match expected SHA‑256 value", expectedHelloHash, actualHelloHash);

        // Verify that the method works for an empty byte array as well
        final String expectedEmptyHash = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
        MessageDigest sha256ForEmpty = MessageDigest.getInstance("SHA-256");
        byte[] emptyBytes = new byte[0];
        String actualEmptyHash = EncryptionUtilities.calculateHash(sha256ForEmpty, emptyBytes);

        assertEquals("Hash of empty byte array does not match expected SHA‑256 value", expectedEmptyHash, actualEmptyHash);
    }
}
