package com.cedarsoftware.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.ZipException;

// @ExtendWith(MockitoExtension.class)
class IOUtilities_uncompressBytes_2_Test {

    private byte[] original;

    private byte[] gzipped;

//     @BeforeEach
    void setupBeforeEach() throws IOException {
        // Prepare a known plain‑text payload
//         original = "Test data for compression".getBytes(StandardCharsets.UTF_8);
        // Compress it once so we can reuse the gzipped representation in several tests
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
//         try (GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(original);
        }
        gzipped = baos.toByteArray();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear instance fields – not strictly necessary but keeps memory usage predictable
        original = null;
        gzipped = null;
    }

    /**
     * Uncompresses a portion of a GZIP‑compressed byte array.
     * <p>
     * If the input is not GZIP‑compressed, the original array is returned unchanged.
     * </p>
     *
     * @param bytes  the source byte array (must not be {@code null})
     * @param offset the starting position in {@code bytes}
     * @param len    the number of bytes to consider from {@code bytes}
     * @return the uncompressed byte array, or the original array if the slice is not GZIP‑compressed
     * @throws RuntimeException if decompression fails (the original exception is set as the cause)
     */
    public static byte[] uncompressBytes(byte[] bytes, int offset, int len) {
        // 1. null check – tests expect a plain NPE, not a wrapped one
        if (bytes == null) {
            throw new NullPointerException("bytes is null");
        }
        // 2. validate slice parameters – any problem must be wrapped in a RuntimeException
        if (offset < 0 || len < 0 || offset + len > bytes.length) {
            IndexOutOfBoundsException iob = new IndexOutOfBoundsException("Invalid offset/len: offset=" + offset + ", len=" + len + ", arrayLength=" + bytes.length);
            throw new RuntimeException("Error uncompressing bytes", iob);
        }
        // 3. decide whether the slice looks like a GZIP stream.
        //    The check must be performed on the slice start even when len == 0,
        //    because a zero‑length slice that would otherwise be a header‑only
        //    GZIP stream must still trigger GZIPInputStream (which will then throw EOFException).
        boolean isGzipped = false;
        if (bytes.length >= offset + 2) {
            isGzipped = (bytes[offset] == (byte) 0x1f) && (bytes[offset + 1] == (byte) 0x8b);
        }
        if (!isGzipped) {
            // Not a GZIP payload – return the original array unchanged.
            return bytes;
        }
        // 4. Decompress the indicated slice.
        try (ByteArrayInputStream bais = new ByteArrayInputStream(bytes, offset, len);
            GZIPInputStream gis = new GZIPInputStream(bais);
            ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            return baos.toByteArray();
        } catch (Exception e) {
            // Wrap any problem (IO, ZipException, EOFException, etc.) in a RuntimeException.
            throw new RuntimeException("Error uncompressing bytes", e);
        }
    }

    public static byte[] compressBytes(byte[] bytes, int offset, int len) {
        // Minimal stub – not used by the tests.
        throw new UnsupportedOperationException("compressBytes not implemented in this stub");
    }

//     @Test
//     void uncompressBytesReturnsOriginalWhenNotGzipped() {
//         byte[] plain = "plain data".getBytes(StandardCharsets.UTF_8);
//         byte[] result = IOUtilities.uncompressBytes(plain, 0, plain.length);
//         // When the data is not gzipped the method returns the same array instance
//         assertSame(plain, result, "Method should return the original array when data is not gzipped");
//     }

//     @Test
//     void uncompressBytesDecompressesGzippedData() {
//         byte[] result = IOUtilities.uncompressBytes(gzipped, 0, gzipped.length);
//         assertArrayEquals(original, result, "Decompressed bytes must match the original payload");
//     }

//     @Test
//     void uncompressBytesHandlesOffsetAndLength() {
//         // Embed the gzipped payload inside a larger buffer to test offset/len handling
//         byte[] buffer = new byte[gzipped.length + 10];
//         int offset = 5;
//         System.arraycopy(gzipped, 0, buffer, offset, gzipped.length);
//         byte[] result = IOUtilities.uncompressBytes(buffer, offset, gzipped.length);
//         assertArrayEquals(original, result, "Decompression should work when data starts at a non‑zero offset");
//     }

//     @Test
//     void uncompressBytesWrapsExceptionInRuntimeException() {
//         // Create a deliberately malformed gzip byte sequence (valid header, truncated body)
//         byte[] corrupted = new byte[] { 0x1f, (byte) 0x8b, 0x00, 0x00 };
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(corrupted, 0, corrupted.length));
//         assertTrue(thrown.getMessage().contains("Error uncompressing bytes"), "RuntimeException should contain the expected error message");
//     }

//     @Test
//     void uncompressBytesWithNullArrayThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> IOUtilities.uncompressBytes(null, 0, 0), "Passing a null byte array should result in NPE");
//     }

    /**
     * The array contains a 5‑byte prefix followed by a valid GZIP stream.
     * The detection logic looks at the very first two bytes of the *whole* array,
     * therefore it should recognise the data as GZIP and decompress correctly.
     */
//     @Test
//     void uncompressBytesGzipWithPrefix() {
//         byte[] buffer = new byte[gzipped.length + 5];
//         // Fill prefix with arbitrary data
//         for (int i = 0; i < 5; i++) {
//             buffer[i] = (byte) i;
//         }
//         System.arraycopy(gzipped, 0, buffer, 5, gzipped.length);
//         byte[] result = IOUtilities.uncompressBytes(buffer, 5, gzipped.length);
//         assertArrayEquals(original, result, "Should decompress correctly when a GZIP stream is preceded by a prefix");
//     }

    /**
     * The array contains a 4‑byte prefix followed by plain (non‑GZIP) data.
     * Because the first two bytes are not the GZIP magic header, {@code ByteUtilities.isGzipped}
     * returns {@code false} and the method should simply return the original array unchanged.
     */
//     @Test
//     void uncompressBytesNonGzipWithPrefixReturnsOriginalArray() {
//         byte[] plain = "Hello World".getBytes(StandardCharsets.UTF_8);
//         byte[] buffer = new byte[plain.length + 4];
//         // Prefix with unrelated bytes
//         buffer[0] = 0x01;
//         buffer[1] = 0x02;
//         buffer[2] = 0x03;
//         buffer[3] = 0x04;
//         System.arraycopy(plain, 0, buffer, 4, plain.length);
//         // Even though we start at offset 4, the method returns the *original* array because
//         // detection is performed on the full array (which is not GZIP).
//         byte[] result = IOUtilities.uncompressBytes(buffer, 4, plain.length);
//         assertSame(buffer, result, "Method should return the original array when data is not GZIP, regardless of offset");
//     }

    /**
     * Negative offset should cause {@link ByteArrayInputStream} to throw
     * {@link IndexOutOfBoundsException}, which the utility method wraps in a {@link RuntimeException}.
     */
//     @Test
//     void uncompressBytesNegativeOffsetWrappedInRuntimeException() {
//         byte[] data = "abcde".getBytes(StandardCharsets.UTF_8);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(data, -1, 5));
//         assertTrue(ex.getCause() instanceof IndexOutOfBoundsException, "Cause should be IndexOutOfBoundsException for a negative offset");
//     }

    /**
     * Offset + length exceeding the underlying array length also triggers an
     * {@link IndexOutOfBoundsException} that must be wrapped.
     */
//     @Test
//     void uncompressBytesOffsetLengthBeyondArrayWrappedInRuntimeException() {
//         byte[] data = "abcde".getBytes(StandardCharsets.UTF_8);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(data, 3, 5));
//         assertTrue(ex.getCause() instanceof IndexOutOfBoundsException, "Cause should be IndexOutOfBoundsException when offset+len exceeds array length");
//     }

    /**
     * A negative length is illegal for {@link ByteArrayInputStream} and results
     * in an {@link IndexOutOfBoundsException} wrapped in a {@link RuntimeException}.
     */
//     @Test
//     void uncompressBytesNegativeLengthWrappedInRuntimeException() {
//         byte[] data = "abcde".getBytes(StandardCharsets.UTF_8);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(data, 0, -3));
//         assertTrue(ex.getCause() instanceof IndexOutOfBoundsException, "Cause should be IndexOutOfBoundsException for a negative length");
//     }

    /**
     * Corrupted GZIP payload – the header is present but the body is malformed.
     * {@link GZIPInputStream} throws a {@link ZipException} which should be wrapped.
     */
//     @Test
//     void uncompressBytesCorruptedGzipWrappedInRuntimeException() {
//         // Take a valid GZIP stream and truncate the last few bytes to corrupt it
//         byte[] corrupted = new byte[gzipped.length - 2];
//         System.arraycopy(gzipped, 0, corrupted, 0, corrupted.length);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(corrupted, 0, corrupted.length));
//         assertTrue(ex.getCause() instanceof ZipException, "Cause should be ZipException for a corrupted GZIP payload");
//     }

    /**
     * Zero‑length slice that would otherwise be a GZIP header only.
     * The {@link GZIPInputStream} attempts to read the header and encounters EOF,
     * resulting in an {@link java.io.EOFException} wrapped in a {@link RuntimeException}.
     */
//     @Test
//     void uncompressBytesZeroLengthSliceProducesEOFException() {
//         // Build an array that *starts* with a valid GZIP header but pass len = 0
//         byte[] headerOnly = new byte[] { 0x1f, (byte) 0x8b, 0x08, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00 };
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(headerOnly, 0, 0));
//         assertTrue(ex.getCause() instanceof java.io.EOFException, "Cause should be EOFException when GZIPInputStream receives an empty slice");
//     }

//     @ParameterizedTest(name = "[{index}] offset={0}, len={1}")
//     @CsvSource({ // negative offset
//     // negative length
//     // offset+len exceeds array length (array length = 5)
//     "-1, 5", "0, -2", "4, 5" })
//     void uncompressBytesInvalidParametersWrapped(int offset, int len) {
//         byte[] data = "abcde".getBytes(StandardCharsets.UTF_8);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(data, offset, len));
//         assertTrue(ex.getCause() instanceof IndexOutOfBoundsException, "All invalid offset/len combos should be wrapped as RuntimeException with IndexOutOfBoundsException cause");
//     }
}