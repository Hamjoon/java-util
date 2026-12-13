package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateSHA256Hash_11_SBTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Arrange: known input and its SHA‑256 hash (lower‑case hex)
        byte[] input = "hello".getBytes();
        String expectedHash = "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824";

        // Act: invoke the method under test
        String actualHash = EncryptionUtilities.calculateSHA256Hash(input);

        // Assert: the returned hash matches the expected value
        assertEquals("SHA‑256 hash of \"hello\" should match the known value", expectedHash, actualHash);
    }
}
