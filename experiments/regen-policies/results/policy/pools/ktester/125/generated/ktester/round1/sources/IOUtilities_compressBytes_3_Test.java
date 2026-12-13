package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.zip.GZIPInputStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.Random;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class IOUtilities_compressBytes_3_Test {

    private FastByteArrayOutputStream original;

    private FastByteArrayOutputStream compressed;

    /**
     * A FastByteArrayOutputStream that throws IOException on write().
     */
    private static class WriteFailingStream extends FastByteArrayOutputStream {

        @Override
        public synchronized void write(byte[] b, int off, int len) {
            // The method signature cannot declare IOException because the superclass does not.
            // Throw a RuntimeException that wraps the IOException; the utility method under test
            // is expected to translate this into an IOException.
            throw new RuntimeException(new IOException("forced write failure"));
        }
    }

    /**
     * A FastByteArrayOutputStream that throws IOException on close().
     */
    private static class CloseFailingStream extends FastByteArrayOutputStream {

        @Override
        public void close() throws IOException {
            throw new IOException("forced close failure");
        }
    }

    /**
     * A stream that tracks whether it has been closed and rejects further writes.
     */
    private static class CloseTrackingStream extends FastByteArrayOutputStream {

        private boolean closed = false;

        @Override
        public void close() throws IOException {
            super.close();
            closed = true;
        }

        @Override
        public synchronized void write(int b) {
            if (closed) {
                throw new RuntimeException("stream already closed");
            }
            super.write(b);
        }

        @Override
        public synchronized void write(byte[] b, int off, int len) {
            if (closed) {
                throw new RuntimeException("stream already closed");
            }
            super.write(b, off, len);
        }
    }

    /**
     * Stream whose toByteArray() throws a RuntimeException.
     */
    private static class ToByteArrayFailingStream extends FastByteArrayOutputStream {

        @Override
        public byte[] toByteArray() {
            throw new RuntimeException("toByteArray failure");
        }
    }

    /**
     * Stream whose size() throws a RuntimeException.
     */
    private static class SizeFailingStream extends FastByteArrayOutputStream {

        @Override
        public int size() {
            throw new RuntimeException("size failure");
        }
    }

    /**
     * Stream where toByteArray() returns a shorter array than size().
     */
    private static class MismatchedLengthStream extends FastByteArrayOutputStream {

        @Override
        public byte[] toByteArray() {
            // always 2 bytes
            return new byte[2];
        }

        @Override
        public int size() {
            // claims 5 bytes
            return 5;
        }
    }

    /**
     * Stream where size() returns a negative number.
     */
    private static class NegativeSizeStream extends FastByteArrayOutputStream {

        @Override
        public int size() {
            return -1;
        }

        @Override
        public byte[] toByteArray() {
            return new byte[0];
        }
    }

    /**
     * Stream whose flush() throws IOException.
     */
    private static class FlushFailingStream extends FastByteArrayOutputStream {

        @Override
        public void flush() throws IOException {
            throw new IOException("forced flush failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh streams for each test.
        original = new FastByteArrayOutputStream();
        compressed = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        original = null;
        compressed = null;
    }

    /**
     * Helper that inflates a GZIP‑compressed byte array using JDK utilities.
     */
    private static byte[] decompressGzip(byte[] gzipped) throws IOException {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(gzipped);
            GZIPInputStream gzipIn = new GZIPInputStream(bais)) {
            // Read all bytes from the GZIPInputStream.
            byte[] buffer = new byte[1024];
            int read;
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            while ((read = gzipIn.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        }
    }

    /**
     * Generates a byte array of the given length filled with random data.
     */
    private static byte[] randomBytes(int length) {
        byte[] data = new byte[length];
        new Random(0xDEADBEEF).nextBytes(data);
        return data;
    }

    /**
     * Generates a byte array consisting of a repeating pattern.
     */
    private static byte[] repeatingPattern(int length, byte[] pattern) {
        byte[] out = new byte[length];
        for (int i = 0; i < length; i++) {
            out[i] = pattern[i % pattern.length];
        }
        return out;
    }

    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(Arguments.of("Hello World".getBytes()), Arguments.of(randomBytes(10 * 1024)));
    }

    /**
     * Verify that a non‑empty byte array is correctly compressed and can be
     * decompressed back to the original content.
     */
    @Test
    void compressAndDecompressNonEmptyData() throws IOException {
        // GIVEN
        String payload = "The quick brown fox jumps over the lazy dog";
        original.write(payload.getBytes());
        // WHEN
        IOUtilities.compressBytes(original, compressed);
        // THEN
        // The compressed stream should contain data (GZIP header etc.).
        assertTrue(compressed.size() > 0, "Compressed output should not be empty");
        // Decompress using standard JDK GZIPInputStream and compare.
        byte[] decompressed = decompressGzip(compressed.toByteArray());
        assertArrayEquals(payload.getBytes(), decompressed, "Decompressed bytes must match the original payload");
    }

    /**
     * Verify that compressing an empty stream produces a valid GZIP stream
     * that can be decompressed to an empty byte array.
     */
    @Test
    void compressAndDecompressEmptyData() throws IOException {
        // GIVEN – original is empty (no write)
        // WHEN
        IOUtilities.compressBytes(original, compressed);
        // THEN
        assertTrue(compressed.size() > 0, "Even an empty payload should produce GZIP header");
        byte[] decompressed = decompressGzip(compressed.toByteArray());
        assertEquals(0, decompressed.length, "Decompressed empty payload should have length 0");
    }

    @Test
    void compressBytes_nullOriginal_throwsNPE() {
        FastByteArrayOutputStream nullOriginal = null;
        assertThrows(NullPointerException.class, () -> IOUtilities.compressBytes(nullOriginal, compressed), "Passing a null original stream must throw NullPointerException");
    }

    @Test
    void compressBytes_nullCompressed_throwsNPE()throws Exception {
        FastByteArrayOutputStream nullCompressed = null;
        original.write("data".getBytes());
        assertThrows(NullPointerException.class, () -> IOUtilities.compressBytes(original, nullCompressed), "Passing a null compressed stream must throw NullPointerException");
    }

    @Test
    void compressBytes_underlyingWriteThrowsIOException()throws Exception {
        original.write("test".getBytes());
        compressed = new WriteFailingStream();
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.compressBytes(original, compressed), "IOException from underlying write must be propagated");
        assertTrue(ex.getMessage().contains("forced write failure"));
    }

    @Test
    void compressBytes_underlyingCloseThrowsIOException()throws Exception {
        original.write("test".getBytes());
        compressed = new CloseFailingStream();
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.compressBytes(original, compressed), "IOException from underlying close must be propagated");
        assertTrue(ex.getMessage().contains("forced close failure"));
    }

    @Test
    void compressBytes_compressedStreamIsClosedAfterMethod() throws IOException {
        original.write("abc".getBytes());
        CloseTrackingStream tracking = new CloseTrackingStream();
        IOUtilities.compressBytes(original, tracking);
        // Any further write must fail.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> tracking.write('x'), "Writing to a closed compressed stream should fail");
        assertTrue(ex.getMessage().contains("already closed"));
    }

    @Test
    void compressBytes_targetAlreadyClosed_throwsIOException() throws IOException {
        original.write("abc".getBytes());
        CloseTrackingStream tracking = new CloseTrackingStream();
        // pre‑close
        tracking.close();
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.compressBytes(original, tracking), "Calling compressBytes on an already‑closed target must raise IOException");
        // The exact message depends on DeflaterOutputStream implementation; we only assert the type.
    }

    @Test
    void compressBytes_originalStreamNotModified() throws IOException {
        byte[] data = "Immutable Test".getBytes();
        original.write(data);
        int originalSizeBefore = original.size();
        byte[] originalBytesBefore = original.toByteArray();
        IOUtilities.compressBytes(original, compressed);
        assertEquals(originalSizeBefore, original.size(), "Original stream size must remain unchanged after compression");
        assertArrayEquals(originalBytesBefore, original.toByteArray(), "Original stream content must remain unchanged after compression");
    }

    @Test
    void compressBytes_singleBytePayload() throws IOException {
        original.write(new byte[] { 0x00 });
        IOUtilities.compressBytes(original, compressed);
        assertTrue(compressed.size() > 0, "Compressed output must not be empty");
        byte[] decompressed = decompressGzip(compressed.toByteArray());
        assertArrayEquals(new byte[] { 0x00 }, decompressed, "Decompressed single byte must match original");
    }

    @Test
    void compressBytes_largeHighlyCompressiblePayload() throws IOException {
        byte[] pattern = "ABCD".getBytes();
        // 2 MiB
        byte[] data = repeatingPattern(2 * 1024 * 1024, pattern);
        original.write(data);
        IOUtilities.compressBytes(original, compressed);
        assertTrue(compressed.size() < data.length, "Compressed size should be significantly smaller for highly compressible data");
        byte[] decompressed = decompressGzip(compressed.toByteArray());
        assertArrayEquals(data, decompressed, "Decompressed data must equal the original 2 MiB payload");
    }

    @Test
    void compressBytes_largeIncompressiblePayload() throws IOException {
        // 1 MiB random
        byte[] data = randomBytes(1 * 1024 * 1024);
        original.write(data);
        IOUtilities.compressBytes(original, compressed);
        // For random data the compressed size is usually >= original size (plus header)
        assertTrue(compressed.size() >= data.length, "Compressed size should be >= original for incompressible data");
        byte[] decompressed = decompressGzip(compressed.toByteArray());
        assertArrayEquals(data, decompressed, "Decompressed random data must match the original");
    }

    @Test
    void compressBytes_utf8MultiByteCharacters() throws IOException {
        // Japanese "Hello World"
        String utf8 = "こんにちは世界";
        byte[] payload = utf8.getBytes("UTF-8");
        original.write(payload);
        IOUtilities.compressBytes(original, compressed);
        byte[] decompressed = decompressGzip(compressed.toByteArray());
        assertArrayEquals(payload, decompressed, "Decompressed UTF‑8 bytes must match the original multi‑byte sequence");
    }

    @Test
    void compressBytes_originalToByteArrayThrowsRuntimeException()throws Exception {
        original = new ToByteArrayFailingStream();
        original.write("irrelevant".getBytes());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(original, compressed), "RuntimeException from original.toByteArray() must propagate");
        assertTrue(ex.getMessage().contains("toByteArray failure"));
    }

    @Test
    void compressBytes_originalSizeThrowsRuntimeException()throws Exception {
        original = new SizeFailingStream();
        original.write("irrelevant".getBytes());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.compressBytes(original, compressed), "RuntimeException from original.size() must propagate");
        assertTrue(ex.getMessage().contains("size failure"));
    }

    @Test
    void compressBytes_sizeExceedsArrayLength_throwsIndexOutOfBoundsException() {
        original = new MismatchedLengthStream();
        // No need to write anything; the overridden methods control the values.
        assertThrows(IndexOutOfBoundsException.class, () -> IOUtilities.compressBytes(original, compressed), "When reported size > actual array length, an IndexOutOfBoundsException must be thrown");
    }

    @Test
    void compressBytes_negativeSize_throwsIndexOutOfBoundsException() {
        original = new NegativeSizeStream();
        assertThrows(IndexOutOfBoundsException.class, () -> IOUtilities.compressBytes(original, compressed), "Negative size must cause an IndexOutOfBoundsException");
    }

    @Test
    void compressBytes_flushThrowsIOException()throws Exception {
        original.write("flush-test".getBytes());
        compressed = new FlushFailingStream();
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.compressBytes(original, compressed), "IOException from compressed.flush() must propagate");
        assertTrue(ex.getMessage().contains("forced flush failure"));
    }

    @ParameterizedTest(name = "compressBytes normal operation with payload size {index}")
    @MethodSource("normalOperationProvider")
    void compressBytes_normalOperation(byte[] payload) throws IOException {
        original.write(payload);
        IOUtilities.compressBytes(original, compressed);
        assertTrue(compressed.size() > 0, "Compressed output must not be empty");
        byte[] decompressed = decompressGzip(compressed.toByteArray());
        assertArrayEquals(payload, decompressed, "Decompressed payload must equal the original");
    }
}