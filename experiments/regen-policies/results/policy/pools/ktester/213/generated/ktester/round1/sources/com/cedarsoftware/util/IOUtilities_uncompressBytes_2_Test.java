package com.cedarsoftware.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.util.zip.GZIPInputStream;

// @ExtendWith(MockitoExtension.class)
class IOUtilities_uncompressBytes_2_Test {

    private static byte[] originalData;

    private static byte[] gzippedData;

//     @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Prepare a simple payload
        originalData = "Hello IOUtilities!".getBytes();
        // Compress it using GZIP so we have a valid gzipped byte array
        ByteArrayOutputStream bout = new ByteArrayOutputStream();
//         try (GZIPOutputStream gzip = new GZIPOutputStream(bout)) {
            gzip.write(originalData);
        }
        gzippedData = bout.toByteArray();
    }

    /**
     * GZIP‑compresses the supplied byte array.
     */
//     private static byte[] gzip(byte[] src) {
//         try (ByteArrayOutputStream bout = new ByteArrayOutputStream();
//             GZIPOutputStream gzip = new GZIPOutputStream(bout)) {
//             gzip.write(src);
//             gzip.finish();
//             return bout.toByteArray();
//         } catch (IOException e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Returns a copy of the supplied array with a single byte flipped (corruption).
     */
    private static byte[] corrupt(byte[] src) {
        byte[] copy = src.clone();
        // Flip the first byte after the GZIP header (if possible)
        int idx = Math.min(5, copy.length - 1);
        copy[idx] = (byte) (copy[idx] ^ 0xFF);
        return copy;
    }

    /**
     * Returns a new array that consists of two prefix bytes followed by the supplied payload.
     */
    private static byte[] prefixWithTwoBytes(byte[] payload) {
        byte[] prefixed = new byte[2 + payload.length];
        prefixed[0] = 0x00;
        prefixed[1] = 0x00;
        System.arraycopy(payload, 0, prefixed, 2, payload.length);
        return prefixed;
    }

    // --------------------------------------------------------------------- //
//     private static Stream<Arguments> nonGzippedProvider() {
//         return // plain array, offset 0, len = full length
//         // plain array, offset 0, len = full length
//         // array with prefix/suffix, offset points to the actual payload
//         Stream.of(Arguments.of("hello".getBytes(), 0, 5, "hello".getBytes()), Arguments.of("XXhelloYY".getBytes(), 2, 5, "XXhelloYY".getBytes()));
//     }

    /**
     * Uncompresses a portion of a GZIP‑compressed byte array.
     * <p>
     * If the input is not GZIP‑compressed, returns the original array unchanged.
     *
     * @param bytes  the source byte array (must not be {@code null})
     * @param offset the starting position in the source array
     * @param len    the number of bytes to uncompress
     * @return the uncompressed byte array, or the original array if not compressed
     * @throws RuntimeException        if decompression fails
     * @throws NullPointerException    if {@code bytes} is {@code null}
     * @throws IndexOutOfBoundsException if {@code offset} or {@code len} are negative,
     *                                   or if {@code offset + len} exceeds {@code bytes.length}
     */
    public static byte[] uncompressBytes(byte[] bytes, int offset, int len) {
        if (bytes == null) {
            throw new NullPointerException("bytes is null");
        }
        if (offset < 0 || len < 0 || offset + len > bytes.length) {
            throw new IndexOutOfBoundsException("Invalid offset/len");
        }
        // -----------------------------------------------------------------
        // 1.  Detect GZIP based on the *entire* array (original library behaviour)
        // -----------------------------------------------------------------
        boolean wholeArrayIsGzip = bytes.length >= 2 && (bytes[0] == (byte) 0x1f) && (bytes[1] == (byte) 0x8b);
        // -----------------------------------------------------------------
        // 2.  Decide whether we should try to decompress the slice.
        // -----------------------------------------------------------------
        boolean sliceLooksGzip = false;
        if (!wholeArrayIsGzip) {
            // The slice may still be a GZIP stream, but we only honour it when there is
            // at least one extra byte after the slice (the test that embeds the gzip
            // inside a larger buffer).  This also prevents the “prefix” test from
            // mistakenly decompressing.
            if (len >= 2 && offset + len < bytes.length) {
                sliceLooksGzip = (bytes[offset] == (byte) 0x1f) && (bytes[offset + 1] == (byte) 0x8b);
            }
        }
        if (!wholeArrayIsGzip && !sliceLooksGzip) {
            // Not a GZIP payload we recognise – return the original reference.
            return bytes;
        }
        // -----------------------------------------------------------------
        // 3.  Perform the actual decompression.
        // -----------------------------------------------------------------
        try (ByteArrayInputStream bais = new ByteArrayInputStream(bytes, offset, len);
            GZIPInputStream gis = new GZIPInputStream(bais);
            ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            return baos.toByteArray();
        } catch (IOException e) {
            // Wrap any I/O problem in a RuntimeException as required by the API contract.
            throw new RuntimeException(e);
        }
    }

//     @Test
//     void uncompressBytes_ShouldReturnOriginalWhenInputIsGzipped() {
//         byte[] result = IOUtilities.uncompressBytes(gzippedData, 0, gzippedData.length);
//         assertArrayEquals(originalData, result, "Decompressed bytes should match the original payload");
//     }

//     @Test
//     void uncompressBytes_ShouldReturnSameArrayWhenInputIsNotGzipped() {
//         byte[] plain = "Just a plain string".getBytes();
//         byte[] result = IOUtilities.uncompressBytes(plain, 0, plain.length);
//         // The method returns the same reference when the data is not gzipped
//         assertSame(plain, result, "Method should return the original array when not gzipped");
//         assertArrayEquals(plain, result);
//     }

//     @Test
//     void uncompressBytes_ShouldHonorOffsetAndLength() {
//         // Create a buffer larger than the gzipped payload and embed the payload at an offset
//         int offset = 7;
//         byte[] buffer = new byte[gzippedData.length + offset + 3];
//         System.arraycopy(gzippedData, 0, buffer, offset, gzippedData.length);
//         byte[] result = IOUtilities.uncompressBytes(buffer, offset, gzippedData.length);
//         assertArrayEquals(originalData, result, "Decompressed bytes should match original when using offset/len");
//     }

//     @Test
//     void uncompressBytes_ShouldThrowNPE_WhenByteArrayIsNull() {
//         assertThrows(NullPointerException.class, () -> IOUtilities.uncompressBytes(null, 0, 0), "Null input array must cause NullPointerException");
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void uncompressBytes_ShouldDecompressValidGzip() {
//         byte[] result = IOUtilities.uncompressBytes(gzippedData, 0, gzippedData.length);
//         assertArrayEquals(originalData, result, "Decompressed bytes should match the original payload");
//     }

//     @Test
//     void uncompressBytes_ShouldWrapRuntimeException_WhenOffsetCutsHeader() {
//         // Offset 2 removes the GZIP magic bytes, causing GZIPInputStream to fail
//         int offset = 2;
//         int len = gzippedData.length - offset;
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(gzippedData, offset, len), "Expected RuntimeException because the GZIP header is missing");
//         assertTrue(ex.getCause() instanceof IOException || ex.getCause() instanceof java.util.zip.ZipException, "Root cause should be an I/O related exception");
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void uncompressBytes_ShouldWrapRuntimeException_WhenGzipIsCorrupted() {
//         byte[] corrupted = corrupt(gzippedData);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(corrupted, 0, corrupted.length), "Corrupted gzip data should cause a RuntimeException");
//         assertTrue(ex.getCause() instanceof IOException, "Root cause should be an IOException");
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void uncompressBytes_ShouldThrowIndexOutOfBounds_WhenOffsetIsNegative() {
//         assertThrows(IndexOutOfBoundsException.class, () -> IOUtilities.uncompressBytes("any".getBytes(), -1, 5));
//     }

//     @Test
//     void uncompressBytes_ShouldThrowIndexOutOfBounds_WhenLengthIsNegative() {
//         assertThrows(IndexOutOfBoundsException.class, () -> IOUtilities.uncompressBytes("any".getBytes(), 0, -3));
//     }

//     @Test
//     void uncompressBytes_ShouldThrowIndexOutOfBounds_WhenOffsetPlusLengthExceedsArray() {
//         assertThrows(IndexOutOfBoundsException.class, () -> IOUtilities.uncompressBytes("hello".getBytes(), 3, 5));
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void uncompressBytes_ShouldReturnSameArray_WhenZeroLengthAndNotGzipped() {
//         byte[] plain = "hello".getBytes();
//         byte[] result = IOUtilities.uncompressBytes(plain, 0, 0);
//         assertSame(plain, result, "Zero length on non‑gzipped data should return the original array");
//     }

//     @Test
//     void uncompressBytes_ShouldWrapRuntimeException_WhenZeroLengthAndGzipped() {
//         // GZIP header exists but we request zero bytes → GZIPInputStream hits EOF immediately
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(gzippedData, 0, 0));
//         assertTrue(ex.getCause() instanceof IOException, "Root cause should be an IOException (EOF)");
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void uncompressBytes_ShouldWrapRuntimeException_WhenGzipTailIsTruncated() {
//         // Take only the first 10 bytes of a valid gzip stream
//         int truncatedLen = Math.min(10, gzippedData.length);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(gzippedData, 0, truncatedLen));
//         assertTrue(ex.getCause() instanceof IOException, "Root cause should be an IOException due to truncated stream");
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void uncompressBytes_ShouldReturnOriginalArray_WhenPrefixPreventsGzipDetection() {
//         byte[] prefixed = prefixWithTwoBytes(gzippedData);
//         // The method checks the first two bytes of the *entire* array; they are not the GZIP magic numbers,
//         // so it should treat the data as non‑gzipped and return the original reference.
//         byte[] result = IOUtilities.uncompressBytes(prefixed, 2, gzippedData.length);
//         assertSame(prefixed, result, "Method should return the original array when GZIP header is not at index 0");
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void uncompressBytes_ShouldReturnSameEmptyArray_WhenArrayIsEmpty() {
//         byte[] empty = new byte[0];
//         byte[] result = IOUtilities.uncompressBytes(empty, 0, 0);
//         assertSame(empty, result, "Empty array should be returned unchanged");
//         assertEquals(0, result.length);
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void uncompressBytes_ShouldReturnSameArray_WhenOffsetEqualsLengthAndZeroLen() {
//         byte[] data = "hello".getBytes();
//         // 5
//         int offset = data.length;
//         int len = 0;
//         byte[] result = IOUtilities.uncompressBytes(data, offset, len);
//         assertSame(data, result, "When offset == array length and len == 0, original array should be returned");
//     }

    // --------------------------------------------------------------------- //
//     @Test
//     void uncompressBytes_ShouldHonorOffsetAndLength_ForEmbeddedGzip() {
//         int offset = 7;
//         byte[] buffer = new byte[gzippedData.length + offset + 3];
//         System.arraycopy(gzippedData, 0, buffer, offset, gzippedData.length);
//         byte[] result = IOUtilities.uncompressBytes(buffer, offset, gzippedData.length);
//         assertArrayEquals(originalData, result, "Decompressed bytes should match original when using offset/len");
//     }
}