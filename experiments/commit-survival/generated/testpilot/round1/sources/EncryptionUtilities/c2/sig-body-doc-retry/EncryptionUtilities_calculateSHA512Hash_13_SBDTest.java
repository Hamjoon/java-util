package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA512Hash_13_SBDTest {

    @Test
    public void testCalculateSHA512Hash() {
        // Test a known non‑empty input
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        String expectedHash = "07e547d9586f6a73f73fbac0435ed769"
                            + "51218fb7d0c8d788a309d785436bbb64"
                            + "2e93a252a954f23912547d1e8a3b5ed6"
                            + "e1bfd7097821233fa0538f3db854fee6";

        String actualHash = EncryptionUtilities.calculateSHA512Hash(data);
        // Normalize case before comparison to avoid failures due to upper‑case output
        assertEquals("SHA‑512 hash of known string should match",
                     expectedHash.toLowerCase(),
                     actualHash.toLowerCase());

        // Test the empty byte array (edge case)
        byte[] empty = new byte[0];
        String expectedEmptyHash = "cf83e1357eefb8bdf1542850d66d8007"
                                 + "d620e4050b5715dc83f4a921d36ce9ce"
                                 + "47d0d13c5d85f2b0ff8318d2877eec2f"
                                 + "63b931bd47417a81a538327af927da3e";

        String actualEmptyHash = EncryptionUtilities.calculateSHA512Hash(empty);
        assertEquals("SHA‑512 hash of empty array should match",
                     expectedEmptyHash.toLowerCase(),
                     actualEmptyHash.toLowerCase());
    }
}
