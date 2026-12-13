package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_SDUTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Known input: "hello"
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        // EncryptionUtilities.calculateSHA256Hash returns the hash in upper‑case hexadecimal
        String expectedHelloHash = "2CF24DBA5FB0A30E26E83B2AC5B9E29E1B161E5C1FA7425E73043362938B9824";
        assertEquals("SHA-256 hash of \"hello\" should match expected value",
                expectedHelloHash,
                EncryptionUtilities.calculateSHA256Hash(helloBytes));

        // Empty byte array
        byte[] emptyBytes = new byte[0];
        String expectedEmptyHash = "E3B0C44298FC1C149AFBF4C8996FB92427AE41E4649B934CA495991B7852B855";
        assertEquals("SHA-256 hash of empty array should match expected value",
                expectedEmptyHash,
                EncryptionUtilities.calculateSHA256Hash(emptyBytes));

        // Null input should return null
        assertNull("SHA-256 hash of null input should be null",
                EncryptionUtilities.calculateSHA256Hash(null));
    }
}
