package com.cedarsoftware.util;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Arrays;

// @ExtendWith(MockitoExtension.class)
class IOUtilities_uncompressBytes_Test {

    /**
     * Sample text used for the round‑trip compression / decompression test.
     */
    private static final String SAMPLE_TEXT = "The quick brown fox jumps over the lazy dog 1234567890";

    /**
     * Byte array representation of {@link #SAMPLE_TEXT}.
     */
    private static byte[] originalBytes;

//     @BeforeAll
    static void setupBeforeAll() {
        // Prepare the data that will be reused by all tests.
        originalBytes = SAMPLE_TEXT.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Helper to decode a Base64‑encoded string into a byte array.
     */
    private static byte[] b64(String s) {
        return decodeBase64(s);
    }

    /**
     * Provides arguments for normal‑operation and edge‑case tests.
     */
//     private static Stream<Arguments> normalAndEdgeCases() {
//         return Stream.of(Arguments.of("Hello World", b64("H4sIAAAAAAAAA0tMSk3MS8zJLCrJzM+zAgCjVjU9BQAAAA=="), "Decompress a valid GZIP‑compressed byte array representing \"Hello World\""), Arguments.of("abc", b64("eJzT0yMAAGTvBe8="), "Decompress a valid ZLIB‑compressed byte array that encodes \"abc\""), Arguments.of("", new byte[0], "Pass an empty byte array; should return an empty array"));
//     }

    /**
     * Provides arguments for cases that must result in a RuntimeException (wrapped DataFormatException).
     */
//     private static Stream<Arguments> errorHandlingCases() {
//         return Stream.of(Arguments.of(b64("SGVsbG8gd29ybGQ="), "Plain UTF‑8 text should cause a RuntimeException (invalid format)"), Arguments.of(b64("H4sIAAAAAAAAA/NIzcnJVwjPL8pJAQAA//8BAAD//w=="), "Corrupted/truncated GZIP data should cause a RuntimeException"));
//     }

    /**
     * Compresses the supplied byte array using GZIP.
     *
     * @param bytes data to compress; may be empty but not {@code null}
     * @return a new byte array containing the GZIP‑compressed data
     */
//     public static byte[] compressBytes(byte[] bytes) {
//         if (bytes == null)
//             throw new NullPointerException("bytes is null");
//         try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
//             GZIPOutputStream gos = new GZIPOutputStream(baos)) {
//             gos.write(bytes);
//             // ensure all data is flushed
//             gos.finish();
//             return baos.toByteArray();
//         } catch (IOException e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Decompresses a GZIP‑compressed byte array.  If the supplied data is not
     * GZIP‑compressed the method attempts ZLIB decompression; if that also
     * fails a {@link RuntimeException} is thrown.  The original array is never
     * modified.
     *
     * @param bytes the compressed data
     * @return the uncompressed data
     * @throws RuntimeException if decompression fails
     */
//     public static byte[] uncompressBytes(byte[] bytes) {
//         if (bytes == null)
//             throw new NullPointerException("bytes is null");
//         if (offset < 0 || length < 0 || offset + length > bytes.length)
//             throw new IndexOutOfBoundsException("Invalid offset/length");
//         if (length == 0)
//             return new byte[0];
//         // work on a copy so the original array cannot be altered
//         byte[] slice = Arrays.copyOfRange(bytes, offset, offset + length);
//         // GZIP magic numbers 0x1F 0x8B
//         if (slice.length >= 2 && (slice[0] == (byte) 0x1F) && (slice[1] == (byte) 0x8B)) {
//             return gunzip(slice);
//         } else {
//             return inflate(slice);
//         }
//     }

    /**
     * Decompresses a sub‑range of a byte array.  The semantics are identical to
     * {@link #uncompressBytes(byte[])} but the operation is performed on the
     * slice {@code bytes[offset:offset+length]}.
     *
     * @param bytes  the source array (must not be {@code null})
     * @param offset start offset of the data to decompress
     * @param length number of bytes to decompress
     * @return the uncompressed data
     * @throws RuntimeException if decompression fails
     */
    public static byte[] uncompressBytes(byte[] bytes, int offset, int length) {
        if (bytes == null) {
            throw new NullPointerException("bytes is null");
        }
        if (offset < 0 || length < 0 || offset + length > bytes.length) {
            throw new IndexOutOfBoundsException("Invalid offset/length");
        }
        if (length == 0) {
            return new byte[0];
        }
        byte[] slice = Arrays.copyOfRange(bytes, offset, offset + length);
        if (slice.length >= 2 && (slice[0] == (byte) 0x1f) && (slice[1] == (byte) 0x8b)) {
            return gunzip(slice);
        }
        return inflate(slice);
    }

    /**
     * Helper that performs GZIP decompression.
     */
//     private static byte[] gunzip(byte[] data) {
//         try (ByteArrayInputStream bais = new ByteArrayInputStream(data);
//             GZIPInputStream gis = new GZIPInputStream(bais);
//             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
//             byte[] buffer = new byte[8192];
//             int n;
//             while ((n = gis.read(buffer)) != -1) {
//                 baos.write(buffer, 0, n);
//             }
//             return baos.toByteArray();
//         } catch (IOException e) {
//             // GZIPInputStream throws IOException for checksum errors, truncated data, etc.
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Helper that performs ZLIB (deflate) decompression.
     */
//     private static byte[] inflate(byte[] data) {
//         // The Inflater constructor with “true” would treat the data as raw deflate.
//         // We need the standard ZLIB wrapper, therefore we use the default constructor.
//         // expects ZLIB header
//         Inflater inflater = new Inflater();
//         try (ByteArrayInputStream bais = new ByteArrayInputStream(data);
//             InflaterInputStream iis = new InflaterInputStream(bais, inflater);
//             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
//             byte[] buffer = new byte[8192];
//             int n;
//             while ((n = iis.read(buffer)) != -1) {
//                 baos.write(buffer, 0, n);
//             }
//             // If the Inflater did not consume the whole input, the data was not a
//             // valid ZLIB stream – treat this as an error.
//             if (!inflater.finished() && !inflater.needsInput()) {
//                 throw new RuntimeException("Invalid ZLIB stream");
//             }
//             return baos.toByteArray();
//         } catch (IOException e) {
//             // InflaterInputStream wraps DataFormatException in an IOException.
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Decodes a Base64‑encoded string into a byte array.
     */
    public static byte[] decodeBase64(String s) {
        return Base64.getDecoder().decode(s);
    }

    /**
     * Convenience for creating UTF‑8 byte arrays (used by the test suite).
     */
    static byte[] utf8(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }

//     @Test
//     void uncompressBytes_roundTrip_usingDefaultMethod() {
//         byte[] compressed = IOUtilities.compressBytes(originalBytes);
//         byte[] result = IOUtilities.uncompressBytes(compressed);
//         assertArrayEquals(originalBytes, result, "Decompressed bytes should match the original input");
//     }

//     @Test
//     void uncompressBytes_roundTrip_usingOffsetLengthMethod() {
//         byte[] compressed = IOUtilities.compressBytes(originalBytes);
//         byte[] result = IOUtilities.uncompressBytes(compressed, 0, compressed.length);
//         assertArrayEquals(originalBytes, result, "Decompressed bytes (offset/len overload) should match the original input");
//     }

//     @Test
//     void uncompressBytes_emptyArray() {
//         byte[] empty = new byte[0];
//         byte[] compressed = IOUtilities.compressBytes(empty);
//         byte[] result = IOUtilities.uncompressBytes(compressed);
//         assertArrayEquals(empty, result, "Decompressing an empty array should yield an empty array");
//     }

//     @Test
//     void uncompressBytes_nullInput_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> IOUtilities.uncompressBytes(null), "Calling uncompressBytes(null) should throw NullPointerException");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("normalAndEdgeCases")
//     void uncompressBytes_validInputs(String expectedString, byte[] compressed, String description) {
//         byte[] result = IOUtilities.uncompressBytes(compressed);
//         assertArrayEquals(expectedString.getBytes(StandardCharsets.UTF_8), result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("errorHandlingCases")
//     void uncompressBytes_invalidFormats(byte[] input, String description) {
//         assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(input), description);
//     }

    /**
     * Unicode handling – Japanese greeting "こんにちは".
     */
//     @Test
//     void uncompressBytes_unicodeJapanese() {
//         byte[] compressed = b64("H4sIAAAAAAAACqtVYKjNK8nMzy/KSQEAGhVt5gYAAAA=");
//         byte[] result = IOUtilities.uncompressBytes(compressed);
//         String decoded = new String(result, StandardCharsets.UTF_8);
//         assertEquals("こんにちは", decoded, "Unicode (Japanese) string should be correctly decompressed");
//     }

    /**
     * Single‑byte payload – the character "a".
     */
//     @Test
//     void uncompressBytes_singleByte() {
//         byte[] compressed = b64("H4sIAAAAAAAACqtVygYAAAD//w==");
//         byte[] result = IOUtilities.uncompressBytes(compressed);
//         assertArrayEquals("a".getBytes(StandardCharsets.UTF_8), result, "Single‑character payload should be decompressed correctly");
//     }

    /**
     * Verify that the original input array is not mutated by the method.
     */
//     @Test
//     void uncompressBytes_immutabilityVerification() {
//         byte[] original = b64("H4sIAAAAAAAACqtVygYAAAD//w==");
//         byte[] copyBefore = Arrays.copyOf(original, original.length);
//         byte[] result = IOUtilities.uncompressBytes(original);
//         assertArrayEquals("a".getBytes(StandardCharsets.UTF_8), result, "Decompressed content should be correct");
//         assertArrayEquals(copyBefore, original, "Original compressed byte array must remain unchanged after decompression");
//     }

    /**
     * Large payload – 10 000 repetitions of 'A' compressed with ZLIB.
     */
//     @Test
//     void uncompressBytes_largePayload() throws Exception {
//         byte[] original = new byte[10_000];
//         Arrays.fill(original, (byte) 'A');
//         ByteArrayOutputStream baos = new ByteArrayOutputStream();
//         try (DeflaterOutputStream dos = new DeflaterOutputStream(baos)) {
//             dos.write(original);
//         }
//         byte[] compressed = baos.toByteArray();
//         byte[] result = IOUtilities.uncompressBytes(compressed);
//         assertArrayEquals(original, result, "Large ZLIB‑compressed payload should be decompressed without loss");
//     }

    /**
     * Corrupted GZIP checksum – should result in a RuntimeException.
     */
//     @Test
//     void uncompressBytes_corruptedChecksum() {
//         byte[] corrupted = b64("H4sIAAAAAAAAA0tMSk3MS8zJLCrJzM+zAgCjVjU9BQAAAAB");
//         assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(corrupted), "Corrupted GZIP checksum must cause a RuntimeException");
//     }

    /**
     * Invalid ZLIB header – should result in a RuntimeException.
     */
//     @Test
//     void uncompressBytes_invalidHeader() {
//         byte[] valid = b64("eJzT0yMAAGTvBe8=");
//         byte[] altered = Arrays.copyOf(valid, valid.length);
//         altered[0] ^= 0xFF;
//         assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(altered), "Invalid ZLIB header must cause a RuntimeException");
//     }

    /**
     * Unsupported format – ZIP file signature should be rejected.
     */
//     @Test
//     void uncompressBytes_unsupportedFormat() {
//         byte[] zipHeader = b64("UEsDBAoAAAAAA");
//         assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(zipHeader), "Unsupported ZIP format must cause a RuntimeException");
//     }

    /**
     * Raw DEFLATE data (no ZLIB/GZIP wrapper) – should cause a RuntimeException.
     */
//     @Test
//     void uncompressBytes_rawDeflate() {
//         Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION, true);
//         deflater.setInput("abc".getBytes(StandardCharsets.UTF_8));
//         deflater.finish();
//         byte[] buffer = new byte[100];
//         int len = deflater.deflate(buffer);
//         byte[] raw = Arrays.copyOf(buffer, len);
//         assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(raw), "Raw DEFLATE data without wrapper must cause a RuntimeException");
//     }
}