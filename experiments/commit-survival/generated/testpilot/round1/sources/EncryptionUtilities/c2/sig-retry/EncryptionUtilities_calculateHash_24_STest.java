package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateHash(MessageDigest, byte[])}.
 */
public class EncryptionUtilities_calculateHash_24_STest {

    @Test
    public void testCalculateHash() throws Exception {
        // Known SHA‑256 hash of the UTF‑8 string "hello" (uppercase hex)
        final String expectedHelloHash = "2CF24DBA5FB0A30E26E83B2AC5B9E29E1B161E5C1FA7425E73043362938B9824";

        // Compute hash using the utility method
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String actualHelloHash = EncryptionUtilities.calculateHash(sha256, helloBytes);

        assertEquals("Hash of \"hello\" does not match expected SHA‑256 value",
                expectedHelloHash, actualHelloHash);

        // Verify that the method works for an empty byte array as well (uppercase hex)
        final String expectedEmptyHash = "E3B0C44298FC1C149AFBF4C8996FB92427AE41E4649B934CA495991B7852B855";
        MessageDigest sha256ForEmpty = MessageDigest.getInstance("SHA-256");
        byte[] emptyBytes = new byte[0];
        String actualEmptyHash = EncryptionUtilities.calculateHash(sha256ForEmpty, emptyBytes);

        assertEquals("Hash of empty byte array does not match expected SHA‑256 value",
                expectedEmptyHash, actualEmptyHash);
    }
}
