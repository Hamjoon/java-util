package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateSHA512Hash_13_SDTest {

    @Test
    public void testCalculateSHA512Hash() {
        // Test with a known input: empty byte array.
        byte[] empty = new byte[0];
        String expectedEmptyHash = "cf83e1357eefb8bdf1542850d66d8007"
                + "d620e4050b5715dc83f4a921d36ce9ce"
                + "47d0d13c5d85f2b0ff8318d2877eec2f"
                + "63b931bd47417a81a538327af927da3e";
        String actualEmptyHash = EncryptionUtilities.calculateSHA512Hash(empty);
        assertEquals("SHA-512 hash of empty array should match known value", expectedEmptyHash, actualEmptyHash);

        // Test that null input returns null.
        assertNull("SHA-512 hash of null should be null", EncryptionUtilities.calculateSHA512Hash(null));
    }
}
