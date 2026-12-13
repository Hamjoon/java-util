package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;

/**
 * Unit test for {@link EncryptionUtilities#calculateSHA256Hash(byte[])}.
 */
public class EncryptionUtilities_calculateSHA256Hash_11_SUTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Arrange: known input and its expected SHA‑256 hash (hex string, upper‑case to match the implementation)
        byte[] input = "hello".getBytes(StandardCharsets.UTF_8);
        String expectedHash = "2CF24DBA5FB0A30E26E83B2AC5B9E29E1B161E5C1FA7425E73043362938B9824";

        // Act: invoke the method under test
        String actualHash = EncryptionUtilities.calculateSHA256Hash(input);

        // Assert: the returned hash matches the expected value
        assertEquals("SHA‑256 hash of \"hello\" should match the known value", expectedHash, actualHash);
    }
}
