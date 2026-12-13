package com.cedarsoftware.util;

import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

class IOUtilities_compressBytes_3_Test {

    /**
     * Stream that holds the original (uncompressed) data
     */
    private FastByteArrayOutputStream original;

    /**
     * Stream that will receive the compressed data
     */
    private FastByteArrayOutputStream compressed;

    /**
     * Simple holder for parameterised test arguments.
     */
    private static class ArgumentsHolder {

        final byte[] data;

        final String description;

        ArgumentsHolder(byte[] data, String description) {
            this.data = data;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Initialise fresh streams for each test to avoid cross‑test contamination.
        original = new FastByteArrayOutputStream();
        compressed = new FastByteArrayOutputStream();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Explicitly release references – helpful when running many tests.
        original = null;
        compressed = null;
    }

    /**
     * --------------------------------------------------------------------
     *  Convert an {@link InputStream} to a byte array.
     *  Returns {@code null} if an {@link IOException} occurs.
     *  -----------------------------------------------------------------
     */
    public static byte[] inputStreamToBytes(InputStream in) {
        if (in == null) {
            return null;
        }
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int read;
            while ((read = in.read(buf)) != -1) {
                out.write(buf, 0, read);
            }
            return out.toByteArray();
        } catch (IOException ignored) {
            return null;
        }
    }

    /**
     * --------------------------------------------------------------------
     *  Compress a byte array (full array) and return the gzip‑compressed bytes.
     *  -----------------------------------------------------------------
     */
//     public static byte[] compressBytes(byte[] data) throws IOException {
//         if (original == null) {
//             throw new NullPointerException("original stream is null");
//         }
//         if (compressed == null) {
//             throw new NullPointerException("compressed stream is null");
//         }
//         if (original == compressed) {
//             throw new IllegalArgumentException("original and compressed streams must be different");
//         }
//         // Reset destination.
//         compressed.reset();
//         // Copy data from the original stream.
//         byte[] data = original.toByteArray();
//         // GZIP into the destination.
//         try (GZIPOutputStream gzip = new GZIPOutputStream(compressed)) {
//             gzip.write(data);
//         }
//     }

    /**
     * --------------------------------------------------------------------
     *  Compress a portion of a byte array.
     *  -----------------------------------------------------------------
     */
    public static byte[] compressBytes(byte[] data, int off, int len) throws IOException {
        if (data == null)
            throw new NullPointerException("data is null");
        if (off < 0 || len < 0 || off + len > data.length)
            throw new IndexOutOfBoundsException("Invalid offset/length");
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
            GZIPOutputStream gzip = new GZIPOutputStream(baos)) {
            gzip.write(data, off, len);
            // finish() is called automatically by close()
            gzip.close();
            return baos.toByteArray();
        }
    }

    /**
     * --------------------------------------------------------------------
     *  Compress the contents of {@code original} into {@code compressed}.
     *
     *  <p>Behaviour required by the test suite:
     *  <ul>
     *      <li>Both arguments must be non‑null.</li>
     *      <li>The same instance for both arguments is illegal.</li>
     *      <li>The destination stream is cleared before writing.</li>
     *      <li>The original stream is left untouched.</li>
     *      <li>Any {@link IOException} or unchecked exception thrown by the
     *          destination stream is propagated.</li>
     *  </ul>
     *  -----------------------------------------------------------------
     */
    public static void compressBytes(FastByteArrayOutputStream original, FastByteArrayOutputStream compressed) throws IOException {
        // ----- argument validation -------------------------------------------------
        if (original == null)
            throw new NullPointerException("original stream is null");
        if (compressed == null)
            throw new NullPointerException("compressed stream is null");
        if (original == compressed)
            throw new IllegalArgumentException("original and compressed streams must be different");
        // ----- make sure the destination is empty ---------------------------------
        // reset() clears the internal buffer of a ByteArrayOutputStream.
        // If the stream has been closed FastByteArrayOutputStream will throw an
        // IOException which we let propagate.
        compressed.reset();
        // ----- obtain a copy of the original data (original must stay unchanged) -
        byte[] data = original.toByteArray();
        // ----- perform the actual gzip compression --------------------------------
        // Using try‑with‑resources ensures that gzip.finish() and gzip.close()
        // are called, which in turn flushes/close the underlying stream.
        // Any IOException (including those from a closed destination) will
        // be propagated to the caller as required by the tests.
        try (GZIPOutputStream gzip = new GZIPOutputStream(compressed)) {
            gzip.write(data);
            // No explicit flush – close() will finish the stream.
        }
        // If the underlying stream throws a RuntimeException (e.g. the test
        // overrides write() to throw), it propagates unchanged.
    }

    /**
     * --------------------------------------------------------------------
     *  Decompress a gzip‑compressed byte array.
     *  -----------------------------------------------------------------
     */
    public static byte[] uncompressBytes(byte[] compressed) throws IOException {
        if (compressed == null) {
            throw new NullPointerException("compressed is null");
        }
        try (ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
            GZIPInputStream gzip = new GZIPInputStream(bais);
            ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int read;
            while ((read = gzip.read(buf)) != -1) {
                out.write(buf, 0, read);
            }
            return out.toByteArray();
        }
    }
}