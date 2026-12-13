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
        // EncryptionUtilities returns the SHA‑1 hash in upper‑case hexadecimal
        String expectedSha1 = "2AAE6C35C94FCFB415DBE95F408B9CE91EE846ED";
        String actualSha1 = EncryptionUtilities.calculateSHA1Hash(helloWorld);
        assertEquals("SHA-1 hash of 'hello world' should match the known value", expectedSha1, actualSha1);

        // Test null input returns null
        assertNull("SHA-1 hash of null input should be null", EncryptionUtilities.calculateSHA1Hash(null));
    }
}
