package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_SDUTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Known input: "hello"
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String expectedHelloHash = "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824";
        assertEquals("SHA-256 hash of \"hello\" should match expected value",
                expectedHelloHash,
                EncryptionUtilities.calculateSHA256Hash(helloBytes));

        // Empty byte array
        byte[] emptyBytes = new byte[0];
        String expectedEmptyHash = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
        assertEquals("SHA-256 hash of empty array should match expected value",
                expectedEmptyHash,
                EncryptionUtilities.calculateSHA256Hash(emptyBytes));

        // Null input should return null
        assertNull("SHA-256 hash of null input should be null",
                EncryptionUtilities.calculateSHA256Hash(null));
    }
}
