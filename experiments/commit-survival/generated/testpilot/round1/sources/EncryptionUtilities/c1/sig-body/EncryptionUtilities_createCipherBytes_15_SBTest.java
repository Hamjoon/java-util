package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_createCipherBytes_15_SBTest {

    @Test
    public void testCreateCipherBytes() {
        // Known MD5 hash for an empty string: d41d8cd98f00b204e9800998ecf8427e
        // bitsNeeded = 128 -> 16 bytes -> first 16 hex chars of the hash
        String emptyKey = "";
        int bits128 = 128;
        byte[] result128 = EncryptionUtilities.createCipherBytes(emptyKey, bits128);
        assertNotNull("Result should not be null", result128);
        assertEquals("Length should be bitsNeeded/8", bits128 / 8, result128.length);
        String expectedHex128 = "d41d8cd98f00b204";
        assertArrayEquals("Byte content should match first 16 hex chars of MD5",
                expectedHex128.getBytes(java.nio.charset.StandardCharsets.UTF_8), result128);

        // bitsNeeded = 64 -> 8 bytes -> first 8 hex chars of the hash
        int bits64 = 64;
        byte[] result64 = EncryptionUtilities.createCipherBytes(emptyKey, bits64);
        assertNotNull("Result should not be null for 64 bits", result64);
        assertEquals("Length should be bitsNeeded/8 for 64 bits", bits64 / 8, result64.length);
        String expectedHex64 = "d41d8cd9";
        assertArrayEquals("Byte content should match first 8 hex chars of MD5",
                expectedHex64.getBytes(java.nio.charset.StandardCharsets.UTF_8), result64);

        // Different key should produce a different byte array
        String otherKey = "different";
        byte[] resultOther = EncryptionUtilities.createCipherBytes(otherKey, bits128);
        assertNotNull("Result should not be null for other key", resultOther);
        assertEquals("Length should still be bitsNeeded/8", bits128 / 8, resultOther.length);
        // The two results must not be equal
        assertFalse("Different keys must yield different cipher bytes",
                java.util.Arrays.equals(result128, resultOther));

        // Null key should throw NullPointerException
        try {
            EncryptionUtilities.createCipherBytes(null, bits128);
            fail("Expected NullPointerException when key is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
