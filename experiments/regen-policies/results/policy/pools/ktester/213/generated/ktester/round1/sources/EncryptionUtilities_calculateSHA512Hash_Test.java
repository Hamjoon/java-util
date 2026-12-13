package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_calculateSHA512Hash_Test {

    /**
     * Computes the SHA‑512 hash of the supplied byte array using the JDK
     * {@link MessageDigest}.  The result is returned as a lower‑case hex string.
     */
    private static String computeReferenceSHA512(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] digest = md.digest(data);
            return bytesToHex(digest);
        } catch (NoSuchAlgorithmException e) {
            // SHA‑512 is guaranteed to be present in any compliant JDK.
            throw new AssertionError("SHA‑512 algorithm not available", e);
        }
    }

    /**
     * Converts a byte array to a lower‑case hexadecimal string.
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Provides test arguments:
     * <ul>
     *   <li>description – a readable name for the test case</li>
     *   <li>input – the byte array to hash (may be {@code null})</li>
     *   <li>expected – the reference SHA‑512 hex string, or {@code null}
     *                  when the method is expected to return {@code null}</li>
     * </ul>
     */
    private static Stream<Arguments> sha512TestCases() {
        // Empty array – well‑known hash.
        byte[] empty = new byte[0];
        String emptyHash = "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce" + "47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e";
        // “abc” – official test vector.
        byte[] abc = "abc".getBytes(StandardCharsets.UTF_8);
        String abcHash = computeReferenceSHA512(abc);
        // Pangram – official test vector.
        byte[] pangram = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        String pangramHash = "07e547d9586f6a73f73fbac0435ed76951218fb7d0c8d788a309d785436bbb64" + "2e93a252a954f23912547d1e8a3b5ed6e1bfd7097821233fa0538f3db854fee6";
        // Single‑byte 0x00.
        byte[] singleZero = new byte[] { 0x00 };
        // Single‑byte 0xFF.
        byte[] singleFF = new byte[] { (byte) 0xFF };
        // Ten‑byte pattern 0x01,0x00,… (01 00 01 00 …).
        byte[] pattern10 = new byte[10];
        for (int i = 0; i < pattern10.length; i++) {
            pattern10[i] = (byte) ((i % 2 == 0) ? 0x01 : 0x00);
        }
        // Unicode string “你好”.
        byte[] unicode = "你好".getBytes(StandardCharsets.UTF_8);
        // 1 MiB of zeroes – we only assert length and non‑nullness.
        byte[] oneMiBZeroes = new byte[1024 * 1024];
        return Stream.of(arguments("Empty array → known SHA‑512", empty, emptyHash), arguments("String \"abc\" → known SHA‑512", abc, abcHash), arguments("Pangram → known SHA‑512", pangram, pangramHash), arguments("null input → null result", null, null), arguments("Single byte 0x00 → 128‑char hex", singleZero, computeReferenceSHA512(singleZero)), arguments("Single byte 0xFF → 128‑char hex", singleFF, computeReferenceSHA512(singleFF)), arguments("Pattern 01 00 … (10 bytes) → 128‑char hex", pattern10, computeReferenceSHA512(pattern10)), arguments("Unicode \"你好\" → 128‑char hex", unicode, computeReferenceSHA512(unicode)), arguments("1 MiB of zeroes → 128‑char hex (size check only)", oneMiBZeroes, computeReferenceSHA512(oneMiBZeroes)));
    }

    /**
     * Verify that hashing an empty byte array returns the well‑known SHA‑512
     * digest for the empty input.
     */
    @Test
    void calculateSHA512Hash_EmptyArray_ReturnsExpectedHash() {
        // given
        byte[] empty = new byte[0];
        String expected = "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce" + "47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e";
        // when
        String actual = EncryptionUtilities.calculateSHA512Hash(empty);
        // then
        assertEquals(expected, actual);
    }

    /**
     * Verify that hashing a known string produces the correct SHA‑512 digest.
     */
    @Test
    void calculateSHA512Hash_KnownString_ReturnsExpectedHash() {
        // given
        byte[] data = "abc".getBytes(StandardCharsets.UTF_8);
        String expected = computeReferenceSHA512(data);
        // when
        String actual = EncryptionUtilities.calculateSHA512Hash(data);
        // then
        assertEquals(expected, actual);
    }

    /**
     * Verify that hashing a larger byte array (e.g., 1 KB of repeated pattern)
     * produces a deterministic result.
     */
    @Test
    void calculateSHA512Hash_LargeArray_IsDeterministic() {
        // given
        byte[] data = new byte[1024];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 256);
        }
        // when
        String firstHash = EncryptionUtilities.calculateSHA512Hash(data);
        String secondHash = EncryptionUtilities.calculateSHA512Hash(data);
        // then
        assertNotNull(firstHash);
        assertEquals(firstHash, secondHash, "SHA‑512 hash must be deterministic for identical input");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("sha512TestCases")
    void calculateSHA512Hash_VariousInputs(String description, byte[] input, String expected) {
        // when
        String actual = EncryptionUtilities.calculateSHA512Hash(input);
        // then
        if (expected == null) {
            assertNull(actual, "Expected null result for null input");
        } else {
            assertNotNull(actual, "Result should never be null for non‑null input");
            assertEquals(expected, actual, "Hash mismatch for case: " + description);
            // All SHA‑512 hex strings must be exactly 128 characters long.
            assertEquals(128, actual.length(), "SHA‑512 hex string must be 128 characters long");
        }
    }

    /**
     * Verifies that the method returns a deterministic value for the same
     * byte array (re‑hashing does not change the result).
     */
    @Test
    void calculateSHA512Hash_DeterministicResult() {
        byte[] data = new byte[1024];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i & 0xFF);
        }
        String first = EncryptionUtilities.calculateSHA512Hash(data);
        String second = EncryptionUtilities.calculateSHA512Hash(data);
        assertNotNull(first);
        assertEquals(first, second, "SHA‑512 hash must be deterministic for identical input");
    }

    /**
     * Ensures that the returned hash string is immutable – mutating the original
     * array after the call must not affect the previously obtained hash.
     */
    @Test
    void calculateSHA512Hash_ResultImmutability() {
        byte[] mutable = "mutable".getBytes(StandardCharsets.UTF_8);
        String hashBefore = EncryptionUtilities.calculateSHA512Hash(mutable);
        // Mutate the original array.
        for (int i = 0; i < mutable.length; i++) {
            mutable[i] = (byte) ~mutable[i];
        }
        // The previously obtained hash must stay the same.
        assertEquals(hashBefore, EncryptionUtilities.calculateSHA512Hash("mutable".getBytes(StandardCharsets.UTF_8)), "Hash should be based on the data at the time of the call, not on later mutations");
    }
}
