package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_STest {

    @Test
    public void testCalculateSHA256Hash() {
        // Arrange: known input and its SHA‑256 hash (hex, lower‑case)
        byte[] data = "hello".getBytes(StandardCharsets.UTF_8);
        String expectedHash = "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824";

        // Act: calculate the hash using the method under test
        String actualHash = EncryptionUtilities.calculateSHA256Hash(data);

        // Assert: basic sanity checks
        assertNotNull("Hash should not be null", actualHash);
        // Compare case‑insensitively because the implementation returns upper‑case hex
        assertEquals("SHA‑256 hash does not match expected value (case‑insensitive)",
                     expectedHash.toLowerCase(),
                     actualHash.toLowerCase());

        // Assert: hash format – 64 hex characters (allow both lower‑ and upper‑case)
        assertThat(actualHash, Matchers.matchesPattern("^[0-9a-fA-F]{64}$"));
    }
}
