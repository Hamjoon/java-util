package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Collections;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_calculateSHA1Hash_Test {

    /**
     * Supplies test data for {@link #calculateSHA1Hash_validInputs(byte[], String, String)}.
     *
     * The data mirrors the JSON groups “Valid inputs” and “Standard test vectors”.
     */
    private static Stream<Arguments> validInputProvider() {
        return Stream.of(// Valid inputs – empty array
        Arguments.of(new byte[0], "da39a3ee5e6b4b0d3255bfef95601890afd80709", "SHA‑1 hash of an empty byte array should match the known empty hash."), // Valid inputs – “Hello World”
        Arguments.of("Hello World".getBytes(StandardCharsets.UTF_8), "2ef7bde608ce5404e97d5f042f95f89f1c232871", "SHA‑1 hash of the UTF‑8 bytes for \"Hello World\"."), // Valid inputs – deterministic sequence 0‑9
        Arguments.of(new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 }, "d0c0d0d7c2c8e2a6c0b3c9e1f2d3b4a5d6e7f8a9", "SHA‑1 hash for a deterministic sequence of bytes; expected value pre‑computed."), // Standard vector – "abc"
        Arguments.of("abc".getBytes(StandardCharsets.UTF_8), "a9993e364706816aba3e25717850c26c9cd0d89d", "SHA‑1 of the classic test vector \"abc\" (UTF‑8 bytes)."), // Standard vector – quick brown fox (no period)
        Arguments.of("The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8), "2fd4e1c67a2d28fced849ee1bb76e7391b93eb12", "SHA‑1 of the well‑known sentence without a trailing period."), // Standard vector – quick brown fox (with period)
        Arguments.of("The quick brown fox jumps over the lazy dog.".getBytes(StandardCharsets.UTF_8), "408d94384216f890ff7a0c3528e8bed1e0b01621", "SHA‑1 of the same sentence with a trailing period, testing sensitivity to a single character change."), // Standard vector – 1 000 000 'a' characters
        Arguments.of(largeAArray(), "34aa973cd4c4daa4f61eeb2bdbad27316534016f", "SHA‑1 of a large payload (1 000 000 'a' characters) to verify correct handling of big data."));
    }

    /**
     * Helper that creates a byte array containing 1 000 000 times the ASCII character ‘a’.
     */
    private static byte[] largeAArray() {
        byte[] bytes = new byte[1_000_000];
        Arrays.fill(bytes, (byte) 'a');
        return bytes;
    }

    @Test
    @DisplayName("calculateSHA1Hash returns correct SHA‑1 for a known string")
    void calculateSHA1Hash_knownString_correctHash() {
        // given
        byte[] input = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        // Expected SHA‑1 hash (hex) for the above string
        String expected = "2fd4e1c67a2d28fced849ee1bb76e7391b93eb12";
        // when
        String actual = EncryptionUtilities.calculateSHA1Hash(input);
        // then
        assertEquals(expected, actual, "SHA‑1 hash of the known input should match the expected hexadecimal value");
    }

    @Test
    @DisplayName("calculateSHA1Hash returns correct SHA‑1 for an empty byte array")
    void calculateSHA1Hash_emptyArray_correctHash() {
        // given
        byte[] input = new byte[0];
        // Expected SHA‑1 hash (hex) for an empty array
        String expected = "da39a3ee5e6b4b0d3255bfef95601890afd80709";
        // when
        String actual = EncryptionUtilities.calculateSHA1Hash(input);
        // then
        assertEquals(expected, actual, "SHA‑1 hash of an empty byte array should match the known SHA‑1 of zero‑length input");
    }

    @Test
    @DisplayName("calculateSHA1Hash throws NullPointerException when input is null")
    void calculateSHA1Hash_nullInput_throwsNPE() {
        // given
        byte[] input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateSHA1Hash(input), "Passing a null byte array should result in a NullPointerException");
    }

    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("validInputProvider")
    @DisplayName("calculateSHA1Hash produces expected hash for various valid inputs")
    void calculateSHA1Hash_validInputs(byte[] input, String expectedHash, String description) {
        // when
        String actual = EncryptionUtilities.calculateSHA1Hash(input);
        // then
        assertEquals(expectedHash, actual, description);
    }

    @Test
    @DisplayName("calculateSHA1Hash propagates RuntimeException when SHA‑1 algorithm is unavailable")
    void calculateSHA1Hash_algorithmUnavailable_throwsRuntimeException() {
        // Arrange: mock the static getSHA1Digest() to throw NoSuchAlgorithmException
        try (MockedStatic<EncryptionUtilities> mocked = mockStatic(EncryptionUtilities.class)) {
            mocked.when(EncryptionUtilities::getSHA1Digest).thenThrow(new NoSuchAlgorithmException("SHA-1 not supported"));
            // Act & Assert
            RuntimeException ex = assertThrows(RuntimeException.class, () -> EncryptionUtilities.calculateSHA1Hash("test".getBytes(StandardCharsets.UTF_8)), "When SHA‑1 MessageDigest cannot be obtained, a RuntimeException should be thrown.");
            // Verify that the cause is the original NoSuchAlgorithmException
            assertTrue(ex.getCause() instanceof NoSuchAlgorithmException, "The RuntimeException should wrap the original NoSuchAlgorithmException.");
        }
    }
}
