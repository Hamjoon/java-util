package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_SUTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Test known SHA‑256 hash for the string "hello"
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        // EncryptionUtilities returns the hash in upper‑case hexadecimal, so the expected value must match that format
        String expectedHelloHash = "2CF24DBA5FB0A30E26E83B2AC5B9E29E1B161E5C1FA7425E73043362938B9824";
        String actualHelloHash = EncryptionUtilities.calculateSHA256Hash(helloBytes);
        assertEquals("SHA‑256 hash of \"hello\" did not match expected value", expectedHelloHash, actualHelloHash);

        // Test SHA‑256 hash for an empty byte array
        byte[] emptyBytes = new byte[0];
        String expectedEmptyHash = "E3B0C44298FC1C149AFBF4C8996FB92427AE41E4649B934CA495991B7852B855";
        String actualEmptyHash = EncryptionUtilities.calculateSHA256Hash(emptyBytes);
        assertEquals("SHA‑256 hash of empty array did not match expected value", expectedEmptyHash, actualEmptyHash);
    }
}
