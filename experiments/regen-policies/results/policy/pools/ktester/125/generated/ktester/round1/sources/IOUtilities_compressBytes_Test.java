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

@ExtendWith(MockitoExtension.class)
class IOUtilities_compressBytes_Test {

    private static final String SAMPLE_TEXT = "This is a sample string used for compression testing.";

    private ByteArrayOutputStream original;

    private ByteArrayOutputStream compressed;

    /**
     * ByteArrayOutputStream that throws an IOException from writeTo(...).
     */
    private static class FailingWriteToByteArrayOutputStream extends ByteArrayOutputStream {

        @Override
        public void writeTo(OutputStream out) throws IOException {
            throw new IOException("original write failed");
        }
    }

    /**
     * ByteArrayOutputStream that throws an IOException from write(byte[],int,int).
     * The overridden method in {@link ByteArrayOutputStream} does not declare
     * {@code throws IOException}, therefore we cannot add a checked exception
     * to the signature.  To still propagate an {@link IOException} we use a
     * “sneaky‑throw” technique that throws the checked exception without
     * declaring it.
     */
    private static class FailingWriteByteArrayOutputStream extends ByteArrayOutputStream {

        @Override
        public synchronized void write(byte[] b, int off, int len) {
            // Throw the IOException without declaring it.
            sneakyThrow(new IOException("compressed write failed"));
        }
    }

    /**
     * ByteArrayOutputStream that throws an IOException from flush().
     */
    private static class FailingFlushByteArrayOutputStream extends ByteArrayOutputStream {

        @Override
        public void flush() throws IOException {
            throw new IOException("compressed flush failed");
        }
    }

    /**
     * ByteArrayOutputStream that throws an IOException from close().
     */
    private static class FailingCloseByteArrayOutputStream extends ByteArrayOutputStream {

        @Override
        public void close() throws IOException {
            throw new IOException("compressed close failed");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        original = new ByteArrayOutputStream();
        compressed = new ByteArrayOutputStream();
        original.writeBytes(SAMPLE_TEXT.getBytes());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent.
        original = null;
        compressed = null;
    }

    private static Stream<byte[]> normalPayloadProvider() {
        // Small payload
        byte[] small = new byte[] { 10, 20, 30, 40, 50 };
        // Large payload – 1 MiB of random data
        byte[] large = new byte[1 * 1024 * 1024];
        new Random(12345).nextBytes(large);
        return Stream.of(small, large);
    }

    @Test
    void compressBytes_producesGzipDataThatCanBeDecompressed() throws IOException {
        // Act
        IOUtilities.compressBytes(original, compressed);
        // Assert – decompress the result and compare with the original bytes.
        byte[] compressedBytes = compressed.toByteArray();
        assertTrue(compressedBytes.length > 0, "Compressed output should not be empty");
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(compressedBytes));
            ByteArrayOutputStream decompressed = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int read;
            while ((read = gis.read(buffer)) != -1) {
                decompressed.write(buffer, 0, read);
            }
            assertArrayEquals(original.toByteArray(), decompressed.toByteArray(), "Decompressed bytes must match the original content");
        }
    }

    @Test
    void compressBytes_nullOriginal_throwsNullPointerException() {
        // Arrange
        ByteArrayOutputStream nullOriginal = null;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> IOUtilities.compressBytes(nullOriginal, compressed));
    }

    @Test
    void compressBytes_nullCompressed_throwsNullPointerException() {
        // Arrange
        ByteArrayOutputStream nullCompressed = null;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> IOUtilities.compressBytes(original, nullCompressed));
    }

    @ParameterizedTest
    @MethodSource("normalPayloadProvider")
    void compressBytes_normalInput_decompressesToOriginal(byte[] payload) throws IOException {
        // Arrange
        original.reset();
        original.write(payload);
        compressed.reset();
        // Act
        IOUtilities.compressBytes(original, compressed);
        // Assert – decompress and compare
        byte[] compressedBytes = compressed.toByteArray();
        assertTrue(compressedBytes.length > 0, "Compressed output should not be empty");
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(compressedBytes));
            ByteArrayOutputStream decompressed = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = gis.read(buffer)) != -1) {
                decompressed.write(buffer, 0, read);
            }
            assertArrayEquals(payload, decompressed.toByteArray(), "Decompressed payload must equal the original");
        }
    }

    @Test
    void compressBytes_emptyOriginal_producesValidGzip() throws IOException {
        // Arrange
        // zero bytes
        original.reset();
        compressed.reset();
        // Act
        IOUtilities.compressBytes(original, compressed);
        // Assert – decompress should yield empty array
        byte[] compressedBytes = compressed.toByteArray();
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(compressedBytes));
            ByteArrayOutputStream decompressed = new ByteArrayOutputStream()) {
            // should be -1 immediately
            int read = gis.read();
            assertEquals(-1, read, "GZIP stream of empty payload should contain no data");
            assertEquals(0, decompressed.size(), "Decompressed size must be zero");
        }
    }

    @Test
    void compressBytes_preExistingCompressedData_appendsGzipBlock() throws IOException {
        // Arrange
        byte[] preExisting = new byte[] { 9, 9, 9 };
        compressed.write(preExisting);
        original.reset();
        original.write(new byte[] { 5, 6, 7, 8 });
        // Act
        IOUtilities.compressBytes(original, compressed);
        // Assert – the first three bytes are untouched
        byte[] all = compressed.toByteArray();
        assertArrayEquals(preExisting, java.util.Arrays.copyOfRange(all, 0, preExisting.length), "Pre‑existing bytes must remain unchanged");
        // Decompress starting after the pre‑existing bytes
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(all, preExisting.length, all.length - preExisting.length));
            ByteArrayOutputStream decompressed = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[256];
            int read;
            while ((read = gis.read(buffer)) != -1) {
                decompressed.write(buffer, 0, read);
            }
            assertArrayEquals(new byte[] { 5, 6, 7, 8 }, decompressed.toByteArray(), "Decompressed data after the pre‑existing bytes must match original");
        }
    }

    @Test
    void compressBytes_sameStreamInstance_writesOriginalThenGzip() throws IOException {
        // Arrange
        ByteArrayOutputStream both = new ByteArrayOutputStream();
        byte[] data = new byte[] { 11, 22, 33 };
        // now both contains the original bytes
        both.write(data);
        // Act – use the same instance for original and compressed
        IOUtilities.compressBytes(both, both);
        // Assert – first part must be the original data
        byte[] all = both.toByteArray();
        assertEquals(data.length, 3);
        assertArrayEquals(data, java.util.Arrays.copyOfRange(all, 0, data.length), "The beginning of the stream must still contain the original bytes");
        // Decompress the GZIP block that follows the original bytes
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(all, data.length, all.length - data.length));
            ByteArrayOutputStream decompressed = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[64];
            int read;
            while ((read = gis.read(buffer)) != -1) {
                decompressed.write(buffer, 0, read);
            }
            assertArrayEquals(data, decompressed.toByteArray(), "Decompressed GZIP block must equal the original data");
        }
    }

    @Test
    void compressBytes_incompressibleData_outputNotSmallerButValid() throws IOException {
        // Arrange – 1000 random bytes (high entropy)
        byte[] random = new byte[1000];
        new Random(98765).nextBytes(random);
        original.reset();
        original.write(random);
        compressed.reset();
        // Act
        IOUtilities.compressBytes(original, compressed);
        // Assert – size should be >= original size (compression may increase)
        assertTrue(compressed.size() >= original.size(), "Compressed size should be >= original size for incompressible data");
        // Decompress and verify integrity
        byte[] compressedBytes = compressed.toByteArray();
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(compressedBytes));
            ByteArrayOutputStream decompressed = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[256];
            int read;
            while ((read = gis.read(buffer)) != -1) {
                decompressed.write(buffer, 0, read);
            }
            assertArrayEquals(random, decompressed.toByteArray(), "Decompressed data must match the original random payload");
        }
    }

    @Test
    void compressBytes_originalWriteThrowsIOException_propagatesException()throws Exception {
        // Arrange
        ByteArrayOutputStream failingOriginal = new FailingWriteToByteArrayOutputStream();
        // content is irrelevant
        failingOriginal.write(new byte[] { 1, 2, 3 });
        compressed.reset();
        // Act & Assert
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.compressBytes(failingOriginal, compressed));
        assertEquals("original write failed", ex.getMessage(), "Exception message must match the one thrown by the original stream");
    }

    @Test
    void compressBytes_compressedWriteThrowsIOException_propagatesException()throws Exception {
        // Arrange
        original.reset();
        original.write(new byte[] { 1, 2, 3, 4 });
        ByteArrayOutputStream failingCompressed = new FailingWriteByteArrayOutputStream();
        // Act & Assert
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.compressBytes(original, failingCompressed));
        assertEquals("compressed write failed", ex.getMessage(), "Exception message must match the one thrown by the compressed stream");
    }

    @Test
    void compressBytes_compressedFlushThrowsIOException_propagatesException()throws Exception {
        // Arrange
        original.reset();
        original.write(new byte[] { 5, 6, 7 });
        ByteArrayOutputStream failingCompressed = new FailingFlushByteArrayOutputStream();
        // Act & Assert
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.compressBytes(original, failingCompressed));
        assertEquals("compressed flush failed", ex.getMessage(), "Exception message must match the one thrown by the flush operation");
    }

    @Test
    void compressBytes_compressedCloseThrowsIOException_propagatesException()throws Exception {
        // Arrange
        original.reset();
        original.write(new byte[] { 8, 9, 10 });
        ByteArrayOutputStream failingCompressed = new FailingCloseByteArrayOutputStream();
        // Act & Assert
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.compressBytes(original, failingCompressed));
        assertEquals("compressed close failed", ex.getMessage(), "Exception message must match the one thrown by the close operation");
    }

    /**
     * Sneaky‑throw helper that allows us to throw a checked exception without
     * declaring it in the method signature.
     *
     * @param t the throwable to throw
     */
    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void sneakyThrow(Throwable t) throws T {
        // rely on type erasure to bypass compile‑time checking
        throw (T) t;
    }
}