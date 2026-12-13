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
        String expectedAbcHash = "ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a"
                               + "2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f";
        String actualAbcHash = EncryptionUtilities.calculateSHA512Hash(abcBytes);
        assertEquals("SHA‑512 hash of \"abc\" does not match expected value", expectedAbcHash, actualAbcHash);

        // Test vector 2: empty byte array
        byte[] emptyBytes = new byte[0];
        String expectedEmptyHash = "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce"
                                  + "47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e";
        String actualEmptyHash = EncryptionUtilities.calculateSHA512Hash(emptyBytes);
        assertEquals("SHA‑512 hash of empty array does not match expected value", expectedEmptyHash, actualEmptyHash);
    }
}
