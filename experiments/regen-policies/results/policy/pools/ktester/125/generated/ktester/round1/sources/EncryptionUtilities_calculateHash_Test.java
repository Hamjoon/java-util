package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_calculateHash_Test {

    /**
     * Supplies test data for {@link #calculateHash_variousAlgorithms}.
     *
     * The expected hash values are generated using a fresh {@link MessageDigest}
     * instance so the test does not depend on hard‑coded constants (except for
     * the well‑known MD5 of an empty array, which is kept as a literal for
     * clarity).
     */
    private static Stream<Arguments> hashProvider() throws NoSuchAlgorithmException {
        return Stream.of(// MD5 hash of "hello"
        Arguments.of("MD5", "hello".getBytes(StandardCharsets.UTF_8), computeHex("MD5", "hello".getBytes(StandardCharsets.UTF_8))), // SHA‑256 hash of "hello"
        Arguments.of("SHA-256", "hello".getBytes(StandardCharsets.UTF_8), computeHex("SHA-256", "hello".getBytes(StandardCharsets.UTF_8))), // MD5 hash of an empty byte array (well‑known constant)
        Arguments.of("MD5", new byte[0], "d41d8cd98f00b204e9800998ecf8427e"), // SHA‑1 hash of "world"
        Arguments.of("SHA-1", "world".getBytes(StandardCharsets.UTF_8), computeHex("SHA-1", "world".getBytes(StandardCharsets.UTF_8))), // SHA‑512 hash of "OpenAI"
        Arguments.of("SHA-512", "OpenAI".getBytes(StandardCharsets.UTF_8), computeHex("SHA-512", "OpenAI".getBytes(StandardCharsets.UTF_8))));
    }

    /**
     * Helper that returns the hexadecimal representation of a digest for the
     * supplied algorithm and data.  It mirrors the logic inside
     * {@link EncryptionUtilities#calculateHash(MessageDigest, byte[])} but uses a
     * separate {@link MessageDigest} instance to avoid mutating the one passed
     * to the method under test.
     */
    private static String computeHex(String algorithm, byte[] data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance(algorithm);
        md.update(data);
        return ByteUtilities.encode(md.digest());
    }

    @Test
    void calculateHash_nullBytes_returnsNull() throws NoSuchAlgorithmException {
        // GIVEN
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        // WHEN
        String result = EncryptionUtilities.calculateHash(md, null);
        // THEN
        assertNull(result, "When the input byte array is null the method should return null");
    }

    @Test
    void calculateHash_validBytes_returnsHexString() throws NoSuchAlgorithmException {
        // GIVEN
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        // Compute the expected hash using the same MessageDigest logic but without the utility method
        MessageDigest mdForExpected = MessageDigest.getInstance("SHA-256");
        mdForExpected.update(data);
        byte[] expectedDigest = mdForExpected.digest();
        String expectedHex = ByteUtilities.encode(expectedDigest);
        // WHEN
        String actualHex = EncryptionUtilities.calculateHash(md, data);
        // THEN
        assertEquals(expectedHex, actualHex, "The calculated hash should match the manually computed hex representation");
    }

    @Test
    void calculateHash_usesMessageDigestUpdateAndDigest() {
        // GIVEN
        byte[] data = "sample".getBytes(StandardCharsets.UTF_8);
        MessageDigest mockDigest = mock(MessageDigest.class);
        byte[] fakeDigest = new byte[] { 0x01, 0x23, 0x45, 0x67 };
        when(mockDigest.digest()).thenReturn(fakeDigest);
        // WHEN
        String result = EncryptionUtilities.calculateHash(mockDigest, data);
        // THEN
        // Verify that the digest was updated with the exact byte array we passed
        verify(mockDigest, times(1)).update(data);
        // Verify that digest() was called to obtain the hash bytes
        verify(mockDigest, times(1)).digest();
        // The result should be the encoding of the fakeDigest returned by the mock
        String expected = ByteUtilities.encode(fakeDigest);
        assertEquals(expected, result, "The method should return the encoding of the bytes produced by MessageDigest.digest()");
    }

    /**
     * Parameterised test that verifies correct hash values for several
     * algorithm / input combinations.
     */
    @ParameterizedTest(name = "{index} => algorithm={0}, input={2}")
    @MethodSource("hashProvider")
    void calculateHash_variousAlgorithms(String algorithm, byte[] input, String expectedHex) throws NoSuchAlgorithmException {
        // GIVEN
        MessageDigest md = MessageDigest.getInstance(algorithm);
        // WHEN
        String actualHex = EncryptionUtilities.calculateHash(md, input);
        // THEN
        assertEquals(expectedHex, actualHex, () -> String.format("Hash for algorithm %s and input \"%s\" does not match expected value", algorithm, new String(input, StandardCharsets.UTF_8)));
    }

    /**
     * Verifies that passing a {@code null} {@link MessageDigest} results in a
     * {@link NullPointerException}.  The method attempts to call {@code update}
     * on the digest, which should trigger the exception.
     */
    @Test
    void calculateHash_nullDigest_throwsNullPointerException() {
        // GIVEN
        byte[] empty = new byte[0];
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateHash(null, empty), "Passing a null MessageDigest should throw NullPointerException");
    }

    /**
     * Ensures that when the byte array argument is {@code null} the method
     * returns {@code null} *and* does not interact with the {@link MessageDigest}
     * at all.
     */
    @Test
    void calculateHash_nullBytes_doesNotInteractWithDigest() throws NoSuchAlgorithmException {
        // GIVEN
        MessageDigest mockDigest = mock(MessageDigest.class);
        // WHEN
        String result = EncryptionUtilities.calculateHash(mockDigest, null);
        // THEN
        assertNull(result, "Result should be null when input bytes are null");
        // Use a type‑specific matcher to avoid the ambiguous overload between
        // update(byte[]) and update(ByteBuffer).
        verify(mockDigest, never()).update(any(byte[].class));
        verify(mockDigest, never()).digest();
    }
}
