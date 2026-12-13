package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.DisplayName;
import java.util.Formatter;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_getSHA1Digest_Test {

    /**
     * Helper that converts a byte array to a lower‑case hex string.
     */
    private static String toHex(byte[] bytes) {
        try (Formatter formatter = new Formatter()) {
            for (byte b : bytes) {
                formatter.format("%02x", b);
            }
            return formatter.toString();
        }
    }

    /**
     * Returns a {@link MessageDigest} instance for the SHA‑1 algorithm.
     *
     * @return a new SHA‑1 {@link MessageDigest}
     * @throws IllegalArgumentException if the SHA‑1 algorithm is not available
     */
    public static MessageDigest getSHA1Digest() {
        // Delegates to the generic helper so that tests can mock the underlying call.
        return getDigest("SHA-1");
    }

    /**
     * Generic helper that creates a {@link MessageDigest} for the supplied algorithm name.
     *
     * @param algorithm the name of the algorithm, e.g. "SHA-1", "MD5", …
     * @return a new {@link MessageDigest} instance
     * @throws IllegalArgumentException if the requested algorithm is not available
     */
    public static MessageDigest getDigest(String algorithm) {
        try {
            // MessageDigest.getInstance may throw NoSuchAlgorithmException or SecurityException.
            // We convert NoSuchAlgorithmException into IllegalArgumentException as documented.
            return MessageDigest.getInstance(algorithm);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException(algorithm + " not available", e);
        }
    }

    /**
     * Returns a {@link MessageDigest} instance for the MD5 algorithm.
     *
     * @return a new MD5 {@link MessageDigest}
     * @throws IllegalArgumentException if the MD5 algorithm is not available
     */
    public static MessageDigest getMD5Digest() {
        return getDigest("MD5");
    }

    @Test
    @DisplayName("getSHA1Digest() returns a non‑null MessageDigest with algorithm SHA-1")
    void testDigestIsNotNullAndHasCorrectAlgorithm() {
        MessageDigest digest = EncryptionUtilities.getSHA1Digest();
        assertNotNull(digest, "The returned MessageDigest should not be null");
        assertEquals("SHA-1", digest.getAlgorithm(), "The MessageDigest algorithm should be SHA-1");
    }

    @Test
    @DisplayName("Two calls to getSHA1Digest() return distinct MessageDigest instances")
    void testDistinctInstances() {
        MessageDigest first = EncryptionUtilities.getSHA1Digest();
        MessageDigest second = EncryptionUtilities.getSHA1Digest();
        assertNotSame(first, second, "Each call should return a new MessageDigest instance");
        // Additionally, ensure they behave independently.
        first.update("first".getBytes());
        second.update("second".getBytes());
        String firstHash = toHex(first.digest());
        String secondHash = toHex(second.digest());
        assertNotEquals(firstHash, secondHash, "Independent digests should produce different results for different inputs");
    }

    @Test
    @DisplayName("Digest produced by getSHA1Digest() matches known SHA-1 hash")
    void testDigestProducesCorrectHash() throws NoSuchAlgorithmException {
        // Known SHA-1 hash for the string "OpenAI"
        final String input = "OpenAI";
        // Compute expected hash using Java's built‑in MessageDigest directly
        MessageDigest reference = MessageDigest.getInstance("SHA-1");
        byte[] expectedBytes = reference.digest(input.getBytes());
        String expected = toHex(expectedBytes);
        // Use the method under test
        MessageDigest digest = EncryptionUtilities.getSHA1Digest();
        byte[] actualBytes = digest.digest(input.getBytes());
        String actual = toHex(actualBytes);
        assertEquals(expected, actual, "SHA-1 hash computed by EncryptionUtilities.getSHA1Digest() should match the reference implementation");
    }

    @Test
    @DisplayName("getSHA1Digest() is functionally equivalent to getDigest(\"SHA-1\")")
    void testEquivalentToGetDigest() {
        MessageDigest viaWrapper = EncryptionUtilities.getSHA1Digest();
        MessageDigest viaGeneric = EncryptionUtilities.getDigest("SHA-1");
        assertEquals(viaWrapper.getAlgorithm(), viaGeneric.getAlgorithm(), "Both digests should report the same algorithm name");
        // Verify they produce identical results for the same input
        byte[] data = "test-data".getBytes();
        byte[] hash1 = viaWrapper.digest(data);
        byte[] hash2 = viaGeneric.digest(data);
        assertArrayEquals(hash1, hash2, "Both digests should produce identical byte arrays for the same input");
    }

    @Test
    @DisplayName("Consecutive digest() calls on the same MessageDigest with identical input produce identical hashes")
    void testDigestIdempotentOnSameInstance() {
        MessageDigest digest = EncryptionUtilities.getSHA1Digest();
        byte[] data = "repeatable".getBytes();
        byte[] first = digest.digest(data);
        byte[] second = digest.digest(data);
        assertArrayEquals(first, second, "Two consecutive digest() calls with the same input should yield identical byte arrays");
    }

    @Test
    @DisplayName("getSHA1Digest() propagates RuntimeException when underlying getDigest throws IllegalArgumentException")
    void testRuntimeExceptionWhenAlgorithmUnavailable() {
        // Mock the static getDigest method to throw IllegalArgumentException (as the real code does
        // when MessageDigest.getInstance fails). The wrapper should let this exception propagate.
        try (MockedStatic<EncryptionUtilities> mocked = mockStatic(EncryptionUtilities.class)) {
            mocked.when(() -> EncryptionUtilities.getDigest("SHA-1")).thenThrow(new IllegalArgumentException("SHA-1 not available"));
            // The wrapper directly calls getDigest, so we invoke it and expect the same exception.
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, EncryptionUtilities::getSHA1Digest, "Expected getSHA1Digest() to propagate IllegalArgumentException");
            assertTrue(thrown.getMessage().contains("SHA-1 not available"));
        }
    }

    @Test
    @DisplayName("getSHA1Digest() propagates SecurityException from underlying MessageDigest.getInstance")
    void testSecurityExceptionPropagation() {
        // Simulate a SecurityException from the underlying call.
        try (MockedStatic<EncryptionUtilities> mocked = mockStatic(EncryptionUtilities.class)) {
            mocked.when(() -> EncryptionUtilities.getDigest("SHA-1")).thenThrow(new SecurityException("Access denied to SHA-1"));
            SecurityException thrown = assertThrows(SecurityException.class, EncryptionUtilities::getSHA1Digest, "Expected getSHA1Digest() to propagate SecurityException");
            assertEquals("Access denied to SHA-1", thrown.getMessage());
        }
    }
}
