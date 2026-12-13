package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_SBTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Known SHA‑256 hash for "hello world" (uppercase to match the implementation output)
        byte[] helloWorld = "hello world".getBytes(StandardCharsets.UTF_8);
        String expectedHelloWorldHash = "B94D27B9934D3E08A52E52D7DA7DABFAC484EFE37A5380EE9088F7ACE2EF CDE9".replaceAll("\\s+", "");
        String actualHelloWorldHash = EncryptionUtilities.calculateSHA256Hash(helloWorld);
        assertEquals("SHA‑256 hash of \"hello world\" does not match", expectedHelloWorldHash, actualHelloWorldHash);

        // Known SHA‑256 hash for an empty byte array (uppercase)
        byte[] empty = new byte[0];
        String expectedEmptyHash = "E3B0C44298FC1C149AFBF4C8996FB92427AE41E4649B934CA495991B7852B855";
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
