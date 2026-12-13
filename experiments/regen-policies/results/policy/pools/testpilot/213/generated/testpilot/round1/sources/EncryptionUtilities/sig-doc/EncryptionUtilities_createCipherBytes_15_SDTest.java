package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Tests for {@link EncryptionUtilities#createCipherBytes(String, int)}.
 */
public class EncryptionUtilities_createCipherBytes_15_SDTest {

    @Test
    public void testCreateCipherBytes() throws Exception {
        // Arrange
        String password = "mySecretPassword";
        int bitsNeeded = 128;                     // 128‑bit AES key → 16 bytes
        int expectedLength = bitsNeeded / 8;

        // Compute the expected key using the same algorithm described in the Javadoc:
        // MD5 of the UTF‑8 bytes of the password, then truncated to the required length.
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        byte[] fullDigest = md5.digest(password.getBytes(StandardCharsets.UTF_8));
        byte[] expected = new byte[expectedLength];
        System.arraycopy(fullDigest, 0, expected, 0, expectedLength);

        // Act
        byte[] actual = EncryptionUtilities.createCipherBytes(password, bitsNeeded);

        // Assert
        assertNotNull("Returned key must not be null", actual);
        assertEquals("Key length must match bitsNeeded/8", expectedLength, actual.length);
        assertArrayEquals("Derived key must match MD5‑based expectation", expected, actual);
    }
}
