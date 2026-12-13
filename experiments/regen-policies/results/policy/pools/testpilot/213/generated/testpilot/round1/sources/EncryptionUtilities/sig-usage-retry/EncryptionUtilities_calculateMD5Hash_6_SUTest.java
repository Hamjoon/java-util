package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateMD5Hash_6_SUTest {

    @Test
    public void testCalculateMD5Hash() {
        // Known test vector: "The quick brown fox jumps over the lazy dog"
        // MD5 = 9e107d9d372bb6826bd81d3542a419d6 (lower‑case representation)
        byte[] input = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        String expected = "9e107d9d372bb6826bd81d3542a419d6";

        String actual = EncryptionUtilities.calculateMD5Hash(input);
        assertNotNull("MD5 hash should not be null", actual);

        // Normalise to lower‑case because EncryptionUtilities returns an upper‑case hex string
        actual = actual.toLowerCase();

        assertEquals("MD5 hash does not match expected value", expected, actual);

        // Verify that a different input yields a different hash
        byte[] differentInput = "The quick brown fox jumps over the lazy dog.".getBytes(StandardCharsets.UTF_8);
        String differentHash = EncryptionUtilities.calculateMD5Hash(differentInput).toLowerCase();
        assertNotEquals("Different input should produce a different MD5 hash", actual, differentHash);
    }
}
