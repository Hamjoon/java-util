package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_SDTest {

    @Test
    public void testCalculateSHA256Hash() {
        // 1. Normal non‑empty input
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        // Expected SHA‑256 hash of "hello" in upper‑case to match the implementation output
        String expectedHelloHash = "2CF24DBA5FB0A30E26E83B2AC5B9E29E1B161E5C1FA7425E73043362938B9824";
        assertEquals(expectedHelloHash, EncryptionUtilities.calculateSHA256Hash(helloBytes));

        // 2. Empty byte array – SHA‑256 of zero‑length input
        byte[] emptyBytes = new byte[0];
        // Expected SHA‑256 hash of empty input in upper‑case
        String expectedEmptyHash = "E3B0C44298FC1C149AFBF4C8996FB92427AE41E4649B934CA495991B7852B855";
        assertEquals(expectedEmptyHash, EncryptionUtilities.calculateSHA256Hash(emptyBytes));

        // 3. Null input should return null
        assertNull(EncryptionUtilities.calculateSHA256Hash(null));
    }
}
