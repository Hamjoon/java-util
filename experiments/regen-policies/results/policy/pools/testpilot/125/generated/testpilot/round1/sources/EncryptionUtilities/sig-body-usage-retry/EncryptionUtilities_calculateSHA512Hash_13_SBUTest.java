package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA512Hash_13_SBUTest {

    @Test
    public void testCalculateSHA512Hash() {
        // Test SHA‑512 of an empty byte array
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateSHA512Hash(empty);
        assertEquals(
                "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce" +
                "47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e",
                emptyHash.toLowerCase()
        );

        // Test SHA‑512 of a known string
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        String dataHash = EncryptionUtilities.calculateSHA512Hash(data);
        assertEquals(
                "07e547d9586f6a73f73fbac0435ed76951218fb7d0c8d788a309d785436bbb64" +
                "2e93a252a954f23912547d1e8a3b5ed6e1bfd7097821233fa0538f3db854fee6",
                dataHash.toLowerCase()
        );
    }
}
