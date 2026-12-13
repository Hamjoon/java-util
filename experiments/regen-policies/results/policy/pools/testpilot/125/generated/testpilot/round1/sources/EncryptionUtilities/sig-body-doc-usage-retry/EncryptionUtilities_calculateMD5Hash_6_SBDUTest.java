package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateMD5Hash_6_SBDUTest {

    @Test
    public void testCalculateMD5Hash() {
        // 1. Normal non‑empty input – verify known MD5 hash (uppercase, as returned by the method)
        byte[] helloBytes = "hello".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        String expectedHelloHash = "5D41402ABC4B2A76B9719D911017C592";
        String actualHelloHash = EncryptionUtilities.calculateMD5Hash(helloBytes);
        assertEquals("MD5 hash of \"hello\" should match the known value", expectedHelloHash, actualHelloHash);

        // 2. Empty byte array – MD5 of empty string is a well‑known constant (uppercase)
        byte[] empty = new byte[0];
        String expectedEmptyHash = "D41D8CD98F00B204E9800998ECF8427E";
        String actualEmptyHash = EncryptionUtilities.calculateMD5Hash(empty);
        assertEquals("MD5 hash of empty array should match the known value", expectedEmptyHash, actualEmptyHash);

        // 3. Null input – method should return null per its contract
        assertNull("MD5 hash of null input should be null", EncryptionUtilities.calculateMD5Hash(null));
    }
}
