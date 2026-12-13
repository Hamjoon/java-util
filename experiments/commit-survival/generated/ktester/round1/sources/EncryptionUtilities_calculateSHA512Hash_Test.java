package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_calculateSHA512Hash_Test {

    /**
     * Helper that computes the SHA‑512 hash using the JDK directly.
     */
    private static String computeSHA512(byte[] input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] digest = md.digest(input);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new AssertionError("SHA-512 algorithm not available", e);
        }
    }

    /**
     * Generates a byte array filled with the given character repeated {@code count} times.
     */
    private static byte[] generateRepeatedArray(char ch, int count) {
        byte[] arr = new byte[count];
        byte b = (byte) ch;
        for (int i = 0; i < count; i++) {
            arr[i] = b;
        }
        return arr;
    }

    /**
     * Supplies the data for {@link #calculateSHA512Hash_variousInputs}.
     * The third argument (expectedHash) is {@code null} for most cases so that the
     * reference implementation is used; this avoids hard‑coding long hex strings.
     */
    private static Stream<Arguments> provideCalculateSHA512HashCases() {
        return Stream.of(Arguments.of("Well‑known sentence (RFC‑4634)", "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8), null), Arguments.of("Empty byte array", new byte[0], null), Arguments.of("Single character 'a'", "a".getBytes(StandardCharsets.UTF_8), null), Arguments.of("String \"abc\"", "abc".getBytes(StandardCharsets.UTF_8), null), Arguments.of("Japanese Unicode \"こんにちは\"", "こんにちは".getBytes(StandardCharsets.UTF_8), null), Arguments.of("Mixed byte values [0,255,127,128,1,2,3,4,5,6]", new byte[] { 0, (byte) 255, 127, (byte) 128, 1, 2, 3, 4, 5, 6 }, null), Arguments.of("One million 'a' characters", generateRepeatedArray('a', 1_000_000), null));
    }

    @Test
    void calculateSHA512Hash_knownVector() {
        // "abc" is a well‑known test vector for SHA‑512
        byte[] input = "abc".getBytes(StandardCharsets.UTF_8);
        String expected = computeSHA512(input);
        String actual = EncryptionUtilities.calculateSHA512Hash(input);
        assertEquals(expected, actual, "SHA‑512 hash of \"abc\" should match the JDK implementation");
    }

    @Test
    void calculateSHA512Hash_emptyArray() {
        byte[] input = new byte[0];
        String expected = computeSHA512(input);
        String actual = EncryptionUtilities.calculateSHA512Hash(input);
        assertEquals(expected, actual, "SHA‑512 hash of an empty byte array should match the JDK implementation");
    }

    @Test
    void calculateSHA512Hash_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateSHA512Hash(null), "Passing null should result in a NullPointerException");
    }

    /**
     * Parameterized test that runs a collection of typical and additional inputs.
     * The expected hash is computed on‑the‑fly using the JDK implementation,
     * guaranteeing that the test stays in sync with the reference algorithm.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideCalculateSHA512HashCases")
    void calculateSHA512Hash_variousInputs(String description, byte[] input, String expectedHash) {
        // If the JSON supplied an explicit expected hash we honour it,
        // otherwise we compute the reference value.
        String expected = expectedHash != null ? expectedHash : computeSHA512(input);
        String actual = EncryptionUtilities.calculateSHA512Hash(input);
        assertEquals(expected, actual, () -> "SHA‑512 hash mismatch for case: " + description);
    }

    /**
     * Simulates the situation where the underlying {@code calculateHash} method fails
     * (e.g., the SHA‑512 algorithm cannot be obtained). The static method is mocked
     * to throw a {@link RuntimeException}, and we assert that the exception propagates.
     */
    @Test
    void calculateSHA512Hash_underlyingDigestUnavailable_propagatesRuntimeException() {
        try (MockedStatic<EncryptionUtilities> mocked = Mockito.mockStatic(EncryptionUtilities.class, Mockito.CALLS_REAL_METHODS)) {
            // Force calculateHash to throw a RuntimeException.
            mocked.when(() -> EncryptionUtilities.calculateHash(any(MessageDigest.class), any())).thenThrow(new RuntimeException("Digest unavailable"));
            RuntimeException ex = assertThrows(RuntimeException.class, () -> EncryptionUtilities.calculateSHA512Hash(new byte[] { 0 }), "When the underlying digest cannot be created a RuntimeException should be thrown");
            assertTrue(ex.getMessage().contains("Digest unavailable"));
        }
    }

    /**
     * Simulates an {@link OutOfMemoryError} during hash calculation. The static
     * {@code calculateHash} method is mocked to throw the error, and we verify that
     * it propagates unchanged.
     */
    @Test
    void calculateSHA512Hash_outOfMemoryError_propagates() {
        try (MockedStatic<EncryptionUtilities> mocked = Mockito.mockStatic(EncryptionUtilities.class, Mockito.CALLS_REAL_METHODS)) {
            mocked.when(() -> EncryptionUtilities.calculateHash(any(MessageDigest.class), any())).thenThrow(new OutOfMemoryError("Simulated OOM"));
            OutOfMemoryError err = assertThrows(OutOfMemoryError.class, () -> EncryptionUtilities.calculateSHA512Hash(new byte[] { 1, 2, 3 }), "OutOfMemoryError should propagate from the hashing routine");
            assertTrue(err.getMessage().contains("Simulated OOM"));
        }
    }
}
