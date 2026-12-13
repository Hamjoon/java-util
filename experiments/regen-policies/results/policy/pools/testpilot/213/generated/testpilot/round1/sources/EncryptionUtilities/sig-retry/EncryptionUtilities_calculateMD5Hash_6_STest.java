package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateMD5Hash_6_STest {

    @Test
    public void testCalculateMD5Hash() {
        // Arrange: known input and its MD5 hash (upper‑case hex, matching the utility output)
        byte[] input = "hello".getBytes(StandardCharsets.UTF_8);
        String expectedHash = "5D41402ABC4B2A76B9719D911017C592";

        // Act: calculate the MD5 hash using the utility method
        String actualHash = EncryptionUtilities.calculateMD5Hash(input);

        // Assert: the calculated hash matches the expected value
        assertEquals("MD5 hash of \"hello\" should match the known value", expectedHash, actualHash);
    }
}
