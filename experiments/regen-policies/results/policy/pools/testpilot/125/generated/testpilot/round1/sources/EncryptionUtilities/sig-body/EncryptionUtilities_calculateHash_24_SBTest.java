package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateHash_24_SBTest {

    @Test
    public void testCalculateHash() throws Exception {
        // Test null input returns null
        MessageDigest mdNull = MessageDigest.getInstance("SHA-256");
        assertNull(EncryptionUtilities.calculateHash(mdNull, null));

        // Test non‑null input produces the correct hex string
        byte[] data = "test".getBytes(StandardCharsets.UTF_8);

        // Expected value using a fresh MessageDigest instance
        MessageDigest mdExpected = MessageDigest.getInstance("SHA-256");
        String expected = ByteUtilities.encode(mdExpected.digest(data));

        // Actual value from the method under test
        MessageDigest mdActual = MessageDigest.getInstance("SHA-256");
        String actual = EncryptionUtilities.calculateHash(mdActual, data);

        assertEquals("Hash value should match the expected SHA‑256 hex string", expected, actual);
    }
}
