package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateSHA256Hash(byte[])}.
 */
public class EncryptionUtilities_calculateSHA256Hash_11_SBDTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Test empty byte array – known SHA‑256 hash of an empty string
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateSHA256Hash(empty);
        assertEquals("E3B0C44298FC1C149AFBF4C8996FB92427AE41E4649B934CA495991B7852B855",
                     emptyHash);

        // Test a simple non‑empty input ("abc")
        byte[] abc = "abc".getBytes(StandardCharsets.UTF_8);
        String abcHash = EncryptionUtilities.calculateSHA256Hash(abc);
        assertEquals("BA7816BF8F01CFEA414140DE5DAE2223B00361A396177A9CB410FF61F20015AD",
                     abcHash);
    }
}
