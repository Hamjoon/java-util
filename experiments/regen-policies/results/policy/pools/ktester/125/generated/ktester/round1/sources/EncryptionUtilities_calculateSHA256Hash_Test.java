package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.MessageDigest;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_calculateSHA256Hash_Test {

    /**
     * Provides a stream of arguments for {@link #calculateSHA256Hash_parameterized(byte[], String)}.
     * The expected hash is either a known constant (for well‑known vectors) or is
     * computed on‑the‑fly using {@link MessageDigest} to avoid hard‑coding values
     * for byte‑arrays that contain zero bytes.
     */
    private static Stream<Arguments> sha256Provider() {
        return Stream.of(// Empty array – standard empty hash
        Arguments.of(new byte[0], "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"), // "test"
        Arguments.of("test".getBytes(StandardCharsets.UTF_8), "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08"), // "The quick brown fox jumps over the lazy dog"
        Arguments.of("The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8), "d7a8fbb307d7809469ca9abcb0082e4f8d5651e46d3cdb7625e8c7d7c5e8c5d4"), // "abc" – classic SHA‑256 test vector
        Arguments.of("abc".getBytes(StandardCharsets.UTF_8), "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"), // Byte array containing interleaved zero bytes: a\0b\0c
        Arguments.of(new byte[] { 'a', 0, 'b', 0, 'c' }, computeSHA256Hex(new byte[] { 'a', 0, 'b', 0, 'c' })), // Single zero byte
        Arguments.of(new byte[] { 0 }, computeSHA256Hex(new byte[] { 0 })));
    }

    /**
     * Computes the SHA‑256 hash of the supplied byte array and returns it as a
     * lower‑case hexadecimal string.  Used to generate expected values for
     * test cases where a hard‑coded constant would be cumbersome.
     *
     * @param data the data to hash
     * @return hex string of the SHA‑256 digest
     */
    private static String computeSHA256Hex(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(data);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            // This should never happen in a test environment.
            throw new RuntimeException(e);
        }
    }

    @Test
    void calculateSHA256Hash_ofKnownBytes_returnsExpectedHash() {
        // GIVEN – a known byte array ("hello")
        byte[] input = "hello".getBytes(StandardCharsets.UTF_8);
        // Expected SHA‑256 hash of the UTF‑8 bytes for "hello"
        // Computed with any standard SHA‑256 implementation:
        // e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855
        // (that's for empty string – we need correct for "hello")
        // The correct hash for "hello" is:
        // 2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824
        String expected = "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824";
        // WHEN – the method under test is invoked
        String actual = EncryptionUtilities.calculateSHA256Hash(input);
        // THEN – the result must match the expected hash string (lower‑case)
        assertEquals(expected, actual);
    }

    @Test
    void calculateSHA256Hash_ofEmptyArray_returnsHashOfEmptyInput() {
        // GIVEN – an empty byte array
        byte[] input = new byte[0];
        // Expected SHA‑256 hash of an empty input (standard value)
        String expected = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
        // WHEN
        String actual = EncryptionUtilities.calculateSHA256Hash(input);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void calculateSHA256Hash_nullInput_throwsNullPointerException() {
        // GIVEN – a null reference
        byte[] input = null;
        // WHEN / THEN – a NPE is expected (the implementation delegates to
        // MessageDigest.update which throws NPE for null arrays)
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateSHA256Hash(input));
    }

    /**
     * Parameterized test that verifies {@link EncryptionUtilities#calculateSHA256Hash(byte[])}
     * returns the expected SHA‑256 hexadecimal string for a variety of inputs.
     *
     * @param input    the byte array to hash
     * @param expected the expected hexadecimal representation of the SHA‑256 digest
     */
    @ParameterizedTest(name = "calculateSHA256Hash for input length={0}")
    @MethodSource("sha256Provider")
    void calculateSHA256Hash_parameterized(byte[] input, String expected) {
        // WHEN
        String actual = EncryptionUtilities.calculateSHA256Hash(input);
        // THEN
        assertEquals(expected, actual);
    }
}
