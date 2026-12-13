package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.security.MessageDigest;
import java.util.Formatter;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.security.NoSuchAlgorithmException;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_getSHA512Digest_Test {

    /**
     * Helper to convert a byte‑array to a lower‑case hex string.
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
     * Provides test vectors: input bytes and the expected SHA‑512 hex string.
     *
     * <p>All vectors are taken from official SHA‑512 test vectors.</p>
     */
    private static Stream<Arguments> sha512TestVectors() {
        return Stream.of(// Empty input
        Arguments.of(new byte[0], "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce" + "47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e", "empty byte array"), // "The quick brown fox jumps over the lazy dog"
        Arguments.of("The quick brown fox jumps over the lazy dog".getBytes(), "07e547d9586f6a73f73fbac0435ed76951218fb7d0c8d788a309d785436bbb64" + "2e93a252a954f23912547d1e8a3b5ed6e1bfd7097821233fa0538f3db854fee6", "well‑known sentence"), // "abc"
        Arguments.of("abc".getBytes(), "ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a" + "2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f", "\"abc\" string"), // "café" (contains a multi‑byte UTF‑8 character) – expected computed at runtime
        Arguments.of("café".getBytes(), null, "\"café\" with accented character"));
    }

    @Test
    @DisplayName("getSHA512Digest() returns a SHA‑512 MessageDigest")
    void testGetSHA512DigestReturnsCorrectAlgorithm() {
        MessageDigest md = EncryptionUtilities.getSHA512Digest();
        assertNotNull(md, "Digest should not be null");
        assertEquals("SHA-512", md.getAlgorithm(), "Digest algorithm should be SHA-512");
    }

    @Test
    @DisplayName("Digest produced by getSHA512Digest() correctly hashes known data")
    void testDigestProducesCorrectHash() throws NoSuchAlgorithmException {
        // Known SHA‑512 hash of the UTF‑8 string "test"
        final String expected = "ee26b0dd4af7e749aa1a8ee3c10ae9923f618980772e473f8819a5d4940e0db2" + "7ac185f8a0e1d5f84f88bc887fd67b143732c304cc5fa9ad8e6f57f50028a8ff";
        MessageDigest md = EncryptionUtilities.getSHA512Digest();
        byte[] hashBytes = md.digest("test".getBytes());
        String actualHex = toHex(hashBytes);
        assertEquals(expected, actualHex, "SHA‑512 hash of \"test\" should match the known value");
    }

    @Test
    @DisplayName("Multiple calls return independent MessageDigest instances")
    void testMultipleCallsReturnIndependentInstances() {
        MessageDigest md1 = EncryptionUtilities.getSHA512Digest();
        MessageDigest md2 = EncryptionUtilities.getSHA512Digest();
        // The two instances should not be the same object
        assertNotSame(md1, md2, "Each call should return a new MessageDigest instance");
        // Verify they behave independently
        md1.update("a".getBytes());
        md2.update("b".getBytes());
        byte[] hash1 = md1.digest();
        byte[] hash2 = md2.digest();
        assertFalse(java.util.Arrays.equals(hash1, hash2), "Digests of different inputs should differ, confirming independence");
    }

    @ParameterizedTest(name = "SHA‑512 hash of {2}")
    @MethodSource("sha512TestVectors")
    @DisplayName("SHA‑512 hash matches known vectors")
    void testSha512AgainstKnownVectors(byte[] input, String expectedHex, String description) throws NoSuchAlgorithmException {
        MessageDigest md = EncryptionUtilities.getSHA512Digest();
        byte[] actual = md.digest(input);
        String actualHex = toHex(actual);
        if (expectedHex == null) {
            // For the multi‑byte case we compare against a freshly created JDK digest.
            MessageDigest jdk = MessageDigest.getInstance("SHA-512");
            String expected = toHex(jdk.digest(input));
            assertEquals(expected, actualHex, "Hash for \"" + description + "\" must match JDK implementation");
        } else {
            assertEquals(expectedHex, actualHex, "Hash for \"" + description + "\" does not match expected value");
        }
    }

    @Test
    @DisplayName("Digest after reset() yields the same result")
    void testDigestAfterResetProducesIdenticalHash() {
        final String input = "abc";
        final String expected = "ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a" + "2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f";
        MessageDigest md = EncryptionUtilities.getSHA512Digest();
        // First digest
        byte[] first = md.digest(input.getBytes());
        assertEquals(expected, toHex(first), "First hash must match known value");
        // Reset and digest again
        md.reset();
        byte[] second = md.digest(input.getBytes());
        assertEquals(expected, toHex(second), "Hash after reset must be identical to first hash");
    }

    @Test
    @DisplayName("getSHA512Digest() never propagates a checked exception")
    void testNoCheckedExceptionIsThrown() {
        // The method signature does not declare any checked exception.
        // We simply assert that calling it does not throw.
        assertDoesNotThrow(() -> EncryptionUtilities.getSHA512Digest(), "Calling getSHA512Digest() should not throw any exception");
    }
}