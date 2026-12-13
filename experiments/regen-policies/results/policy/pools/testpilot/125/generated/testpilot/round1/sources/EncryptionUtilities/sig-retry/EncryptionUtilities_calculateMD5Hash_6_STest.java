package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateMD5Hash(byte[])}.
 */
public class EncryptionUtilities_calculateMD5Hash_6_STest {

    @Test
    public void testCalculateMD5Hash() {
        // Test a known non‑empty input.
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateMD5Hash(helloBytes);
        // EncryptionUtilities returns the hash in upper‑case hexadecimal.
        assertEquals("5D41402ABC4B2A76B9719D911017C592", helloHash);

        // Test the empty byte array (MD5 of an empty string).
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateMD5Hash(empty);
        assertEquals("D41D8CD98F00B204E9800998ECF8427E", emptyHash);
    }
}
