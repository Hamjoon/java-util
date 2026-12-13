package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateMD5Hash_6_SBDTest {

    @Test
    public void testCalculateMD5Hash() {
        // Test known input "hello"
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateMD5Hash(helloBytes);
        // EncryptionUtilities returns the hash in upper‑case hexadecimal
        assertEquals("5D41402ABC4B2A76B9719D911017C592", helloHash);

        // Test empty byte array
        byte[] emptyBytes = new byte[0];
        String emptyHash = EncryptionUtilities.calculateMD5Hash(emptyBytes);
        assertEquals("D41D8CD98F00B204E9800998ECF8427E", emptyHash);

        // Test null input returns null
        assertNull(EncryptionUtilities.calculateMD5Hash(null));
    }
}
