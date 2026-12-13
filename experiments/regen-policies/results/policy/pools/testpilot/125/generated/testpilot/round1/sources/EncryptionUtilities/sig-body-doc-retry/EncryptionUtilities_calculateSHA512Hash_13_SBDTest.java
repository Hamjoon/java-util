package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA512Hash_13_SBDTest {

    @Test
    public void testCalculateSHA512Hash() {
        // Test null input returns null
        assertNull("Hash of null should be null", EncryptionUtilities.calculateSHA512Hash(null));

        // Test empty byte array
        byte[] empty = new byte[0];
        String expectedEmptyHash = "CF83E1357EEFB8BDF1542850D66D8007D620E4050B5715DC83F4A921D36CE9CE"
                                 + "47D0D13C5D85F2B0FF8318D2877EEC2F63B931BD47417A81A538327AF927DA3E";
        assertEquals("SHA-512 hash of empty array is incorrect",
                expectedEmptyHash,
                EncryptionUtilities.calculateSHA512Hash(empty));

        // Test known string \"abc\"
        byte[] abc = "abc".getBytes(StandardCharsets.UTF_8);
        String expectedAbcHash = "DDAF35A193617ABACC417349AE20413112E6FA4E89A97EA20A9EEEE64B55D39A"
                               + "2192992A274FC1A836BA3C23A3FEEBBD454D4423643CE80E2A9AC94FA54CA49F";
        assertEquals("SHA-512 hash of \"abc\" is incorrect",
                expectedAbcHash,
                EncryptionUtilities.calculateSHA512Hash(abc));
    }
}
