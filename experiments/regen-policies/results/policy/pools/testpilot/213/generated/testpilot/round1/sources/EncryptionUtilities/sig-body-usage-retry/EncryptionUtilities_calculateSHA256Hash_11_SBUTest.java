package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateSHA256Hash(byte[])}.
 */
public class EncryptionUtilities_calculateSHA256Hash_11_SBUTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Test vector 1: empty byte array
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateSHA256Hash(empty);
        // The implementation returns the hash in upper‑case; compare case‑insensitively.
        assertEquals(
                "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
                emptyHash.toLowerCase()
        );

        // Test vector 2: the UTF‑8 bytes of the string "hello"
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateSHA256Hash(helloBytes);
        assertEquals(
                "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824",
                helloHash.toLowerCase()
        );
    }
}
