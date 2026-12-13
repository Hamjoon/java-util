package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;

import static org.junit.Assert.*;

public class EncryptionUtilities_createCipherBytes_15_SBTest {

    @Test
    public void testCreateCipherBytes() throws Exception {
        // --------------------------------------------------------------------
        // Empty key – verify that the returned bytes are the first N bytes of
        // the MD5 hash of the empty string.
        // --------------------------------------------------------------------
        String emptyKey = "";
        int bits128 = 128;                     // 16 bytes
        byte[] result128 = EncryptionUtilities.createCipherBytes(emptyKey, bits128);
        assertNotNull("Result should not be null", result128);
        assertEquals("Length should be bitsNeeded/8", bits128 / 8, result128.length);

        byte[] md5Empty = MessageDigest.getInstance("MD5")
                .digest(emptyKey.getBytes(StandardCharsets.UTF_8));
        byte[] expected128 = Arrays.copyOf(md5Empty, bits128 / 8);
        assertArrayEquals("Byte content should match first 16 bytes of MD5",
                expected128, result128);

        // --------------------------------------------------------------------
        // 64‑bit version – first 8 bytes of the same MD5 hash.
        // --------------------------------------------------------------------
        int bits64 = 64;                       // 8 bytes
        byte[] result64 = EncryptionUtilities.createCipherBytes(emptyKey, bits64);
        assertNotNull("Result should not be null for 64 bits", result64);
        assertEquals("Length should be bitsNeeded/8 for 64 bits", bits64 / 8, result64.length);

        byte[] expected64 = Arrays.copyOf(md5Empty, bits64 / 8);
        assertArrayEquals("Byte content should match first 8 bytes of MD5",
                expected64, result64);

        // --------------------------------------------------------------------
        // Different key – should produce a different byte array.
        // --------------------------------------------------------------------
        String otherKey = "different";
        byte[] resultOther = EncryptionUtilities.createCipherBytes(otherKey, bits128);
        assertNotNull("Result should not be null for other key", resultOther);
        assertEquals("Length should still be bitsNeeded/8", bits128 / 8, resultOther.length);
        assertFalse("Different keys must yield different cipher bytes",
                Arrays.equals(result128, resultOther));

        // --------------------------------------------------------------------
        // Null key – should throw a NullPointerException (or IllegalArgumentException).
        // --------------------------------------------------------------------
        try {
            EncryptionUtilities.createCipherBytes(null, bits128);
            fail("Expected NullPointerException or IllegalArgumentException when key is null");
        } catch (NullPointerException | IllegalArgumentException expected) {
            // expected exception
        }
    }
}
