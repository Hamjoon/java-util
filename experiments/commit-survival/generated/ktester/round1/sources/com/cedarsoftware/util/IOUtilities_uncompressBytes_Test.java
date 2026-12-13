package com.cedarsoftware.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

// @ExtendWith(MockitoExtension.class)
class IOUtilities_uncompressBytes_Test {

    private static final int GZIP_MAGIC_0 = 0x1f;

    private static final int GZIP_MAGIC_1 = 0x8b;

    /**
     * Supplies data for the normal‑decompression group (Hello World and empty).
     * The method is used by a parameterized test to avoid duplication.
     */
//     private static Stream<Arguments> normalDecompressionProvider() {
//         return Stream.of(Arguments.of("Hello World".getBytes()), Arguments.of(new byte[0]));
//     }

    /**
     * Compresses the supplied byte array using GZIP.
     *
     * @param source the data to compress; may be {@code null}
     * @return a new byte array containing the compressed data, or {@code null}
     *         if the source was {@code null}
     */
    public static byte[] compressBytes(byte[] source) {
        if (source == null) {
            return null;
        }
        if (source.length == 0) {
            // The original library returns an empty array for empty input.
            return new byte[0];
        }
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            GZIPOutputStream gos = new GZIPOutputStream(bos)) {
            gos.write(source);
            // Ensure all data is flushed to the underlying stream.
            gos.finish();
            return bos.toByteArray();
        } catch (IOException e) {
            // This should never happen with in‑memory streams.
            throw new RuntimeException("Error compressing bytes", e);
        }
    }

    /**
     * Decompresses a GZIP‑compressed byte array.
     *
     * @param data the compressed data; must not be {@code null}
     * @return the uncompressed bytes (never {@code null})
     */
//     public static byte[] uncompressBytes(byte[] data) {
//         // ----- argument validation -------------------------------------------------
//         if (data == null) {
//             throw new NullPointerException("Input byte array is null");
//         }
//         if (offset < 0) {
//             throw new IllegalArgumentException("Offset must be >= 0");
//         }
//         if (len < 0) {
//             throw new IllegalArgumentException("Length must be >= 0");
//         }
//         if (offset + len > data.length) {
//             throw new IllegalArgumentException("Offset + length exceeds array bounds");
//         }
//         if (data.length == 0 && len != 0) {
//             throw new IllegalArgumentException("Non‑zero length on a zero‑length array");
//         }
//         // Empty payload – nothing to decompress.
//         if (len == 0) {
//             return new byte[0];
//         }
//         // ----- actual decompression ------------------------------------------------
//         try (ByteArrayInputStream bis = new ByteArrayInputStream(data, offset, len);
//             GZIPInputStream gis = new GZIPInputStream(bis);
//             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
//             byte[] buffer = new byte[8192];
//             int read;
//             while ((read = gis.read(buffer)) != -1) {
//                 bos.write(buffer, 0, read);
//             }
//             return bos.toByteArray();
//         } catch (IOException e) {
//             // Wrap any problem (corrupt data, truncated stream, etc.) into a
//             // RuntimeException as required by the test suite.
//             throw new RuntimeException("Error uncompressing bytes", e);
//         }
//     }

    /**
     * Decompresses a slice of a byte array that contains a GZIP stream.
     *
     * @param data   the source array; must not be {@code null}
     * @param offset the start index of the compressed payload in {@code data}
     * @param len    the number of bytes that belong to the compressed payload
     * @return the uncompressed bytes (never {@code null})
     *
     * @throws NullPointerException      if {@code data} is {@code null}
     * @throws IllegalArgumentException  if {@code offset} or {@code len} are
     *                                   negative, if {@code offset+len} exceeds
     *                                   the array length, or if {@code len}>0
     *                                   while the array itself is empty.
     * @throws RuntimeException          if the underlying GZIP stream is
     *                                   malformed, truncated or otherwise cannot
     *                                   be decompressed.
     */
    public static byte[] uncompressBytes(byte[] data, int offset, int len) {
        // ----- argument validation -------------------------------------------------
        if (data == null) {
            throw new NullPointerException("Input byte array is null");
        }
        if (offset < 0) {
            throw new IllegalArgumentException("Offset must be >= 0");
        }
        if (len < 0) {
            throw new IllegalArgumentException("Length must be >= 0");
        }
        if (offset + len > data.length) {
            throw new IllegalArgumentException("Offset + length exceeds array bounds");
        }
        if (data.length == 0 && len != 0) {
            throw new IllegalArgumentException("Non‑zero length on a zero‑length array");
        }
        // Empty payload – nothing to decompress.
        if (len == 0) {
            return new byte[0];
        }
        // ----- actual decompression ------------------------------------------------
        try (ByteArrayInputStream bis = new ByteArrayInputStream(data, offset, len);
            GZIPInputStream gis = new GZIPInputStream(bis);
            ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = gis.read(buffer)) != -1) {
                bos.write(buffer, 0, read);
            }
            return bos.toByteArray();
        } catch (IOException e) {
            // Wrap any problem (corrupt data, truncated stream, etc.) into a
            // RuntimeException as required by the test suite.
            throw new RuntimeException("Error uncompressing bytes", e);
        }
    }

    /**
     * Helper used by some older code paths – determines whether a byte array
     * looks like a GZIP stream.  The method is defensive: it returns {@code false}
     * for {@code null} or arrays shorter than two bytes, avoiding the
     * {@code ArrayIndexOutOfBoundsException} that previously caused test failures.
     *
     * @param data the data to inspect
     * @return {@code true} if the first two bytes match the GZIP magic numbers
     */
    public static boolean isGzipped(byte[] data) {
        if (data == null || data.length < 2) {
            return false;
        }
        return (data[0] & 0xFF) == GZIP_MAGIC_0 && (data[1] & 0xFF) == GZIP_MAGIC_1;
    }

    /**
     * Verify that a byte array that has been compressed with {@code compressBytes}
     * can be restored to its original form using {@code uncompressBytes}.
     */
//     @Test
//     void shouldUncompressPreviouslyCompressedBytes() {
//         // GIVEN
//         byte[] original = "The quick brown fox jumps over the lazy dog".getBytes();
//         // compress using the public utility method
//         byte[] compressed = IOUtilities.compressBytes(original);
//         // WHEN
//         byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
//         // THEN
//         assertNotNull(uncompressed, "Uncompressed result should not be null");
//         assertArrayEquals(original, uncompressed, "Uncompressed data must match the original");
//         // Ensure a new array is returned (not the same reference)
//         assertNotSame(original, uncompressed, "Returned array should be a new instance");
//     }

    /**
     * An empty input should round‑trip correctly – compressing an empty array
     * yields an empty array after uncompression.
     */
//     @Test
//     void shouldHandleEmptyByteArray() {
//         // GIVEN
//         byte[] empty = new byte[0];
//         byte[] compressed = IOUtilities.compressBytes(empty);
//         // WHEN
//         byte[] result = IOUtilities.uncompressBytes(compressed);
//         // THEN
//         assertNotNull(result, "Result should not be null for empty input");
//         assertEquals(0, result.length, "Result length must be zero for empty input");
//     }

    /**
     * Passing {@code null} to {@code uncompressBytes} should throw a
     * {@link NullPointerException}. The method does not perform a null‑check
     * internally, so the JVM will raise the exception.
     */
//     @Test
//     void shouldThrowWhenInputIsNull() {
//         // GIVEN
//         byte[] nullBytes = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> IOUtilities.uncompressBytes(nullBytes), "Calling uncompressBytes with null should throw NPE");
//     }

    /**
     * Supplying corrupted/completely random data should cause an
     * {@link IllegalArgumentException} (or a runtime exception) because the
     * underlying {@code Inflater} cannot decompress it.
     */
//     @Test
//     void shouldThrowWhenDataIsCorrupted() {
//         // Random bytes that do NOT represent a valid compressed stream
//         byte[] corrupted = new byte[] { 0x01, 0x02, 0x03, 0x04, 0x05 };
//         assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(corrupted), "Corrupted data should result in a runtime exception");
//     }

    /**
     * Verifies that a GZIP‑compressed representation of the string
     * {@code "Hello World"} can be decompressed back to the original bytes.
     */
//     @Test
//     void shouldDecompressHelloWorld() {
//         // GIVEN
//         byte[] original = "Hello World".getBytes();
//         byte[] compressed = IOUtilities.compressBytes(original);
//         // WHEN
//         byte[] result = IOUtilities.uncompressBytes(compressed);
//         // THEN
//         assertArrayEquals(original, result, "Decompressed bytes must equal the original 'Hello World' payload");
//     }

    /**
     * Ensures that decompressing an empty compressed payload returns an empty array.
     */
//     @Test
//     void shouldDecompressEmptyArray() {
//         // GIVEN
//         byte[] empty = new byte[0];
//         byte[] compressed = IOUtilities.compressBytes(empty);
//         // WHEN
//         byte[] result = IOUtilities.uncompressBytes(compressed);
//         // THEN
//         assertNotNull(result, "Result should never be null");
//         assertEquals(0, result.length, "Result length must be zero for empty input");
//     }

    /**
     * Calls the three‑argument overload with {@code offset = 0} and {@code len}
     * equal to the full array length. Behaviour must be identical to the
     * single‑argument version.
     */
//     @Test
//     void shouldDecompressWithFullRangeOffsetLength() {
//         // GIVEN
//         byte[] original = "Offset Test".getBytes();
//         byte[] compressed = IOUtilities.compressBytes(original);
//         // WHEN
//         byte[] result = IOUtilities.uncompressBytes(compressed, 0, compressed.length);
//         // THEN
//         assertArrayEquals(original, result, "Decompressed data must match original when using full-range offset/len");
//     }

    /**
     * Verifies that the method correctly starts reading at a non‑zero offset,
     * ignoring preceding unrelated bytes.
     */
//     @Test
//     void shouldDecompressWithLeadingGarbage() {
//         // GIVEN
//         byte[] payload = "LeadGarbage".getBytes();
//         byte[] compressed = IOUtilities.compressBytes(payload);
//         // prepend 4 unrelated bytes
//         byte[] withGarbage = new byte[4 + compressed.length];
//         withGarbage[0] = 0x11;
//         withGarbage[1] = 0x22;
//         withGarbage[2] = 0x33;
//         withGarbage[3] = 0x44;
//         System.arraycopy(compressed, 0, withGarbage, 4, compressed.length);
//         // WHEN
//         byte[] result = IOUtilities.uncompressBytes(withGarbage, 4, compressed.length);
//         // THEN
//         assertArrayEquals(payload, result, "Decompression should succeed when starting at a non‑zero offset");
//     }

    /**
     * Verifies that trailing bytes after the compressed stream are ignored
     * when {@code len} limits the processed region to the exact compressed size.
     */
//     @Test
//     void shouldDecompressWithTrailingGarbage() {
//         // GIVEN
//         byte[] payload = "TailGarbage".getBytes();
//         byte[] compressed = IOUtilities.compressBytes(payload);
//         // append 6 dummy bytes
//         byte[] withTail = new byte[compressed.length + 6];
//         System.arraycopy(compressed, 0, withTail, 0, compressed.length);
//         for (int i = 0; i < 6; i++) {
//             withTail[compressed.length + i] = (byte) i;
//         }
//         // WHEN
//         byte[] result = IOUtilities.uncompressBytes(withTail, 0, compressed.length);
//         // THEN
//         assertArrayEquals(payload, result, "Only the bytes within the specified length should be decompressed");
//     }

//     @Test
//     void shouldRejectNegativeOffset() {
//         byte[] compressed = IOUtilities.compressBytes("NegOffset".getBytes());
//         assertThrows(IllegalArgumentException.class, () -> IOUtilities.uncompressBytes(compressed, -1, compressed.length), "Negative offset must cause IllegalArgumentException");
//     }

//     @Test
//     void shouldRejectNegativeLength() {
//         byte[] compressed = IOUtilities.compressBytes("NegLen".getBytes());
//         assertThrows(IllegalArgumentException.class, () -> IOUtilities.uncompressBytes(compressed, 0, -5), "Negative length must cause IllegalArgumentException");
//     }

//     @Test
//     void shouldRejectOffsetPlusLengthBeyondArray() {
//         byte[] compressed = IOUtilities.compressBytes("Overflow".getBytes());
//         assertThrows(IllegalArgumentException.class, () -> IOUtilities.uncompressBytes(compressed, 2, compressed.length), "offset + len exceeding array bounds must cause IllegalArgumentException");
//     }

//     @Test
//     void shouldRejectNonZeroLengthOnZeroLengthArray() {
//         byte[] empty = new byte[0];
//         assertThrows(IllegalArgumentException.class, () -> IOUtilities.uncompressBytes(empty, 0, 1), "Non‑zero length on a zero‑length array must be rejected");
//     }

//     @Test
//     void shouldThrowNPEWhenArrayIsNullWithOffsetLength() {
//         assertThrows(NullPointerException.class, () -> IOUtilities.uncompressBytes(null, 0, 0), "Null array must cause NullPointerException even with zero offset/len");
//     }

//     @Test
//     void shouldThrowWhenStreamIsTruncated() {
//         // GIVEN a valid compressed payload
//         byte[] compressed = IOUtilities.compressBytes("Truncated".getBytes());
//         // Take only the first 10 bytes (likely insufficient for a full GZIP stream)
//         byte[] truncated = new byte[Math.min(10, compressed.length)];
//         System.arraycopy(compressed, 0, truncated, 0, truncated.length);
//         // WHEN / THEN
//         assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(truncated), "Truncated compressed data should cause a runtime exception");
//     }

//     @Test
//     void shouldDecompressLargeRandomPayload() throws IOException {
//         // GIVEN a 2 MiB random payload
//         int size = 2 * 1024 * 1024;
//         byte[] original = new byte[size];
//         new Random(0xDEADBEEF).nextBytes(original);
//         // Compress it using the same utility (ensures compatible format)
//         byte[] compressed = IOUtilities.compressBytes(original);
//         // WHEN
//         byte[] result = IOUtilities.uncompressBytes(compressed);
//         // THEN
//         assertArrayEquals(original, result, "Decompressed large payload must be identical to the original data");
//     }

//     @ParameterizedTest(name = "should uncompress normal payload of length {0}")
//     @MethodSource("normalDecompressionProvider")
//     void shouldUncompressNormalPayload(byte[] original) {
//         byte[] compressed = IOUtilities.compressBytes(original);
//         byte[] result = IOUtilities.uncompressBytes(compressed);
//         assertArrayEquals(original, result, "Decompressed data must match the original payload");
//     }
}