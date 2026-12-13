package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateMD5Hash_6_SDTest {

    @Test
    public void testCalculateMD5Hash() {
        // Verify MD5 hash for a known non‑empty input (uppercase expected value)
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateMD5Hash(helloBytes);
        assertEquals("5D41402ABC4B2A76B9719D911017C592", helloHash);

        // Verify MD5 hash for an empty byte array (uppercase expected value)
        String emptyHash = EncryptionUtilities.calculateMD5Hash(new byte[0]);
        assertEquals("D41D8CD98F00B204E9800998ECF8427E", emptyHash);

        // Verify that a null input yields null
        assertNull(EncryptionUtilities.calculateMD5Hash(null));
    }
}
