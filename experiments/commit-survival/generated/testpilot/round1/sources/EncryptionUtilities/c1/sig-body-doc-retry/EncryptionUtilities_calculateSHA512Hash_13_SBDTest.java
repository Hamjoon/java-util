package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateSHA512Hash(byte[])}.
 */
public class EncryptionUtilities_calculateSHA512Hash_13_SBDTest {

    @Test
    public void testCalculateSHA512Hash() {
        // Test vector 1: "abc"
        byte[] abcBytes = "abc".getBytes(StandardCharsets.UTF_8);
        String expectedAbcHash = "DDAF35A193617ABACC417349AE20413112E6FA4E89A97EA20A9EEEE64B55D39A"
                               + "2192992A274FC1A836BA3C23A3FEEBBD454D4423643CE80E2A9AC94FA54CA49F";
        String actualAbcHash = EncryptionUtilities.calculateSHA512Hash(abcBytes);
        assertEquals("SHA‑512 hash of \"abc\" does not match expected value", expectedAbcHash, actualAbcHash);

        // Test vector 2: empty byte array
        byte[] emptyBytes = new byte[0];
        String expectedEmptyHash = "CF83E1357EEFB8BDF1542850D66D8007D620E4050B5715DC83F4A921D36CE9CE"
                                  + "47D0D13C5D85F2B0FF8318D2877EEC2F63B931BD47417A81A538327AF927DA3E";
        String actualEmptyHash = EncryptionUtilities.calculateSHA512Hash(emptyBytes);
        assertEquals("SHA‑512 hash of empty array does not match expected value", expectedEmptyHash, actualEmptyHash);
    }
}
