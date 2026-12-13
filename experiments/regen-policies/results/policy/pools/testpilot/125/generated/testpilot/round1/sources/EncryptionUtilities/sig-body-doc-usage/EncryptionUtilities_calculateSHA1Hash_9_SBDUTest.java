package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA1Hash_9_SBDUTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Test a known input string
        byte[] helloWorld = "hello world".getBytes(StandardCharsets.UTF_8);
        String expectedSha1 = "2aae6c35c94fcfb415dbe95f408b9ce91ee846ed";
        String actualSha1 = EncryptionUtilities.calculateSHA1Hash(helloWorld);
        assertEquals("SHA-1 hash of 'hello world' should match the known value", expectedSha1, actualSha1);

        // Test null input returns null
        assertNull("SHA-1 hash of null input should be null", EncryptionUtilities.calculateSHA1Hash(null));
    }
}
