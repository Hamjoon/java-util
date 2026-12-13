package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateMD5Hash_6_SBUTest {

    @Test
    public void testCalculateMD5Hash() {
        // Test MD5 of an empty byte array
        byte[] empty = new byte[0];
        String expectedEmpty = "D41D8CD98F00B204E9800998ECF8427E";
        assertEquals(expectedEmpty, EncryptionUtilities.calculateMD5Hash(empty));

        // Test MD5 of a known string
        String text = "The quick brown fox jumps over the lazy dog";
        byte[] data = text.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        String expected = "9E107D9D372BB6826BD81D3542A419D6";
        assertEquals(expected, EncryptionUtilities.calculateMD5Hash(data));

        // Verify deterministic output (same input yields same hash each call)
        String first = EncryptionUtilities.calculateMD5Hash(data);
        String second = EncryptionUtilities.calculateMD5Hash(data);
        assertEquals(first, second);
    }
}
