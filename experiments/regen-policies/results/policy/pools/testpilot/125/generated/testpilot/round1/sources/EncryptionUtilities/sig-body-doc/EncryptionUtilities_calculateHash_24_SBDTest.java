package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateHash_24_SBDTest {

    @Test
    public void testCalculateHash() throws NoSuchAlgorithmException {
        // ----- Null input should return null -----
        MessageDigest mdForNull = MessageDigest.getInstance("SHA-256");
        assertNull("calculateHash should return null when the byte array is null",
                EncryptionUtilities.calculateHash(mdForNull, null));

        // ----- Non‑null input should produce the correct hex string -----
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Expected hash computed directly with MessageDigest
        MessageDigest mdExpected = MessageDigest.getInstance("SHA-256");
        byte[] expectedDigest = mdExpected.digest(data);
        String expectedHex = ByteUtilities.encode(expectedDigest);

        // Hash produced by the method under test
        MessageDigest mdUnderTest = MessageDigest.getInstance("SHA-256");
        String actualHex = EncryptionUtilities.calculateHash(mdUnderTest, data);

        assertEquals("Hash produced by calculateHash does not match the expected SHA‑256 value",
                expectedHex, actualHex);
    }
}
