package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_STest {

    @Test
    public void testCalculateSHA256Hash() {
        // Test known hash for "hello world"
        byte[] helloWorldBytes = "hello world".getBytes(StandardCharsets.UTF_8);
        String expectedHelloWorldHash = "b94d27b9934d3e08a52e52d7da7dabfac484efe37a5380ee9088f7ace2efcde9";
        String actualHelloWorldHash = EncryptionUtilities.calculateSHA256Hash(helloWorldBytes).toLowerCase();
        assertEquals("SHA-256 hash of 'hello world' should match the known value",
                     expectedHelloWorldHash, actualHelloWorldHash);

        // Test known hash for empty input
        byte[] emptyBytes = new byte[0];
        String expectedEmptyHash = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
        String actualEmptyHash = EncryptionUtilities.calculateSHA256Hash(emptyBytes).toLowerCase();
        assertEquals("SHA-256 hash of empty byte array should match the known value",
                     expectedEmptyHash, actualEmptyHash);
    }
}
