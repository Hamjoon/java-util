package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_SDTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Arrange: known input and its SHA‑256 hash (hex string, lower‑case)
        byte[] input = "hello".getBytes(StandardCharsets.UTF_8);
        String expectedHash = "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824";

        // Act: calculate the hash using the utility method
        String actualHash = EncryptionUtilities.calculateSHA256Hash(input);

        // Assert: compare hashes case‑insensitively (normalize both to lower case)
        assertEquals(
                "SHA‑256 hash of \"hello\" should match the known value (case‑insensitive)",
                expectedHash.toLowerCase(),
                actualHash.toLowerCase()
        );
    }
}
