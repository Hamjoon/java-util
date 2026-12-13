package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA1Hash_9_SDTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Test normal input
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateSHA1Hash(helloBytes);
        // EncryptionUtilities returns the hash in upper‑case hexadecimal
        assertEquals("AAF4C61DDCC5E8A2DABED E0F3B482CD9AEA9434D".replace(" ", ""), helloHash);

        // Test empty array (SHA‑1 of empty string)
        byte[] emptyBytes = new byte[0];
        String emptyHash = EncryptionUtilities.calculateSHA1Hash(emptyBytes);
        assertEquals("DA39A3EE5E6B4B0D3255BF EF95601890AFD80709".replace(" ", ""), emptyHash);

        // Test null input returns null
        assertNull(EncryptionUtilities.calculateSHA1Hash(null));
    }
}
