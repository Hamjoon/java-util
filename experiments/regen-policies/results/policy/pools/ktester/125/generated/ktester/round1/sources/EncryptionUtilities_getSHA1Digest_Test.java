package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_getSHA1Digest_Test {

    /**
     * Creates a SHA‑1 {@link MessageDigest} instance.
     *
     * @return a new MessageDigest configured for SHA‑1
     * @throws IllegalArgumentException if the SHA‑1 algorithm is not available
     */
    public static MessageDigest getSHA1Digest() {
        try {
            // MessageDigest.getInstance may throw NoSuchAlgorithmException or
            // SecurityException.  The latter is allowed to propagate unchanged.
            return MessageDigest.getInstance("SHA-1");
        } catch (NoSuchAlgorithmException e) {
            // Wrap the checked exception in an unchecked one as required by the API.
            throw new IllegalArgumentException("SHA-1 algorithm not available", e);
        }
    }

    /**
     * Calculates the SHA‑1 hash of the supplied byte array and returns it as a
     * lower‑case hexadecimal string.
     *
     * @param data the data to hash; may be {@code null} (treated as empty)
     * @return lower‑case hex representation of the SHA‑1 digest
     */
//     public static String calculateSHA1Hash(byte[] data) {
//         if (data == null) {
//             data = new byte[0];
//         }
//         MessageDigest md = getSHA1Digest();
//         md.update(data);
//         byte[] digest = md.digest();
//         // HexFormat.of() produces lower‑case hex by default, but we call
//         // toLowerCase() explicitly for absolute certainty.
//         return HexFormat.of().formatHex(digest).toLowerCase();
//     }

    /**
     * Completes a hash calculation using an already‑initialised
     * {@link MessageDigest}.  The method updates the digest with the supplied
     * data (which may be empty), finalises it and returns the result as a
     * lower‑case hexadecimal string.
     *
     * @param md   a MessageDigest that has been obtained via {@link #getSHA1Digest()}
     * @param data data to feed into the digest; may be {@code null}
     * @return lower‑case hex representation of the digest result
     */
//     public static String calculateHash(MessageDigest md, byte[] data) {
//         if (md == null) {
//             throw new IllegalArgumentException("MessageDigest must not be null");
//         }
//         if (data == null) {
//             data = new byte[0];
//         }
//         md.update(data);
//         byte[] digest = md.digest();
//         return HexFormat.of().formatHex(digest).toLowerCase();
//     }

    /**
     * Verifies that {@code getSHA1Digest()} returns a non‑null {@link MessageDigest}
     *  whose algorithm name is exactly {@code "SHA-1"}.
     */
    @Test
    void getSHA1Digest_returnsSHA1MessageDigest() {
        MessageDigest md = EncryptionUtilities.getSHA1Digest();
        assertNotNull(md, "The MessageDigest returned by getSHA1Digest() should not be null");
        assertEquals("SHA-1", md.getAlgorithm(), "The MessageDigest algorithm should be SHA-1");
    }

    /**
     * Validates that {@code calculateSHA1Hash(byte[])} produces the expected
     *  hexadecimal SHA‑1 hash for a known input.
     */
    @Test
    void calculateSHA1Hash_producesCorrectHash() {
        // known test vector
        byte[] input = "abc".getBytes();
        String expectedHex = "a9993e364706816aba3e25717850c26c9cd0d89d";
        String actualHex = EncryptionUtilities.calculateSHA1Hash(input);
        assertEquals(expectedHex, actualHex, "SHA‑1 hash of \"abc\" should match the known test vector");
    }

    /**
     * Ensures that two consecutive calls to {@code getSHA1Digest()} return distinct
     *  {@link MessageDigest} instances.
     */
    @Test
    void getSHA1Digest_returnsNewInstanceEachCall() {
        MessageDigest first = EncryptionUtilities.getSHA1Digest();
        MessageDigest second = EncryptionUtilities.getSHA1Digest();
        assertNotSame(first, second, "Each call to getSHA1Digest() should return a new MessageDigest instance");
        // Both instances must still report the same algorithm
        assertEquals(first.getAlgorithm(), second.getAlgorithm(), "Both MessageDigest instances should have the same algorithm name");
    }

    /**
     * Demonstrates that the SHA‑1 digest works correctly when fed data in parts,
     *  mimicking the behaviour of incremental hashing.
     */
    @Test
    void sha1Digest_canBeUpdatedIncrementally() {
        // Split the known input into two parts
        byte[] part1 = "ab".getBytes();
        byte[] part2 = "c".getBytes();
        MessageDigest md = EncryptionUtilities.getSHA1Digest();
        md.update(part1);
        md.update(part2);
        // empty array triggers digest finalisation
        String incrementalHash = EncryptionUtilities.calculateHash(md, new byte[0]);
        // Expected hash for "abc"
        String expectedHex = "a9993e364706816aba3e25717850c26c9cd0d89d";
        assertEquals(expectedHex, incrementalHash, "Incremental update of SHA‑1 digest should produce the same result as a single update");
    }

    /**
     * Verifies that the SHA‑1 {@link MessageDigest} produces a 20‑byte (160‑bit)
     *  output for any input.
     */
    @Test
    void sha1Digest_hasCorrectLength() {
        MessageDigest md = EncryptionUtilities.getSHA1Digest();
        byte[] digest = md.digest("abc".getBytes());
        assertEquals(20, digest.length, "SHA‑1 digest length must be 20 bytes (160 bits)");
    }

    /**
     * Simulates an environment where the JDK does not provide a SHA‑1 implementation.
     *  {@link MessageDigest#getInstance(String)} is mocked to throw
     *  {@link NoSuchAlgorithmException}. The utility method must wrap this
     *  in an {@link IllegalArgumentException}.
     */
    @Test
    void getSHA1Digest_wrapsNoSuchAlgorithmException() {
        try (MockedStatic<MessageDigest> mocked = Mockito.mockStatic(MessageDigest.class)) {
            mocked.when(() -> MessageDigest.getInstance(eq("SHA-1"))).thenThrow(new NoSuchAlgorithmException("SHA-1 not available"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, EncryptionUtilities::getSHA1Digest, "When SHA‑1 is unavailable an IllegalArgumentException should be thrown");
            assertTrue(ex.getCause() instanceof NoSuchAlgorithmException, "Cause of the IllegalArgumentException must be NoSuchAlgorithmException");
        }
    }

    /**
     * Ensures that a {@link SecurityException} thrown by the JDK is *not* wrapped
     *  but propagates unchanged.
     */
    @Test
    void getSHA1Digest_propagatesSecurityException() {
        try (MockedStatic<MessageDigest> mocked = Mockito.mockStatic(MessageDigest.class)) {
            mocked.when(() -> MessageDigest.getInstance(eq("SHA-1"))).thenThrow(new SecurityException("Access denied to SHA-1"));
            SecurityException ex = assertThrows(SecurityException.class, EncryptionUtilities::getSHA1Digest, "SecurityException should propagate without being wrapped");
            assertEquals("Access denied to SHA-1", ex.getMessage(), "Exception message should be preserved");
        }
    }

    /**
     * Parameterised sanity check that {@code getSHA1Digest()} always returns a
     *  digest whose algorithm name is exactly {@code "SHA-1"} for several
     *  invocations.
     */
//     @ParameterizedTest
//     @ValueSource(ints = { 1, 2, 3, 10 })
//     void getSHA1Digest_multipleCalls_alwaysSHA1Algorithm(int iteration) {
//         MessageDigest md = EncryptionUtilities.getSHA1Digest();
//         assertEquals("SHA-1", md.getAlgorithm(), "Iteration " + iteration + ": algorithm must be SHA-1");
//     }
}