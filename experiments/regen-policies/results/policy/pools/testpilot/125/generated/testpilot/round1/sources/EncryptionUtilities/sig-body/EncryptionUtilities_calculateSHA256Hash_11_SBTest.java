package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_SBTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Test a known non‑empty input
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String expectedHelloHash = "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824";
        String actualHelloHash = EncryptionUtilities.calculateSHA256Hash(helloBytes);
        assertEquals("SHA‑256 hash of \"hello\" does not match expected value", expectedHelloHash, actualHelloHash);

        // Test the empty byte array (edge case)
        byte[] emptyBytes = new byte[0];
        String expectedEmptyHash = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
        String actualEmptyHash = EncryptionUtilities.calculateSHA256Hash(emptyBytes);
        assertEquals("SHA‑256 hash of empty array does not match expected value", expectedEmptyHash, actualEmptyHash);
    }
}
