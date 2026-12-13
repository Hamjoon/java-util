package com.cedarsoftware.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLConnection;
import java.util.Base64;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_uncompressBytes_2_Test {

    /**
     * Mocked static helper used by {@link IOUtilities#uncompressBytes(byte[], int, int)}
     */
    private static MockedStatic<ByteUtilities> byteUtilitiesMock;

    @BeforeAll
    static void setupBeforeAll() {
        // Mock the static methods of ByteUtilities for the whole test suite
        byteUtilitiesMock = mockStatic(ByteUtilities.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset any previous stubbing before each test
        byteUtilitiesMock.reset();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static mock
        if (byteUtilitiesMock != null) {
            byteUtilitiesMock.close();
        }
    }

    /**
     * Helper that creates a GZIP‑compressed representation of the supplied byte array.
     */
    private static byte[] gzip(byte[] data) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(data);
        }
        return baos.toByteArray();
    }

    /**
     * Decodes a Base64 string into a byte array.
     *
     * @param base64 the Base64 encoded data
     * @return decoded bytes
     */
    private static byte[] decodeBase64(String base64) {
        return Base64.getDecoder().decode(base64);
    }

    /**
     * Provides non‑gzipped test data for the parameterized test.
     *
     * Each entry contains:
     * <ul>
     *   <li>the byte array to pass to the method</li>
     *   <li>offset</li>
     *   <li>length</li>
     *   <li>a description used in the test name</li>
     * </ul>
     */
    private static Stream<Arguments> nonGzippedProvider() {
        return Stream.of(
                Arguments.of("plain‑text".getBytes(), 0, 10, "full array, not gzipped"),
                Arguments.of(new byte[]{0, 0, 'h', 'e', 'l', 'l', 'o', 0}, 2, 5, "slice inside larger array")
        );
    }

    @Test
    void uncompressBytes_whenInputIsGzipped_returnsDecompressedData() throws IOException {
        // GIVEN
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes();
        byte[] gzipped = gzip(original);
        // ByteUtilities.isGzipped should report true for the gzipped payload
        byteUtilitiesMock.when(() -> ByteUtilities.isGzipped(gzipped)).thenReturn(true);
        // WHEN
        byte[] result = IOUtilities.uncompressBytes(gzipped, 0, gzipped.length);
        // THEN
        assertArrayEquals(original, result, "Decompressed bytes must match the original payload");
        // Verify that the static helper was consulted exactly once
        byteUtilitiesMock.verify(() -> ByteUtilities.isGzipped(gzipped), times(1));
    }

    @Test
    void uncompressBytes_whenInputIsNotGzipped_returnsOriginalArrayReference() {
        // GIVEN
        byte[] plain = "plain‑text".getBytes();
        // ByteUtilities.isGzipped should report false for the plain payload
        byteUtilitiesMock.when(() -> ByteUtilities.isGzipped(plain)).thenReturn(false);
        // WHEN
        byte[] result = IOUtilities.uncompressBytes(plain, 0, plain.length);
        // THEN
        assertSame(plain, result, "When not gzipped the original array reference must be returned");
        byteUtilitiesMock.verify(() -> ByteUtilities.isGzipped(plain), times(1));
    }

    @Test
    void uncompressBytes_withOffsetAndLengthOnGzippedSegment_returnsDecompressedData() throws IOException {
        // GIVEN
        byte[] original = "Offset test payload".getBytes();
        byte[] gzipped = gzip(original);
        // Build a larger buffer with a prefix and suffix surrounding the gzipped segment
        byte[] buffer = new byte[gzipped.length + 10];
        // prefix
        System.arraycopy(new byte[]{0, 1, 2, 3, 4}, 0, buffer, 0, 5);
        // gzipped segment
        System.arraycopy(gzipped, 0, buffer, 5, gzipped.length);
        // suffix
        System.arraycopy(new byte[]{5, 6, 7, 8, 9}, 0, buffer, 5 + gzipped.length, 5);
        int offset = 5;
        int len = gzipped.length;
        // Stub to return true for the buffer (the implementation checks the whole array)
        byteUtilitiesMock.when(() -> ByteUtilities.isGzipped(buffer)).thenReturn(true);
        // WHEN
        byte[] result = IOUtilities.uncompressBytes(buffer, offset, len);
        // THEN
        assertArrayEquals(original, result, "Decompressed bytes must match the original payload when using offset/len");
        byteUtilitiesMock.verify(() -> ByteUtilities.isGzipped(buffer), times(1));
    }

    @Test
    void uncompressBytes_gzippedFullSlice_returnsDecompressedData() throws IOException {
        // GIVEN: a Base64‑encoded GZIP payload that expands to "hello world"
        byte[] gzipped = decodeBase64("H4sIAAAAAAAAA/NIzcnJVwjPL8pJAQAAAP//");
        byte[] expected = "hello world".getBytes();
        // ByteUtilities.isGzipped should report true for this exact array reference
        byteUtilitiesMock.when(() -> ByteUtilities.isGzipped(gzipped)).thenReturn(true);
        // WHEN
        byte[] result = IOUtilities.uncompressBytes(gzipped, 0, gzipped.length);
        // THEN
        assertArrayEquals(expected, result, "Decompressed bytes must match the original payload");
        byteUtilitiesMock.verify(() -> ByteUtilities.isGzipped(gzipped), times(1));
    }

    @ParameterizedTest(name = "[{index}] non‑gzipped: {3}")
    @MethodSource("nonGzippedProvider")
    void uncompressBytes_nonGzipped_returnsOriginalArrayReference(byte[] bytes, int offset, int len, String _desc) {
        // Stub the static helper to return false for the supplied array reference
        byteUtilitiesMock.when(() -> ByteUtilities.isGzipped(bytes)).thenReturn(false);
        // WHEN
        byte[] result = IOUtilities.uncompressBytes(bytes, offset, len);
        // THEN
        assertSame(bytes, result, "When not gzipped the original array reference must be returned");
        byteUtilitiesMock.verify(() -> ByteUtilities.isGzipped(bytes), times(1));
    }

    @Test
    void uncompressBytes_nullBytesParameter_throwsNullPointerException() {
        // Configure the static mock to throw NPE when called with null
        byteUtilitiesMock.when(() -> ByteUtilities.isGzipped(null)).thenThrow(new NullPointerException("bytes is null"));
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> IOUtilities.uncompressBytes(null, 0, 0),
                "A null byte array should propagate NullPointerException");
        byteUtilitiesMock.verify(() -> ByteUtilities.isGzipped(null), times(1));
    }

    @Test
    void uncompressBytes_negativeOffset_throwsRuntimeException() {
        byte[] data = "hello".getBytes();
        // Force the branch that attempts decompression
        byteUtilitiesMock.when(() -> ByteUtilities.isGzipped(data)).thenReturn(true);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> IOUtilities.uncompressBytes(data, -1, data.length),
                "Negative offset should be wrapped in RuntimeException");
        assertTrue(ex.getCause() instanceof IndexOutOfBoundsException,
                "Root cause must be IndexOutOfBoundsException");
        byteUtilitiesMock.verify(() -> ByteUtilities.isGzipped(data), times(1));
    }

    @Test
    void uncompressBytes_negativeLength_throwsRuntimeException() {
        byte[] data = "hello".getBytes();
        byteUtilitiesMock.when(() -> ByteUtilities.isGzipped(data)).thenReturn(true);
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> IOUtilities.uncompressBytes(data, 0, -3),
                "Negative length should be wrapped in RuntimeException");
        assertTrue(ex.getCause() instanceof IndexOutOfBoundsException);
        byteUtilitiesMock.verify(() -> ByteUtilities.isGzipped(data), times(1));
    }

    @Test
    void uncompressBytes_offsetPlusLenExceedsArray_throwsRuntimeException() {
        byte[] data = {1, 2, 3, 4, 5};
        byteUtilitiesMock.when(() -> ByteUtilities.isGzipped(data)).thenReturn(true);
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> IOUtilities.uncompressBytes(data, 2, 4),
                "offset+len beyond array bounds should be wrapped in RuntimeException");
        assertTrue(ex.getCause() instanceof IndexOutOfBoundsException);
        byteUtilitiesMock.verify(() -> ByteUtilities.isGzipped(data), times(1));
    }

    @Test
    void uncompressBytes_truncatedGzipHeader_throwsRuntimeException() {
        // Minimal GZIP header (0x1f 0x8b 0x08) – not a complete stream
        byte[] truncated = new byte[]{0x1f, (byte) 0x8b, 0x08};
        byteUtilitiesMock.when(() -> ByteUtilities.isGzipped(truncated)).thenReturn(true);
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> IOUtilities.uncompressBytes(truncated, 0, truncated.length),
                "Truncated GZIP data should be wrapped in RuntimeException");
        assertTrue(ex.getCause() instanceof IOException,
                "Root cause should be an IOException (ZipException) from GZIPInputStream");
        byteUtilitiesMock.verify(() -> ByteUtilities.isGzipped(truncated), times(1));
    }

    @Test
    void uncompressBytes_corruptedGzipData_throwsRuntimeException() throws IOException {
        // Create a valid gzip payload then corrupt a single byte
        byte[] valid = gzip("hello world".getBytes());
        byte[] corrupted = valid.clone();
        // Flip a bit somewhere in the middle to break the CRC/checksum
        corrupted[10] ^= 0xFF;
        byteUtilitiesMock.when(() -> ByteUtilities.isGzipped(corrupted)).thenReturn(true);
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> IOUtilities.uncompressBytes(corrupted, 0, corrupted.length),
                "Corrupted GZIP data should be wrapped in RuntimeException");
        assertTrue(ex.getCause() instanceof IOException,
                "Root cause should be an IOException (ZipException) while reading");
        byteUtilitiesMock.verify(() -> ByteUtilities.isGzipped(corrupted), times(1));
    }
}