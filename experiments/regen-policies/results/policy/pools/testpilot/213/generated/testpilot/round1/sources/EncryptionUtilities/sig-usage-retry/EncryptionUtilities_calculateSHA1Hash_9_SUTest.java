package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateSHA1Hash_9_SUTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Arrange: known input and its SHA‑1 hash (lower‑case hex)
        byte[] input = "The quick brown fox jumps over the lazy dog".getBytes();
        String expectedSha1 = "2fd4e1c67a2d28fced849ee1bb76e7391b93eb12";

        // Act: calculate the SHA‑1 hash using the utility method
        String actualSha1 = EncryptionUtilities.calculateSHA1Hash(input);

        // Assert: the calculated hash matches the known reference value (case‑insensitive)
        assertEquals(
                "SHA‑1 hash should match the known reference value (case‑insensitive)",
                expectedSha1.toLowerCase(),
                actualSha1.toLowerCase()
        );
    }
}
