package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.zip.InflaterInputStream;
import java.util.zip.GZIPInputStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.security.SecureRandom;
import java.util.Random;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IOUtilities_compressBytes_Test {

    private static final String SAMPLE_TEXT = "The quick brown fox jumps over the lazy dog";

    /**
     * -----------------------------------------------------------------
     *  Helper method that uses java.util.zip.GZIPInputStream to reverse the
     *  compression performed by AdjustableGZIPOutputStream (which is a
     *  GZIP‑compatible stream).
     *  -----------------------------------------------------------------
     */
    private static byte[] uncompressGzip(byte[] compressed) throws IOException {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
            GZIPInputStream gzipIn = new GZIPInputStream(bais);
            ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[512];
            int read;
            while ((read = gzipIn.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            return baos.toByteArray();
        }
    }

    /**
     * -----------------------------------------------------------------
     *  Positive test – compress a non‑empty ByteArrayOutputStream and
     *  verify that the resulting bytes can be decompressed back to the
     *  original content.
     *  -----------------------------------------------------------------
     */
    @Test
    void testCompressBytes_successful() throws IOException {
        // GIVEN – original data
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write(SAMPLE_TEXT.getBytes());
        // AND – a container for the compressed result
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        // WHEN – the method under test is invoked
        IOUtilities.compressBytes(original, compressed);
        // THEN – some data must have been written
        byte[] compressedBytes = compressed.toByteArray();
        assertNotNull(compressedBytes);
        assertTrue(compressedBytes.length > 0, "Compressed output should not be empty");
        // AND – decompressing must yield the original bytes
        byte[] decompressed = uncompressGzip(compressedBytes);
        assertArrayEquals(original.toByteArray(), decompressed, "Decompressed data should match the original");
    }

    /**
     * -----------------------------------------------------------------
     *  Negative test – passing a null original stream should result in an
     *  exception (the exact type is implementation‑specific, but it must be
     *  a RuntimeException or its subclass).
     *  -----------------------------------------------------------------
     */
    @Test
    void testCompressBytes_nullOriginal_throws() {
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> IOUtilities.compressBytes(null, compressed), "compressBytes should throw when original stream is null");
        assertEquals("Original ByteArrayOutputStream cannot be null", ex.getMessage());
    }

    /**
     * -----------------------------------------------------------------
     *  Negative test – passing a null destination stream should result in
     *  an exception.
     *  -----------------------------------------------------------------
     */
    @Test
    void testCompressBytes_nullCompressed_throws() {
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.writeBytes(SAMPLE_TEXT.getBytes());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> IOUtilities.compressBytes(original, null), "compressBytes should throw when compressed stream is null");
        assertEquals("Compressed ByteArrayOutputStream cannot be null", ex.getMessage());
    }

    /**
     * -----------------------------------------------------------------
     *  Edge case – original stream is empty. The method must still emit a
     *  valid GZIP payload (header/footer) that decompresses to an empty array.
     *  -----------------------------------------------------------------
     */
    @Test
    void testCompressBytes_emptyOriginal() throws IOException {
        // no data written
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();
        assertNotNull(compressedBytes);
        assertTrue(compressedBytes.length > 0, "Even an empty payload must contain GZIP header/footer");
        byte[] decompressed = uncompressGzip(compressedBytes);
        assertArrayEquals(new byte[0], decompressed, "Decompressing an empty payload must yield an empty array");
    }

    /**
     * -----------------------------------------------------------------
     *  Same instance for both parameters. The method should still work and
     *  must not corrupt the original data stored inside the stream.
     *  -----------------------------------------------------------------
     */
    @Test
    void testCompressBytes_sameInstance() throws IOException {
        byte[] data = new byte[] { 0x10, 0x20, 0x30 };
        ByteArrayOutputStream shared = new ByteArrayOutputStream();
        shared.write(data);
        // Preserve a copy of the original bytes before compression
        byte[] before = shared.toByteArray();
        IOUtilities.compressBytes(shared, shared);
        // After compression the internal buffer of the stream now holds the GZIP payload.
        byte[] compressedBytes = shared.toByteArray();
        assertNotNull(compressedBytes);
        assertTrue(compressedBytes.length > 0, "Compressed payload should not be empty");
        // Decompress and verify the content matches the original data.
        byte[] decompressed = uncompressGzip(compressedBytes);
        assertArrayEquals(data, decompressed, "Decompressed data must equal the original bytes");
        // Verify that the original byte array we saved earlier is unchanged.
        assertArrayEquals(before, data, "The original byte array reference must remain unchanged");
    }

    /**
     * -----------------------------------------------------------------
     *  Large, highly compressible payload (1 MiB of 'a'). Verify round‑trip
     *  integrity and that the compressed size is significantly smaller.
     *  -----------------------------------------------------------------
     */
    @Test
    void testCompressBytes_largeCompressible() throws IOException {
        // 1 MiB
        int size = 1 * 1024 * 1024;
        ByteArrayOutputStream original = new ByteArrayOutputStream(size);
        for (int i = 0; i < size; i++) {
            original.write('a');
        }
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();
        assertTrue(compressedBytes.length < size / 2, "Compressed size should be considerably smaller than the original for repetitive data");
        byte[] decompressed = uncompressGzip(compressedBytes);
        assertArrayEquals(original.toByteArray(), decompressed, "Decompressed large payload must match the original");
    }

    /**
     * -----------------------------------------------------------------
     *  Random data (4 KB). The round‑trip must be lossless; compression may be
     *  larger than the input – we only assert equality after decompression.
     *  -----------------------------------------------------------------
     */
    @Test
    void testCompressBytes_randomData() throws IOException {
        byte[] random = new byte[4096];
        new SecureRandom().nextBytes(random);
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write(random);
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();
        assertNotNull(compressedBytes);
        assertTrue(compressedBytes.length > 0, "Compressed output should not be empty");
        byte[] decompressed = uncompressGzip(compressedBytes);
        assertArrayEquals(random, decompressed, "Decompressed random data must equal the original");
    }

    /**
     * -----------------------------------------------------------------
     *  Verify that the original stream's size remains unchanged after the call.
     *  -----------------------------------------------------------------
     */
    @Test
    void testCompressBytes_originalUnmodified() throws IOException {
        byte[] data = new byte[] { 0x01, 0x02, 0x03, 0x04, 0x05 };
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write(data);
        int originalSizeBefore = original.size();
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        assertEquals(originalSizeBefore, original.size(), "Original ByteArrayOutputStream size must remain unchanged after compression");
    }

    /**
     * -----------------------------------------------------------------
     *  Ensure the destination stream stays open after compression – we can
     *  write additional bytes and still decompress the original GZIP payload.
     *  -----------------------------------------------------------------
     */
    @Test
    void testCompressBytes_compressedStreamRemainsWritable() throws IOException {
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write(new byte[] { 0x01, 0x02 });
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        // Capture the GZIP payload before we add extra data
        byte[] gzipPayload = compressed.toByteArray();
        // Write an extra byte after the method returns – should not throw
        compressed.write(0xFF);
        // Decompress only the original payload (ignore the extra trailing byte)
        byte[] decompressed = uncompressGzip(gzipPayload);
        assertArrayEquals(original.toByteArray(), decompressed, "Decompressed data from the original payload must match the source");
    }
}
