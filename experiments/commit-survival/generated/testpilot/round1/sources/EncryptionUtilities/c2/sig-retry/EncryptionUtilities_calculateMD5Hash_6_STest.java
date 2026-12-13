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
        // Test a known non‑empty input
        byte[] helloBytes = "test".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateMD5Hash(helloBytes);
        // MD5("test") = 098F6BCD4621D373CADE4E832627B4F6 (uppercase as returned by the utility)
        assertEquals("098F6BCD4621D373CADE4E832627B4F6", helloHash);

        // Test the empty byte array (MD5 of empty string)
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateMD5Hash(empty);
        // MD5("") = D41D8CD98F00B204E9800998ECF8427E (uppercase as returned by the utility)
        assertEquals("D41D8CD98F00B204E9800998ECF8427E", emptyHash);
    }
}
