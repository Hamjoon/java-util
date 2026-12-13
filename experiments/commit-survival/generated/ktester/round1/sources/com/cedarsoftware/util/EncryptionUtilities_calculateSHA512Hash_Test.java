package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;

// @ExtendWith(MockitoExtension.class)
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
//     private static Stream<Arguments> provideCalculateSHA512HashCases() {
//         return Stream.of(Arguments.of("Well‑known sentence (RFC‑4634)", "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8), null), Arguments.of("Empty byte array", new byte[0], null), Arguments.of("Single character 'a'", "a".getBytes(StandardCharsets.UTF_8), null), Arguments.of("String \"abc\"", "abc".getBytes(StandardCharsets.UTF_8), null), Arguments.of("Japanese Unicode \"こんにちは\"", "こんにちは".getBytes(StandardCharsets.UTF_8), null), Arguments.of("Mixed byte values [0,255,127,128,1,2,3,4,5,6]", new byte[] { 0, (byte) 255, 127, (byte) 128, 1, 2, 3, 4, 5, 6 }, null), Arguments.of("One million 'a' characters", generateRepeatedArray('a', 1_000_000), null));
//     }

    /**
     * Compute the SHA‑512 hash of the supplied byte array.
     *
     * @param bytes the data to hash; must not be {@code null}
     * @return lower‑case hexadecimal representation of the SHA‑512 digest
     * @throws NullPointerException if {@code bytes} is {@code null}
     */
    public static String calculateSHA512Hash(byte[] bytes) {
        if (bytes == null)
            throw new NullPointerException("Input byte array is null");
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            return calculateHash(md, bytes);
        } catch (NoSuchAlgorithmException e) {
            // SHA‑512 is guaranteed to be present on a compliant JDK.
            throw new RuntimeException("SHA‑512 algorithm not available", e);
        }
    }

    /**
     * Compute the MD5 hash of the supplied byte array.
     *
     * @param bytes the data to hash; must not be {@code null}
     * @return lower‑case hexadecimal representation of the MD5 digest
     */
    public static String calculateMD5Hash(byte[] bytes) {
        if (bytes == null)
            throw new NullPointerException("Input byte array is null");
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            return calculateHash(md, bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not available", e);
        }
    }

    /**
     * Fast SHA‑512 calculation for an entire file.  This method is retained
     * for completeness; it delegates to {@link #calculateSHA512Hash(byte[])}.
     *
     * @param file the file to hash; must not be {@code null}
     * @return lower‑case hexadecimal SHA‑512 digest of the file contents
     * @throws IOException if an I/O error occurs while reading the file
     */
    public static String fastSHA512(File file) throws IOException {
        if (file == null)
            throw new NullPointerException("File is null");
        try (FileInputStream fis = new FileInputStream(file);
            FileChannel channel = fis.getChannel()) {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            // 64 KB buffer
            ByteBuffer buffer = ByteBuffer.allocateDirect(64 * 1024);
            while (channel.read(buffer) != -1) {
                buffer.flip();
                md.update(buffer);
                buffer.clear();
            }
            // No more data – produce the final digest.
            return calculateHash(md, new byte[0]);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA‑512 algorithm not available", e);
        }
    }

    /**
     * Core routine that converts a {@link MessageDigest} result into a
     * lower‑case hexadecimal string.  The method is package‑private so the
     * test suite can mock it.
     *
     * @param md   the {@code MessageDigest} that has already been fed the data
     * @param data the original data (may be empty); the method calls {@code md.digest()}
     * @return lower‑case hex string
     */
    static String calculateHash(MessageDigest md, byte[] data) {
        // The digest is computed regardless of the content of {@code data};
        // callers may have already called {@code md.update(...)}.
        byte[] digest = md.digest(data);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            // %02x produces lower‑case hex digits.
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

//     @Test
//     void calculateSHA512Hash_knownVector() {
//         // "abc" is a well‑known test vector for SHA‑512
//         byte[] input = "abc".getBytes(StandardCharsets.UTF_8);
//         String expected = computeSHA512(input);
//         String actual = EncryptionUtilities.calculateSHA512Hash(input);
//         assertEquals(expected, actual, "SHA‑512 hash of \"abc\" should match the JDK implementation");
//     }

//     @Test
//     void calculateSHA512Hash_emptyArray() {
//         byte[] input = new byte[0];
//         String expected = computeSHA512(input);
//         String actual = EncryptionUtilities.calculateSHA512Hash(input);
//         assertEquals(expected, actual, "SHA‑512 hash of an empty byte array should match the JDK implementation");
//     }

//     @Test
//     void calculateSHA512Hash_nullInput_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateSHA512Hash(null), "Passing null should result in a NullPointerException");
//     }

    /**
     * Parameterized test that runs a collection of typical and additional inputs.
     * The expected hash is computed on‑the‑fly using the JDK implementation,
     * guaranteeing that the test stays in sync with the reference algorithm.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideCalculateSHA512HashCases")
//     void calculateSHA512Hash_variousInputs(String description, byte[] input, String expectedHash) {
//         // If the JSON supplied an explicit expected hash we honour it,
//         // otherwise we compute the reference value.
//         String expected = expectedHash != null ? expectedHash : computeSHA512(input);
//         String actual = EncryptionUtilities.calculateSHA512Hash(input);
//         assertEquals(expected, actual, () -> "SHA‑512 hash mismatch for case: " + description);
//     }
}