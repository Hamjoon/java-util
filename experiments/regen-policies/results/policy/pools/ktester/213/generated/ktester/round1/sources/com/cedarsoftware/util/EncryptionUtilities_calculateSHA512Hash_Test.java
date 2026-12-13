package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Objects;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;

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
     * Calculates a SHA‑512 hash of a byte array.
     *
     * @param bytes the data to hash
     * @return hexadecimal string of the SHA‑512 hash, or {@code null} if input is {@code null}
     */
    public static String calculateSHA512Hash(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] digest = md.digest(bytes);
            // Convert to lower‑case hexadecimal string (the test suite expects lower‑case).
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                // high‑nibble
                sb.append(Character.forDigit((b >>> 4) & 0xF, 16));
                // low‑nibble
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA‑512 is guaranteed to be present in any compliant JDK.
            throw new AssertionError("SHA‑512 algorithm not available", e);
        }
    }

    /**
     * Calculates a SHA‑512 hash of a file using optimized I/O operations.
     *
     * @param file the file to hash
     * @return hexadecimal string of the SHA‑512 hash, or {@code null} if the file cannot be read
     */
//     public static String fastSHA512(File file) {
//         Objects.requireNonNull(file, "file must not be null");
//         if (!file.isFile() || !file.canRead()) {
//             return null;
//         }
//         try (FileInputStream fis = new FileInputStream(file);
//             FileChannel channel = fis.getChannel()) {
//             MessageDigest md = MessageDigest.getInstance("SHA-512");
//             // 64 KB direct buffer
//             ByteBuffer buffer = ByteBuffer.allocateDirect(64 * 1024);
//             while (channel.read(buffer) != -1) {
//                 buffer.flip();
//                 md.update(buffer);
//                 buffer.clear();
//             }
//             byte[] digest = md.digest();
//             // reuse the same lower‑case conversion logic
//             StringBuilder sb = new StringBuilder(digest.length * 2);
//             for (byte b : digest) {
//                 sb.append(Character.forDigit((b >>> 4) & 0xF, 16));
//                 sb.append(Character.forDigit(b & 0xF, 16));
//             }
//             return sb.toString();
//         } catch (IOException | NoSuchAlgorithmException e) {
//             // In case of I/O error or missing algorithm, return null per contract.
//             return null;
//         }
//     }

    /**
     * Calculates an MD5 hash of a byte array.
     *
     * @param bytes the data to hash
     * @return hexadecimal string of the MD5 hash, or {@code null} if input is {@code null}
     */
    public static String calculateMD5Hash(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(bytes);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(Character.forDigit((b >>> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new AssertionError("MD5 algorithm not available", e);
        }
    }

    /**
     * Supplies a variety of inputs together with the expected SHA‑512 hash.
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

//     @Test
//     void calculateSHA512Hash_EmptyArray_ReturnsExpectedHash() {
//         // given
//         byte[] empty = new byte[0];
//         String expected = "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce" + "47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e";
//         // when
//         String actual = EncryptionUtilities.calculateSHA512Hash(empty);
//         // then
//         assertEquals(expected, actual);
//     }

//     @Test
//     void calculateSHA512Hash_KnownString_ReturnsExpectedHash() {
//         // given
//         byte[] data = "abc".getBytes(StandardCharsets.UTF_8);
//         String expected = computeReferenceSHA512(data);
//         // when
//         String actual = EncryptionUtilities.calculateSHA512Hash(data);
//         // then
//         assertEquals(expected, actual);
//     }

//     @Test
//     void calculateSHA512Hash_LargeArray_IsDeterministic() {
//         // given
//         byte[] data = new byte[1024];
//         for (int i = 0; i < data.length; i++) {
//             data[i] = (byte) (i % 256);
//         }
//         // when
//         String firstHash = EncryptionUtilities.calculateSHA512Hash(data);
//         String secondHash = EncryptionUtilities.calculateSHA512Hash(data);
//         // then
//         assertNotNull(firstHash);
//         assertEquals(firstHash, secondHash, "SHA‑512 hash must be deterministic for identical input");
//     }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("sha512TestCases")
//     void calculateSHA512Hash_VariousInputs(String description, byte[] input, String expected) {
//         // when
//         String actual = EncryptionUtilities.calculateSHA512Hash(input);
//         // then
//         if (expected == null) {
//             assertNull(actual, "Expected null result for null input");
//         } else {
//             assertNotNull(actual, "Result should never be null for non‑null input");
//             assertEquals(expected, actual, "Hash mismatch for case: " + description);
//             assertEquals(128, actual.length(), "SHA‑512 hex string must be 128 characters long");
//         }
//     }

//     @Test
//     void calculateSHA512Hash_DeterministicResult() {
//         byte[] data = new byte[1024];
//         for (int i = 0; i < data.length; i++) {
//             data[i] = (byte) (i & 0xFF);
//         }
//         String first = EncryptionUtilities.calculateSHA512Hash(data);
//         String second = EncryptionUtilities.calculateSHA512Hash(data);
//         assertNotNull(first);
//         assertEquals(first, second, "SHA‑512 hash must be deterministic for identical input");
//     }

//     @Test
//     void calculateSHA512Hash_ResultImmutability() {
//         byte[] mutable = "mutable".getBytes(StandardCharsets.UTF_8);
//         String hashBefore = EncryptionUtilities.calculateSHA512Hash(mutable);
//         // Mutate the original array.
//         for (int i = 0; i < mutable.length; i++) {
//             mutable[i] = (byte) ~mutable[i];
//         }
//         // The previously obtained hash must stay the same.
//         String hashAfter = EncryptionUtilities.calculateSHA512Hash("mutable".getBytes(StandardCharsets.UTF_8));
//         assertEquals(hashBefore, hashAfter, "Hash should be based on the data at the time of the call, not on later mutations");
//     }

//     @Test
//     void fastSHA512_SmallFile_ReturnsExpectedHash() throws Exception {
//         // Create a temporary file with known content.
//         File temp = File.createTempFile("sha512test", ".txt");
//         temp.deleteOnExit();
//         java.nio.file.Files.write(temp.toPath(), "hello world".getBytes(StandardCharsets.UTF_8));
//         // Expected hash computed via the reference implementation.
//         String expected = computeReferenceSHA512("hello world".getBytes(StandardCharsets.UTF_8));
//         // Exercise the method under test.
//         String actual = EncryptionUtilities.fastSHA512(temp);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void fastSHA512_NonExistingFile_ReturnsNull() {
//         File nonExisting = new File("this_file_does_not_exist_12345.tmp");
//         assertFalse(nonExisting.exists());
//         assertNull(EncryptionUtilities.fastSHA512(nonExisting));
//     }

//     @Test
//     void fastSHA512_Directory_ReturnsNull() {
//         File dir = new File(System.getProperty("java.io.tmpdir"));
//         assertTrue(dir.isDirectory());
//         assertNull(EncryptionUtilities.fastSHA512(dir));
//     }
}