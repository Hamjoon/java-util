package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateMD5Hash_6_SDUTest {

    @Test
    public void testCalculateMD5Hash() {
        // Test a known input string
        byte[] data = "hello world".getBytes(StandardCharsets.UTF_8);
        // Expected MD5 hash in the same case as the implementation returns (uppercase)
        String expectedMd5 = "5EB63BBBE01EEED093CB22BB8F5ACDC3";
        String actualMd5 = EncryptionUtilities.calculateMD5Hash(data);
        assertEquals("MD5 hash should match the known value for 'hello world'", expectedMd5, actualMd5);

        // Test null input handling
        assertNull("MD5 hash of null should be null", EncryptionUtilities.calculateMD5Hash(null));
    }
}
