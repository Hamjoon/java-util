package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateHash_24_SDTest {

    @Test
    public void testCalculateHash() throws NoSuchAlgorithmException {
        // Arrange: known input and expected SHA‑256 hash (uppercase to match the utility output)
        byte[] input = "hello world".getBytes(StandardCharsets.UTF_8);
        String expectedHash = "B94D27B9934D3E08A52E52D7DA7DABFAC484EFE37A5380EE9088F7ACE2EFCDE9";

        // Act: calculate the hash using the utility method
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        String actualHash = EncryptionUtilities.calculateHash(md, input);

        // Assert: the returned hash matches the expected value
        assertEquals(
                "The SHA‑256 hash of \"hello world\" should match the known value",
                expectedHash,
                actualHash
        );
    }
}
