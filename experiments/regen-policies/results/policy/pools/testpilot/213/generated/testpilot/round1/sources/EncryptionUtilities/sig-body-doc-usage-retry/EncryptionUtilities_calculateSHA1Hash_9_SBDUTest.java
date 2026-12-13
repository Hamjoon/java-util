package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA1Hash_9_SBDUTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Test a known input produces the expected SHA‑1 hash (uppercase, as returned by the utility)
        byte[] data = "hello".getBytes(StandardCharsets.UTF_8);
        String expected = "AAF4C61DDCC5E8A2DABEDE0F3B482CD9AEA9434D";
        String actual = EncryptionUtilities.calculateSHA1Hash(data);
        assertEquals("SHA-1 hash should match the known value for \"hello\"", expected, actual);

        // Test that a null input returns null
        assertNull("SHA-1 hash of null should be null", EncryptionUtilities.calculateSHA1Hash(null));
    }
}
