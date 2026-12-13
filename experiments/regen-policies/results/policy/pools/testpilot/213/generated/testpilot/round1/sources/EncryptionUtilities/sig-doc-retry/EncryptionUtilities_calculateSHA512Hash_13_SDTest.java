package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateSHA512Hash_13_SDTest {

    @Test
    public void testCalculateSHA512Hash() {
        // Test with a known input: empty byte array.
        byte[] empty = new byte[0];
        String expectedEmptyHash = "CF83E1357EEFB8BDF1542850D66D8007"
                + "D620E4050B5715DC83F4A921D36CE9CE"
                + "47D0D13C5D85F2B0FF8318D2877EEC2F"
                + "63B931BD47417A81A538327AF927DA3E";
        String actualEmptyHash = EncryptionUtilities.calculateSHA512Hash(empty);
        assertEquals("SHA-512 hash of empty array should match known value", expectedEmptyHash, actualEmptyHash);

        // Test that null input returns null.
        assertNull("SHA-512 hash of null should be null", EncryptionUtilities.calculateSHA512Hash(null));
    }
}
