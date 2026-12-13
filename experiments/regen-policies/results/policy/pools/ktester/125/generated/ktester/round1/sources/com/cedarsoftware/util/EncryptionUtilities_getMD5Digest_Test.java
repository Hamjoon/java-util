package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.security.MessageDigest;
import java.util.Formatter;
import java.security.NoSuchAlgorithmException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_getMD5Digest_Test {

    /**
     * Helper method to convert a byte array to a lower‑case hexadecimal string.
     */
    private static String toHexString(byte[] bytes) {
        try (Formatter formatter = new Formatter()) {
            for (byte b : bytes) {
                formatter.format("%02x", b);
            }
            return formatter.toString();
        }
    }

    @Test
    void getMD5Digest_returnsNonNullDigestWithMD5Algorithm() {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        assertNotNull(md, "The MD5 MessageDigest should not be null");
        assertEquals("MD5", md.getAlgorithm(), "The algorithm of the MessageDigest should be MD5");
    }

    @Test
    void getMD5Digest_multipleCallsReturnDistinctInstances() {
        MessageDigest first = EncryptionUtilities.getMD5Digest();
        MessageDigest second = EncryptionUtilities.getMD5Digest();
        assertNotSame(first, second, "Each call should return a new MessageDigest instance");
    }

    @Test
    void getMD5Digest_producesCorrectHashForKnownInput() throws NoSuchAlgorithmException {
        // Known MD5 hash for the UTF‑8 string "OpenAI"
        final String input = "OpenAI";
        // Correct MD5 hash for "OpenAI"
        final String expectedHex = "0523b13262b12c215d8009938f5c14f1";
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        byte[] actualBytes = md.digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        String actualHex = toHexString(actualBytes);
        assertEquals(expectedHex, actualHex, "MD5 hash of \"" + input + "\" should match the expected value");
    }

    /**
     * Verifies that two MessageDigest instances obtained from {@code getMD5Digest()}
     * are independent. Updating the first instance must not affect the second.
     */
    @Test
    void getMD5Digest_instancesAreIndependent() {
        // Arrange
        MessageDigest md1 = EncryptionUtilities.getMD5Digest();
        MessageDigest md2 = EncryptionUtilities.getMD5Digest();
        byte[] data = "independent".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        // Act: update first digest only
        md1.update(data);
        // consumes md1's state
        byte[] hash1 = md1.digest();
        // md2 is still untouched; compute hash directly on the same data
        byte[] hash2 = md2.digest(data);
        // Assert: both hashes must be equal (same algorithm, same input)
        assertEquals(toHexString(hash1), toHexString(hash2), "Both independent MessageDigest instances should produce identical hashes for the same input");
        // Additionally ensure the two objects are not the same reference (already checked elsewhere)
        assertNotSame(md1, md2, "Digest instances must be distinct objects");
    }
}