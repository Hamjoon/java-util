package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA1Hash_9_STest {

    @Test
    public void testCalculateSHA1Hash() {
        // Test SHA‑1 of an empty byte array
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateSHA1Hash(empty);
        // Expected hash in uppercase to match the implementation's output
        assertEquals("DA39A3EE5E6B4B0D3255BFEF95601890AFD80709", emptyHash);

        // Test SHA‑1 of the string "abc"
        byte[] abc = "abc".getBytes(StandardCharsets.UTF_8);
        String abcHash = EncryptionUtilities.calculateSHA1Hash(abc);
        // Expected hash in uppercase to match the implementation's output
        assertEquals("A9993E364706816ABA3E25717850C26C9CD0D89D", abcHash);
    }
}
