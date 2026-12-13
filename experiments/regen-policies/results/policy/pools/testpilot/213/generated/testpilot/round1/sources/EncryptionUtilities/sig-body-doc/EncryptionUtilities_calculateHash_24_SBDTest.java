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
        // Prepare a MessageDigest instance (SHA‑256) and test data
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Expected hash computed with a fresh MessageDigest instance
        MessageDigest mdForExpected = MessageDigest.getInstance("SHA-256");
        mdForExpected.update(data);
        String expected = com.cedarsoftware.util.ByteUtilities.encode(mdForExpected.digest());

        // Actual result from the utility method
        String actual = EncryptionUtilities.calculateHash(md, data);
        assertEquals("Hash should match the expected SHA‑256 value", expected, actual);

        // Verify that a null input returns null (the same MessageDigest can be reused)
        assertNull("Null input should produce null output", EncryptionUtilities.calculateHash(md, null));
    }
}
