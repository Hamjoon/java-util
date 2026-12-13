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
        // Arrange: known input and its SHA‑512 hash (lower‑case hex)
        byte[] input = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        String expectedHash = "07e547d9586f6a73f73fbac0435ed76951218fb7d0c8d788a309d785436bbb64"
                            + "2e93a252a954f23912547d1e8a3b5ed6e1bfd7097821233fa0538f3db854fee6";

        // Act: calculate the hash using the utility method
        String actualHash = EncryptionUtilities.calculateSHA512Hash(input);

        // Assert: the calculated hash must match the expected value
        assertEquals("SHA‑512 hash does not match the expected value", expectedHash, actualHash);
    }
}
