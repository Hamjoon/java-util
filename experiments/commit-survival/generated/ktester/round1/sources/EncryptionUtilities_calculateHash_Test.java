package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class EncryptionUtilities_calculateHash_Test {

    /**
     * Helper that creates a {@link MessageDigest} for the given algorithm,
     * wrapping the checked exception in an unchecked one for test brevity.
     */
    private static MessageDigest createDigest(String algorithm) {
        try {
            return MessageDigest.getInstance(algorithm);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algorithm not available: " + algorithm, e);
        }
    }

    /**
     * Simple hex encoder that mimics {@code ByteUtilities.encode(...)}.
     * Produces lower‑case hexadecimal characters.
     */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    /**
     * Supplies test data for {@link #calculateHash_validInputs_returnsEncodedDigest}.
     *
     * Each {@link Arguments} consists of:
     *   1. Algorithm name (e.g., "MD5", "SHA-256")
     *   2. Byte array to hash
     *   3. Human‑readable description (used only for test name)
     */
    private static Stream<Arguments> validInputProvider() {
        return Stream.of(// Empty byte array – MD5
        Arguments.of("MD5", new byte[0], "Hash an empty byte array using MD5 (well‑known result)"), // Simple ASCII string – MD5
        Arguments.of("MD5", "abc".getBytes(StandardCharsets.UTF_8), "Hash the string \"abc\" using MD5"), // Simple ASCII string – SHA‑256
        Arguments.of("SHA-256", "abc".getBytes(StandardCharsets.UTF_8), "Hash the string \"abc\" using SHA‑256"), // Classic sentence – SHA‑1
        Arguments.of("SHA-1", "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8), "Hash classic sentence using SHA‑1"), // Classic sentence – SHA‑512
        Arguments.of("SHA-512", "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8), "Hash classic sentence using SHA‑512"), // Single zero byte – MD5
        Arguments.of("MD5", new byte[] { 0 }, "Hash a single zero byte using MD5"), // Numeric ASCII string – MD5
        Arguments.of("MD5", "1234567890".getBytes(StandardCharsets.US_ASCII), "Hash numeric ASCII string using MD5"), // Cyrillic word – SHA‑256
        Arguments.of("SHA-256", "Привет".getBytes(StandardCharsets.UTF_8), "Hash Cyrillic word using SHA‑256"), // 1 KB zero‑filled array – MD5
        Arguments.of("MD5", new byte[1024], "Hash a 1 KB array filled with zeros using MD5"), // Negative‑valued bytes – SHA‑256
        Arguments.of("SHA-256", new byte[] { (byte) 0xFF, (byte) 0xEE, (byte) 0xDD, (byte) 0xCC }, "Hash short array with negative‑valued bytes using SHA‑256"));
    }

    @Test
    void calculateHash_whenBytesAreNull_returnsNull() {
        // Arrange
        MessageDigest md = createDigest("MD5");
        // Act
        String result = EncryptionUtilities.calculateHash(md, null);
        // Assert
        assertNull(result, "calculateHash should return null when the input byte array is null");
    }

    @Test
    void calculateHash_whenBytesAreProvided_returnsEncodedDigest() {
        // Arrange
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        MessageDigest md = createDigest("SHA-256");
        // Compute the expected value using the same steps that the method performs
        md.update(data);
        String expected = ByteUtilities.encode(md.digest());
        // Need a fresh MessageDigest instance for the method under test because the previous
        // instance has already been digested.
        MessageDigest mdForMethod = createDigest("SHA-256");
        // Act
        String actual = EncryptionUtilities.calculateHash(mdForMethod, data);
        // Assert
        assertEquals(expected, actual, "calculateHash should update the MessageDigest with the supplied bytes and return the encoded digest");
    }

    /**
     * Passing a {@code null} MessageDigest must result in a {@link NullPointerException}
     * because the implementation calls {@code d.update(...)} unconditionally.
     */
    @Test
    void calculateHash_whenDigestIsNull_throwsNullPointerException() {
        byte[] data = "test".getBytes(StandardCharsets.UTF_8);
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateHash(null, data), "calculateHash should throw NPE when the MessageDigest argument is null");
    }

    /**
     * Parameterized test that verifies correct hash calculation for a variety of
     * algorithms and input data.
     *
     * The expected value is computed using a fresh MessageDigest instance and the
     * same hex‑encoding logic that {@code EncryptionUtilities.calculateHash(...)} uses.
     */
    @ParameterizedTest(name = "[{index}] algorithm={0}, description={4}")
    @MethodSource("validInputProvider")
    void calculateHash_validInputs_returnsEncodedDigest(String algorithm, byte[] input, String description) {
        // Arrange
        MessageDigest digestForMethod = createDigest(algorithm);
        MessageDigest digestForExpectation = createDigest(algorithm);
        // Compute expected hash using the same steps the method performs
        digestForExpectation.update(input);
        String expected = toHex(digestForExpectation.digest());
        // Act
        String actual = EncryptionUtilities.calculateHash(digestForMethod, input);
        // Assert
        assertEquals(expected, actual, () -> "Hash mismatch for algorithm " + algorithm + " (" + description + ")");
    }

    /**
     * Verifies that calling {@code calculateHash} twice with the same MessageDigest
     * instance produces the same result each time (the digest is reset by {@code digest()}).
     */
    @Test
    void calculateHash_repeatCallWithSameDigest_returnsConsistentResult() {
        // Arrange
        String algorithm = "SHA-256";
        byte[] data = "repeat".getBytes(StandardCharsets.UTF_8);
        MessageDigest md = createDigest(algorithm);
        // Expected value (computed once)
        MessageDigest mdForExpected = createDigest(algorithm);
        mdForExpected.update(data);
        String expected = toHex(mdForExpected.digest());
        // Act – first call
        String first = EncryptionUtilities.calculateHash(md, data);
        // Act – second call (same digest instance)
        String second = EncryptionUtilities.calculateHash(md, data);
        // Assert
        assertEquals(expected, first, "First hash calculation did not match expected value");
        assertEquals(expected, second, "Second hash calculation did not match expected value");
        assertEquals(first, second, "Hashes from consecutive calls should be identical");
    }
}
