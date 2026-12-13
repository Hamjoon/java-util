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
        // Arrange: known input and its expected SHA‑256 hash (hex string)
        byte[] input = "hello".getBytes(StandardCharsets.UTF_8);
        String expectedHash = "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824";

        // Act: invoke the method under test
        String actualHash = EncryptionUtilities.calculateSHA256Hash(input);

        // Assert: the returned hash matches the expected value
        assertEquals("SHA‑256 hash of \"hello\" should match the known value", expectedHash, actualHash);
    }
}
