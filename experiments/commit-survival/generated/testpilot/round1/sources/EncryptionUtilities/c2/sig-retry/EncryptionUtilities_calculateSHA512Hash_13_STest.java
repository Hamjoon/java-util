package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Unit test for {@link EncryptionUtilities#calculateSHA512Hash(byte[])}.
 */
public class EncryptionUtilities_calculateSHA512Hash_13_STest {

    @Test
    public void testCalculateSHA512Hash() {
        // Arrange: known input and its SHA‑512 hash (upper‑case hex, matching the utility output)
        byte[] input = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        String expectedHash = "07E547D9586F6A73F73FBAC0435ED76951218FB7D0C8D788A309D785436BBB64"
                            + "2E93A252A954F23912547D1E8A3B5ED6E1BFD7097821233FA0538F3DB854FEE6";

        // Act: calculate the hash using the utility method
        String actualHash = EncryptionUtilities.calculateSHA512Hash(input);

        // Assert: the calculated hash must match the expected value
        assertEquals("SHA‑512 hash does not match the expected value", expectedHash, actualHash);
    }
}
