package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA512Hash_13_SDUTest {

    @Test
    public void testCalculateSHA512Hash() {
        // 1. Normal input – known SHA‑512 hash for "abc"
        byte[] abcBytes = "abc".getBytes(StandardCharsets.UTF_8);
        String expectedAbcHash = "ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a"
                               + "2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f";
        // Convert the actual hash to lower‑case to make the comparison case‑insensitive
        String actualAbcHash = EncryptionUtilities.calculateSHA512Hash(abcBytes);
        assertNotNull("Hash should not be null for non‑null input", actualAbcHash);
        assertEquals("SHA‑512 hash of \"abc\" should match the known value",
                     expectedAbcHash, actualAbcHash.toLowerCase());

        // 2. Empty array – SHA‑512 of empty string
        byte[] empty = new byte[0];
        String expectedEmptyHash = "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9c"
                                 + "e47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e";
        String actualEmptyHash = EncryptionUtilities.calculateSHA512Hash(empty);
        assertNotNull("Hash should not be null for empty byte array", actualEmptyHash);
        assertEquals("SHA‑512 hash of empty byte array should match the known value",
                     expectedEmptyHash, actualEmptyHash.toLowerCase());

        // 3. Null input – should return null
        assertNull("SHA‑512 hash of null should be null",
                   EncryptionUtilities.calculateSHA512Hash(null));
    }
}
