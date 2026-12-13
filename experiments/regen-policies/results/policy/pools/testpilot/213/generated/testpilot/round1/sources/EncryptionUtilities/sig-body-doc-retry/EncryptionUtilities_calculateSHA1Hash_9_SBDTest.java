package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateSHA1Hash_9_SBDTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Known SHA-1 hash for "hello world"
        byte[] helloWorldBytes = "hello world".getBytes();
        String expectedHelloWorldHash = "2aae6c35c94fcfb415dbe95f408b9ce91ee846ed";
        String actualHelloWorldHash = EncryptionUtilities.calculateSHA1Hash(helloWorldBytes);
        // Normalize case before comparison
        assertEquals("SHA-1 hash of 'hello world' should match expected value",
                     expectedHelloWorldHash, actualHelloWorldHash != null ? actualHelloWorldHash.toLowerCase() : null);

        // SHA-1 hash for empty byte array
        byte[] emptyBytes = new byte[0];
        String expectedEmptyHash = "da39a3ee5e6b4b0d3255bfef95601890afd80709";
        String actualEmptyHash = EncryptionUtilities.calculateSHA1Hash(emptyBytes);
        // Normalize case before comparison
        assertEquals("SHA-1 hash of empty array should match expected value",
                     expectedEmptyHash, actualEmptyHash != null ? actualEmptyHash.toLowerCase() : null);

        // Null input should return null
        assertNull("SHA-1 hash of null input should be null",
                   EncryptionUtilities.calculateSHA1Hash(null));
    }
}
