package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateMD5Hash(byte[])}.
 */
public class EncryptionUtilities_calculateMD5Hash_6_SBTest {

    @Test
    public void testCalculateMD5Hash() {
        // Arrange: known input and its MD5 hash (lower‑case hex)
        byte[] input = "hello".getBytes(StandardCharsets.UTF_8);
        String expectedHash = "5d41402abc4b2a76b9719d911017c592";

        // Act: calculate the MD5 hash using the utility method
        String actualHash = EncryptionUtilities.calculateMD5Hash(input);

        // Assert: the calculated hash matches the expected value (case‑insensitive)
        assertEquals("MD5 hash of \"hello\" should match the known value",
                     expectedHash,
                     actualHash.toLowerCase());
    }
}
