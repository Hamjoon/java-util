package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_STest {

    @Test
    public void testCalculateSHA256Hash() {
        // Arrange: known input and its SHA‑256 hash (hex, lower‑case)
        byte[] input = "hello world".getBytes(StandardCharsets.UTF_8);
        String expectedHash = "b94d27b9934d3e08a52e52d7da7dabfac484efe37a5380ee9088f7ace2efcde9";

        // Act: calculate the hash using the utility method
        String actualHash = EncryptionUtilities.calculateSHA256Hash(input);

        // Assert: the calculated hash matches the expected value (case‑insensitive)
        assertEquals("SHA‑256 hash of \"hello world\" should match the known value",
                     expectedHash,
                     actualHash.toLowerCase());
    }
}
