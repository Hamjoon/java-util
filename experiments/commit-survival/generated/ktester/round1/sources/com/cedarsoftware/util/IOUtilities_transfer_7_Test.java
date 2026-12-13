package com.cedarsoftware.util;

import java.util.Objects;

class IOUtilities_transfer_7_Test {

    /**
     * Sample data used by the tests – 10 KB of deterministic bytes.
     */
    private static final byte[] SAMPLE_DATA = new byte[10 * 1024];

    /**
     * 10 KB deterministic data used by many tests.
     */
    private static final byte[] SAMPLE_10KB = new byte[10 * 1024];

    /**
     * 32 KB (the internal buffer size)
     */
    private static final int BUFFER_SIZE = 32768;

    /**
     * Default buffer size used for transfers – 32 KB.
     */
    public static final int TRANSFER_BUFFER = 32768;

    /**
     * InputStream that throws an IOException on the first read.
     */
//     private static class ThrowingInputStream extends InputStream {

//         @Override
//         public int read() throws IOException {
//             throw new IOException("read error");
//         }
    }

    /**
     * InputStream that returns a custom count (including illegal values).
     */
//     private static class CountReturningInputStream extends InputStream {

        private final int[] counts;

        private int idx = 0;

        CountReturningInputStream(int... counts) {
            this.counts = counts;
        }

//         @Override
//         public int read(byte[] b, int off, int len) {
//             if (idx >= counts.length) {
//                 return -1;
//             }
//             int count = counts[idx++];
//             // mimic the contract: copy dummy data only if count > 0
//             if (count > 0) {
//                 int copy = Math.min(count, Math.min(b.length - off, len));
//                 for (int i = 0; i < copy; i++) {
//                     b[off + i] = (byte) i;
//                 }
//                 return copy;
//             }
//             // could be 0 or a negative illegal value
//             return count;
//         }

//         @Override
//         public int read() {
//             // not used in these tests
//             return -1;
//         }
    }

    /**
     * OutputStream that throws an IOException on the first write.
     */
//     private static class ThrowingOutputStream extends OutputStream {

        private boolean first = true;

//         @Override
//         public void write(byte[] b, int off, int len) throws IOException {
//             if (first) {
//                 first = false;
//                 throw new IOException("write error");
//             }
//             // otherwise discard
//         }

//         @Override
//         public void write(int b) {
//             // not used
//         }
    }

    /**
     * OutputStream that throws a RuntimeException on the first write.
     */
//     private static class RuntimeThrowingOutputStream extends OutputStream {

        private boolean first = true;

//         @Override
//         public void write(byte[] b, int off, int len) {
//             if (first) {
//                 first = false;
//                 throw new RuntimeException("unexpected write failure");
//             }
//         }

//         @Override
//         public void write(int b) {
//             // not used
//         }
    }

    /**
     * Callback interface used by {@link #transfer(InputStream, OutputStream, TransferCallback)}.
     */
    public interface TransferCallback {

        /**
         * Called after a chunk of bytes has been transferred.
         *
         * @param buffer the internal buffer that was used for the transfer
         * @param count  the number of valid bytes in {@code buffer}
         */
        void bytesTransferred(byte[] buffer, int count);

        /**
         * Called after each {@code bytesTransferred} invocation to allow the caller to cancel the
         * transfer.  If {@code true} is returned the transfer stops immediately.
         *
         * @return {@code true} to cancel the transfer
         */
        boolean isCancelled();
    }

    //     @BeforeAll
    static void setupBeforeAll() {
        // Initialise deterministic content once for all tests.
        for (int i = 0; i < SAMPLE_DATA.length; i++) {
            SAMPLE_DATA[i] = (byte) (i % 256);
        }
        for (int i = 0; i < SAMPLE_10KB.length; i++) {
            SAMPLE_10KB[i] = (byte) (i & 0xFF);
        }
    }

    /**
     * Transfers bytes from an input stream to an output stream.
     * Callers are responsible for closing the streams.
     *
     * @param in       the source input stream (must not be {@code null})
     * @param out      the destination output stream (must not be {@code null})
     * @param callback optional callback that receives progress information and can cancel the transfer
     * @throws IOException if an I/O error occurs while reading or writing
     */
//     public static void transfer(InputStream in, OutputStream out, TransferCallback callback) throws IOException {
//         transfer(in, out, null);
//     }

    /**
     * Convenience overload that does not use a callback.
     *
     * @param in  the source input stream
     * @param out the destination output stream
     * @throws IOException if an I/O error occurs
     */
//     public static void transfer(InputStream in, OutputStream out) throws IOException {
//         transfer(in, out, null);
//     }
}