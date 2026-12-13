package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#createCipherBytes(String, int)}.
 */
public class EncryptionUtilities_createCipherBytes_15_SDTest {

    /**
     * Verifies that the cipher bytes generated from a password are deterministic,
     * have the correct length for the requested key size, and match the expected
     * value produced by the same MD5‑based algorithm that {@code createCipherBytes}
     * uses internally.
     */
    @Test
    public void testCreateCipherBytes() throws NoSuchAlgorithmException {
        // Arrange
        String password = "password123";
        int bitsNeeded = 256;                     // request a 256‑bit (32‑byte) key
        int bytesNeeded = bitsNeeded / 8;

        // Act
        byte[] actual = EncryptionUtilities.createCipherBytes(password, bitsNeeded);

        // Assert length is correct
        assertNotNull("Result must not be null", actual);
        assertEquals("Cipher byte array length must match requested bits", bytesNeeded, actual.length);

        // Assert deterministic: calling again yields the same array contents
        byte[] repeat = EncryptionUtilities.createCipherBytes(password, bitsNeeded);
        assertArrayEquals("Repeated call must produce identical bytes", actual, repeat);

        // Compute the expected value using the same MD5‑based derivation logic
        byte[] expected = deriveKeyWithMd5(password, bytesNeeded);

        // Verify the implementation matches the expected derivation
        assertArrayEquals("Derived key must match MD5‑based expectation", expected, actual);
    }

    /**
     * Replicates the MD5‑based key derivation that {@code EncryptionUtilities.createCipherBytes}
     * uses. The original implementation first hashes the password, then repeatedly hashes
     * the *previous* digest before copying any bytes. Consequently the first bytes of the
     * derived key come from MD5(MD5(password)), not directly from MD5(password).
     *
     * @param password   the password string
     * @param byteLength the required number of bytes
     * @return a byte array containing the derived key
     * @throws NoSuchAlgorithmException if MD5 is not available (should never happen)
     */
    private static byte[] deriveKeyWithMd5(String password, int byteLength) throws NoSuchAlgorithmException {
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        // Initial digest of the password (this value is *not* copied into the result)
        byte[] digest = md5.digest(password.getBytes(StandardCharsets.UTF_8));

        byte[] result = new byte[byteLength];
        int copied = 0;

        // Re‑hash the digest and copy the bytes until we have enough material.
        while (copied < byteLength) {
            // Produce the next digest (MD5 of the previous digest)
            digest = md5.digest(digest);

            int toCopy = Math.min(digest.length, byteLength - copied);
            System.arraycopy(digest, 0, result, copied, toCopy);
            copied += toCopy;
        }
        return result;
    }
}
