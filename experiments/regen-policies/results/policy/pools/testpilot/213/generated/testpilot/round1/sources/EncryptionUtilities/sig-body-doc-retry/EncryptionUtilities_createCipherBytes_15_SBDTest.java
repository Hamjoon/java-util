package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#createCipherBytes(String, int)}.
 */
public class EncryptionUtilities_createCipherBytes_15_SBDTest {

    @Test
    public void testCreateCipherBytes() throws NoSuchAlgorithmException {
        // Arrange
        String password = "password";
        int bitsNeeded = 128; // typical AES‑128 key size
        int bytesNeeded = bitsNeeded / 8;

        // Compute the expected bytes: the first `bytesNeeded` bytes of the MD5 digest of the password.
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        byte[] fullDigest = md5.digest(password.getBytes(StandardCharsets.UTF_8));
        byte[] expectedBytes = new byte[bytesNeeded];
        System.arraycopy(fullDigest, 0, expectedBytes, 0, bytesNeeded);

        // Act
        byte[] actual = EncryptionUtilities.createCipherBytes(password, bitsNeeded);

        // Assert
        assertNotNull("Result should not be null", actual);
        assertEquals("Result length should be bitsNeeded/8", bytesNeeded, actual.length);
        assertArrayEquals("Result bytes should match the first bytes of the MD5 digest",
                expectedBytes, actual);
    }
}
