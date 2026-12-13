package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateSHA512Hash(byte[])}.
 */
public class EncryptionUtilities_calculateSHA512Hash_13_SBTest {

    @Test
    public void testCalculateSHA512Hash() {
        // Test vector 1: empty byte array
        byte[] empty = new byte[0];
        String expectedEmpty = "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce"
                             + "47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e";
        String actualEmpty = EncryptionUtilities.calculateSHA512Hash(empty);
        // Normalize case before comparison (the implementation returns uppercase hex)
        assertEquals("SHA‑512 hash of empty array does not match expected value",
                     expectedEmpty.toLowerCase(),
                     actualEmpty.toLowerCase());

        // Test vector 2: the ASCII string "abc"
        byte[] abc = "abc".getBytes(StandardCharsets.UTF_8);
        String expectedAbc = "ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a"
                           + "2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f";
        String actualAbc = EncryptionUtilities.calculateSHA512Hash(abc);
        // Normalize case before comparison
        assertEquals("SHA‑512 hash of \"abc\" does not match expected value",
                     expectedAbc.toLowerCase(),
                     actualAbc.toLowerCase());
    }
}
