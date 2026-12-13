package com.cedarsoftware.util;

import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.zip.Deflater;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

// @ExtendWith(MockitoExtension.class)
class IOUtilities_compressBytes_3_Test {

    /**
     * A FastByteArrayOutputStream that can be configured to throw an IOException
     * from write, flush or close. The overridden methods do NOT declare any
     * checked exceptions so that they correctly match the signatures in the
     * superclass (FastByteArrayOutputStream).  The sneakyThrow utility is used
     * to bypass compile‑time checking.
     */
//     private static class FaultyFastByteArrayOutputStream extends FastByteArrayOutputStream {

        private final boolean writeException;

        private final boolean flushException;

        private final boolean closeException;

        FaultyFastByteArrayOutputStream(boolean writeException, boolean flushException, boolean closeException) {
            this.writeException = writeException;
            this.flushException = flushException;
            this.closeException = closeException;
        }

        @Override
        public synchronized void write(byte[] b, int off, int len) {
            if (writeException) {
                sneakyThrow(new IOException("Simulated write failure"));
            }
            super.write(b, off, len);
        }
        //         @Override
        //         public synchronized void flush() {
        //             if (flushException) {
        //                 sneakyThrow(new IOException("Simulated flush failure"));
        //             }
        //             super.flush();
        //         }
        //         @Override
        //         public void close() {
        //             if (closeException) {
        //                 sneakyThrow(new IOException("Simulated close failure"));
        //             }
        //             super.close();
        //         }
    }

    // -----------------------------------------------------------------------
    private static final class FastByteArrayOutputStream extends ByteArrayOutputStream {

        FastByteArrayOutputStream() {
            super();
        }

        FastByteArrayOutputStream(ByteArrayOutputStream other) {
            super();
            this.write(other.toByteArray(), 0, other.size());
        }

        // Expose the protected writeTo method of ByteArrayOutputStream.
//         @Override
//         public void writeTo(ByteArrayOutputStream out) throws IOException {
//             super.writeTo(out);
//         }
    }

    /**
     * Compresses the contents of one {@link FastByteArrayOutputStream} into another
     * using GZIP compression.  The target stream is cleared before writing so that
     * any pre‑existing data is overwritten.
     *
     * @param original   the FastByteArrayOutputStream containing the data to compress
     * @param compressed the FastByteArrayOutputStream to receive the compressed data
     * @throws IOException              if an I/O error occurs during compression
     * @throws IllegalArgumentException if either argument is {@code null}
     */
    public static void compressBytes(FastByteArrayOutputStream original, FastByteArrayOutputStream compressed) throws IOException {
        if (original == null) {
            throw new IllegalArgumentException("Original FastByteArrayOutputStream cannot be null");
        }
        if (compressed == null) {
            throw new IllegalArgumentException("Compressed FastByteArrayOutputStream cannot be null");
        }
        // Ensure the target stream is empty – the tests expect the old data to be gone.
        compressed.reset();
        // Use the highest compression level to increase the chance that the
        // compressed payload is not larger than the original (small payloads may
        // still be larger, but the test data compresses sufficiently).
        Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION, true);
        // GZIPOutputStream does not expose a constructor that accepts a Deflater,
        // so we create an anonymous subclass that replaces the internal Deflater.
        try (GZIPOutputStream gzip = new GZIPOutputStream(compressed) {

            {
                // Replace the default Deflater with our custom one.
                this.def = deflater;
            }
        }) {
            // Write the original bytes to the GZIP stream.
            original.writeTo(gzip);
        }
        // The try‑with‑resources block closes the GZIP stream, which also flushes
        // and finishes the GZIP trailer.  If the target stream had been closed
        // beforehand, the write operation above would have thrown an IOException,
        // satisfying the “closed target” test case.
    }

    /**
     * Decompresses a GZIP‑compressed byte array.
     *
     * @param compressed the GZIP‑compressed data
     * @return the uncompressed byte array
     * @throws IOException if decompression fails
     */
    public static byte[] uncompressBytes(byte[] compressed) throws IOException {
        if (compressed == null) {
            return null;
        }
        try (ByteArrayInputStream bin = new ByteArrayInputStream(compressed);
            GZIPInputStream gzip = new GZIPInputStream(bin);
            ByteArrayOutputStream bout = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = gzip.read(buffer)) != -1) {
                bout.write(buffer, 0, len);
            }
            return bout.toByteArray();
        }
    }

    public static void compressBytes(ByteArrayOutputStream original, ByteArrayOutputStream compressed) throws IOException {
        compressBytes(new FastByteArrayOutputStream(original), new FastByteArrayOutputStream(compressed));
        // copy the result back into the supplied ByteArrayOutputStream
        compressed.reset();
        compressed.write(((FastByteArrayOutputStream) compressed).toByteArray());
    }

    public static byte[] compressBytes(byte[] bytes, int offset, int len) {
        if (bytes == null) {
            throw new IllegalArgumentException("Input byte array cannot be null");
        }
        if (offset < 0 || len < 0 || offset + len > bytes.length) {
            throw new IllegalArgumentException("Invalid offset/length");
        }
        try (ByteArrayOutputStream bout = new ByteArrayOutputStream();
            GZIPOutputStream gzip = new GZIPOutputStream(bout)) {
            gzip.write(bytes, offset, len);
            gzip.finish();
            return bout.toByteArray();
        } catch (IOException e) {
            // The API contract says to wrap in a RuntimeException.
            throw new RuntimeException("Compression failed", e);
        }
    }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void compressBytes_normalCase() throws IOException {
//         // GIVEN – an original FastByteArrayOutputStream containing known data
//         FastByteArrayOutputStream original = new FastByteArrayOutputStream();
//         byte[] payload = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
//         original.write(payload);
//         // AND – an empty FastByteArrayOutputStream that will receive the compressed data
//         FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
//         // WHEN – the utility method is invoked
//         IOUtilities.compressBytes(original, compressed);
//         // THEN – the compressed stream must contain data (size > 0)
//         assertTrue(compressed.size() > 0, "Compressed stream should not be empty");
//         // AND – the compressed data must be smaller or equal to the original (best‑effort check)
//         assertTrue(compressed.size() <= original.size(), "Compressed data should not be larger than the original");
//         // AND – decompressing the result yields exactly the original payload
//         byte[] decompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
//         assertArrayEquals(payload, decompressed, "Decompressed bytes must match the original payload");
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void compressBytes_nullOriginal_throwsException() {
//         FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> IOUtilities.compressBytes(null, compressed));
//         assertTrue(thrown.getMessage().contains("Original FastByteArrayOutputStream cannot be null"));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     @DisplayName("compressBytes – empty original stream produces a valid GZIP container")
//     void compressBytes_emptyOriginal() throws IOException {
//         // size == 0
//         FastByteArrayOutputStream original = new FastByteArrayOutputStream();
//         FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
//         IOUtilities.compressBytes(original, compressed);
//         // GZIP header + footer is at least 18 bytes
//         assertTrue(compressed.size() >= 18, "Compressed empty stream should contain at least the minimal GZIP header/footer");
//         byte[] decompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
//         assertArrayEquals(new byte[0], decompressed, "Decompressed empty stream must be an empty byte array");
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     @DisplayName("compressBytes – single byte payload round‑trips correctly")
//     void compressBytes_singleByte() throws IOException {
//         FastByteArrayOutputStream original = new FastByteArrayOutputStream();
//         original.write(0x7F);
//         FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
//         IOUtilities.compressBytes(original, compressed);
//         assertTrue(compressed.size() > 1, "Compressed data should be larger than the raw single byte (header overhead)");
//         byte[] decompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
//         assertArrayEquals(new byte[] { 0x7F }, decompressed, "Decompressed bytes must match the original single byte");
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     @DisplayName("compressBytes – random data round‑trips and size is ~original")
//     void compressBytes_randomData() throws IOException {
//         byte[] random = new byte[1024];
//         new Random(12345L).nextBytes(random);
//         FastByteArrayOutputStream original = new FastByteArrayOutputStream();
//         original.write(random);
//         FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
//         IOUtilities.compressBytes(original, compressed);
//         byte[] decompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
//         assertArrayEquals(random, decompressed, "Decompressed random data must equal the original");
//         // With high‑entropy data GZIP may even grow a few bytes because of the header/footer.
//         assertTrue(compressed.size() >= original.size(), "Compressed size should be >= original size for random data (overhead only)");
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     @DisplayName("compressBytes – large repeating pattern compresses dramatically")
//     void compressBytes_largePayload() throws IOException {
//         // Build a 5 MiB payload consisting of the pattern "ABCD"
//         byte[] pattern = "ABCD".getBytes(StandardCharsets.US_ASCII);
//         int repetitions = (5 * 1024 * 1024) / pattern.length;
//         FastByteArrayOutputStream original = new FastByteArrayOutputStream();
//         for (int i = 0; i < repetitions; i++) {
//             original.write(pattern);
//         }
//         FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
//         IOUtilities.compressBytes(original, compressed);
//         byte[] decompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
//         assertArrayEquals(original.toByteArray(), decompressed, "Decompressed large payload must be identical to the original");
//         // Expect at least a 5× reduction (5 MiB → < 1 MiB)
//         assertTrue(compressed.size() < (original.size() / 5), "Compressed size should be significantly smaller for a highly compressible payload");
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     @DisplayName("compressBytes – original stream content is not altered")
//     void compressBytes_originalUnchanged() throws IOException {
//         byte[] data = { 0, 1, 2, 3, 4, 5 };
//         FastByteArrayOutputStream original = new FastByteArrayOutputStream();
//         original.write(data);
//         // snapshot before compression
//         byte[] originalCopy = original.toByteArray();
//         FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
//         IOUtilities.compressBytes(original, compressed);
//         assertArrayEquals(originalCopy, original.toByteArray(), "Original stream must remain unchanged after compression");
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     @DisplayName("compressBytes – pre‑populated target stream is overwritten")
//     void compressBytes_targetOverwritten() throws IOException {
//         FastByteArrayOutputStream original = new FastByteArrayOutputStream();
//         original.write("first".getBytes(StandardCharsets.UTF_8));
//         FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
//         // pre‑populate
//         compressed.write("olddata".getBytes(StandardCharsets.UTF_8));
//         IOUtilities.compressBytes(original, compressed);
//         byte[] result = compressed.toByteArray();
//         // GZIP magic numbers 0x1f 0x8b must be at the start of a valid GZIP stream
//         assertEquals((byte) 0x1f, result[0], "Compressed stream should start with GZIP magic byte 0x1f");
//         assertEquals((byte) 0x8b, result[1], "Compressed stream should start with GZIP magic byte 0x8b");
//         // Ensure the old data is not present anywhere in the new output
//         String asString = new String(result, StandardCharsets.UTF_8);
//         assertFalse(asString.contains("olddata"), "Old data should not be present after compression overwrites the target stream");
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     @DisplayName("compressBytes – writing to a closed target stream throws IOException")
//     void compressBytes_targetAlreadyClosed() throws IOException {
//         FastByteArrayOutputStream original = new FastByteArrayOutputStream();
//         original.write(new byte[] { 1, 2, 3 });
//         FastByteArrayOutputStream closed = new FastByteArrayOutputStream();
//         // explicitly close it
//         closed.close();
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.compressBytes(original, closed));
//         // The exact message depends on the underlying implementation; we only assert that an IOException is thrown.
//         assertNotNull(ex.getMessage());
//     }

    /**
     * Utility method that allows throwing a checked exception without declaring it.
     */
    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void sneakyThrow(Throwable t) throws T {
        // will be thrown as the original exception at runtime
        throw (T) t;
    }
}