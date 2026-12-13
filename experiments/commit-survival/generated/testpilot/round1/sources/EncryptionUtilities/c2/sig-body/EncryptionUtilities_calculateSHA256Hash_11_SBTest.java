package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_SBTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Known SHA‑256 hash for "hello world"
        byte[] helloWorld = "hello world".getBytes(StandardCharsets.UTF_8);
        String expectedHelloWorldHash = "b94d27b9934d3e08a52e52d7da7dabfac484efe37a5380ee9088f7ace2efcde9";
        String actualHelloWorldHash = EncryptionUtilities.calculateSHA256Hash(helloWorld);
        assertEquals("SHA‑256 hash of \"hello world\" does not match", expectedHelloWorldHash, actualHelloWorldHash);

        // Known SHA‑256 hash for an empty byte array
        byte[] empty = new byte[0];
        String expectedEmptyHash = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
        String actualEmptyHash = EncryptionUtilities.calculateSHA256Hash(empty);
        assertEquals("SHA‑256 hash of empty array does not match", expectedEmptyHash, actualEmptyHash);

        // Verify that a null argument results in a NullPointerException
        try {
            EncryptionUtilities.calculateSHA256Hash(null);
            fail("Expected NullPointerException when input byte array is null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
