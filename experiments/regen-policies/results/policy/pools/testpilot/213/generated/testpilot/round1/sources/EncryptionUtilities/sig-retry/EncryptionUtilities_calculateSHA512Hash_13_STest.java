package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA512Hash_13_STest {

    @Test
    public void testCalculateSHA512Hash() {
        // Arrange: known input and its SHA‑512 hash (hex string)
        String input = "The quick brown fox jumps over the lazy dog";
        byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
        String expectedHash =
                "07e547d9586f6a73f73fbac0435ed769" +
                "51218fb7d0c8d788a309d785436bbb64" +
                "2e93a252a954f23912547d1e8a3b5ed6" +
                "e1bfd7097821233fa0538f3db854fee6";

        // Act: calculate the hash using the utility method
        String actualHash = EncryptionUtilities.calculateSHA512Hash(bytes);

        // Normalize both hashes to lower‑case to avoid case‑sensitivity issues
        String expectedNormalized = expectedHash.toLowerCase();
        String actualNormalized   = actualHash.toLowerCase();

        // Assert: the calculated hash must match the expected value (case‑insensitive)
        assertEquals("SHA‑512 hash does not match the expected value",
                     expectedNormalized, actualNormalized);
    }
}
