package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateSHA512Hash_13_SBDUTest {

    @Test
    public void testCalculateSHA512Hash() {
        // Test that a null input returns null
        assertNull("Hash of null should be null", EncryptionUtilities.calculateSHA512Hash(null));

        // Test that the SHA‑512 hash of an empty byte array matches the known test vector
        byte[] empty = new byte[0];
        String expectedEmptyHash = "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9"
                                 + "ce47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e";

        String actualEmptyHash = EncryptionUtilities.calculateSHA512Hash(empty);
        // Normalize both strings to lower‑case to avoid case‑sensitivity issues
        assertEquals("SHA‑512 hash of empty array does not match expected value",
                     expectedEmptyHash.toLowerCase(),
                     actualEmptyHash == null ? null : actualEmptyHash.toLowerCase());
    }
}
