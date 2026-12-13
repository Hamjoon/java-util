package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_SUTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Test known SHA‑256 hash for the string "hello"
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String expectedHelloHash = "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824";
        String actualHelloHash = EncryptionUtilities.calculateSHA256Hash(helloBytes);
        assertEquals("SHA‑256 hash of \"hello\" did not match expected value", expectedHelloHash, actualHelloHash);

        // Test SHA‑256 hash for an empty byte array
        byte[] emptyBytes = new byte[0];
        String expectedEmptyHash = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
        String actualEmptyHash = EncryptionUtilities.calculateSHA256Hash(emptyBytes);
        assertEquals("SHA‑256 hash of empty array did not match expected value", expectedEmptyHash, actualEmptyHash);
    }
}
