package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_SDUTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Known SHA‑256 hash for the UTF‑8 string "hello"
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String expectedHelloHash = "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824";
        String actualHelloHash = EncryptionUtilities.calculateSHA256Hash(helloBytes);
        // The implementation may return upper‑case hex; normalise to lower‑case for comparison
        assertEquals("SHA‑256 hash of \"hello\" should match expected value",
                     expectedHelloHash,
                     actualHelloHash == null ? null : actualHelloHash.toLowerCase());

        // SHA‑256 hash of an empty byte array (empty string)
        byte[] emptyBytes = new byte[0];
        String expectedEmptyHash = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
        String actualEmptyHash = EncryptionUtilities.calculateSHA256Hash(emptyBytes);
        assertEquals("SHA‑256 hash of empty array should match expected value",
                     expectedEmptyHash,
                     actualEmptyHash == null ? null : actualEmptyHash.toLowerCase());

        // Null input should return null
        assertNull("SHA‑256 hash of null should be null",
                   EncryptionUtilities.calculateSHA256Hash(null));
    }
}
