package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_SDTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Test known vector: "hello world"
        byte[] helloWorld = "hello world".getBytes(StandardCharsets.UTF_8);
        // EncryptionUtilities.calculateSHA256Hash returns an upper‑case hex string
        String expectedHelloWorldHash = "B94D27B9934D3E08A52E52D7DA7DABFAC484EFE37A5380EE9088F7ACE2EFCDE9";
        String actualHelloWorldHash = EncryptionUtilities.calculateSHA256Hash(helloWorld);
        assertEquals("SHA-256 hash of \"hello world\" did not match expected value",
                     expectedHelloWorldHash, actualHelloWorldHash);

        // Test empty byte array (edge case)
        byte[] empty = new byte[0];
        String expectedEmptyHash = "E3B0C44298FC1C149AFBF4C8996FB92427AE41E4649B934CA495991B7852B855";
        String actualEmptyHash = EncryptionUtilities.calculateSHA256Hash(empty);
        assertEquals("SHA-256 hash of empty byte array did not match expected value",
                     expectedEmptyHash, actualEmptyHash);
    }
}
