package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateMD5Hash(byte[])}.
 */
public class EncryptionUtilities_calculateMD5Hash_6_SBTest {

    @Test
    public void testCalculateMD5Hash() {
        // Test MD5 of an empty byte array
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateMD5Hash(empty);
        // EncryptionUtilities returns the hash in upper‑case hexadecimal
        assertEquals("D41D8CD98F00B204E9800998ECF8427E", emptyHash);

        // Test MD5 of the string "hello"
        byte[] hello = "hello".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateMD5Hash(hello);
        assertEquals("5D41402ABC4B2A76B9719D911017C592", helloHash);
    }
}
