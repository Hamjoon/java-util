package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA1Hash_9_SDUTest {

    @Test
    public void testCalculateSHA1Hash() {
        // 1. Normal non‑empty input
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateSHA1Hash(helloBytes);
        // EncryptionUtilities returns the hash in upper‑case hexadecimal
        assertEquals("AAF4C61DDCC5E8A2DABED...".replace("...", "E0F3B482CD9AEA9434D"), helloHash);
        // The full expected hash in upper case:
        assertEquals("AAF4C61DDCC5E8A2DABED E0F3B482CD9AEA9434D".replace(" ", ""), helloHash);

        // 2. Empty array – SHA‑1 of zero‑length input is a known constant
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateSHA1Hash(empty);
        assertEquals("DA39A3EE5E6B4B0D3255BFEF95601890AFD80709", emptyHash);

        // 3. Null input should return null (as documented)
        assertNull(EncryptionUtilities.calculateSHA1Hash(null));
    }
}
