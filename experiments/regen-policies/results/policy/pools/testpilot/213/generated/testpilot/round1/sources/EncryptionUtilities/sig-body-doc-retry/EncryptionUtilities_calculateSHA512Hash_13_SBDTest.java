package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA512Hash_13_SBDTest {

    @Test
    public void testCalculateSHA512Hash() {
        // Null input should return null
        assertNull("Hash of null should be null", EncryptionUtilities.calculateSHA512Hash(null));

        // Empty byte array – known SHA‑512 hash
        String expectedEmpty = "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9"
                             + "ce47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e";
        String actualEmpty = EncryptionUtilities.calculateSHA512Hash(new byte[0]);
        assertEquals("Hash of empty array does not match expected value (case‑insensitive)",
                     expectedEmpty.toLowerCase(),
                     actualEmpty != null ? actualEmpty.toLowerCase() : null);

        // Known input "abc" – known SHA‑512 hash
        byte[] abcBytes = "abc".getBytes(StandardCharsets.UTF_8);
        String expectedAbc = "ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a"
                           + "2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f";
        String actualAbc = EncryptionUtilities.calculateSHA512Hash(abcBytes);
        assertEquals("Hash of \"abc\" does not match expected value (case‑insensitive)",
                     expectedAbc.toLowerCase(),
                     actualAbc != null ? actualAbc.toLowerCase() : null);
    }
}
