package com.cedarsoftware.util;

import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStream;

// @ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_7_Test {

    /**
     * Simple data used by several tests.
     */
    private static final byte[] SAMPLE_DATA = "The quick brown fox jumps over the lazy dog".getBytes();

    /**
     * Default buffer size used for transfer operations – 32 KB.
     */
    public static final int TRANSFER_BUFFER = 32 * 1024;

    /**
     * Callback interface used to monitor progress and optionally cancel a transfer.
     */
    public interface TransferCallback {

        /**
         * Called after a chunk of bytes has been transferred.
         *
         * @param buffer the buffer that was used for the transfer
         * @param count  the number of bytes actually transferred from the buffer
         */
        void bytesTransferred(byte[] buffer, int count);

        /**
         * Determines whether the ongoing transfer should be cancelled.
         *
         * @return {@code true} if the transfer should stop, {@code false} otherwise
         */
        boolean isCancelled();
    }

    /**
     * Transfers bytes from an input stream to an output stream with optional progress
     * monitoring.  The method does **not** close either stream.
     *
     * @param in  the source {@link InputStream} (must not be {@code null})
     * @param out the destination {@link OutputStream} (must not be {@code null})
     * @param cb  optional {@link TransferCallback}; may be {@code null}
     * @throws IOException if an I/O error occurs while reading or writing
     */
    public static void transfer(InputStream in, OutputStream out, TransferCallback cb) throws IOException {
        transfer(in, out, null);
    }

    /**
     * Convenience overload that transfers all bytes without a callback.
     *
     * @param in  the source {@link InputStream}
     * @param out the destination {@link OutputStream}
     * @throws IOException if an I/O error occurs
     */
    public static void transfer(InputStream in, OutputStream out) throws IOException {
        transfer(in, out, null);
    }

    /**
     * Verify that the method copies all bytes from the input stream to the output stream
     * when no callback is supplied.
     */
//     @Test
//     void testTransferCopiesAllBytesWhenCallbackIsNull() throws IOException {
//         // GIVEN
//         InputStream in = new ByteArrayInputStream(SAMPLE_DATA);
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         // WHEN
//         IOUtilities.transfer(in, out, null);
//         // THEN
//         assertArrayEquals(SAMPLE_DATA, out.toByteArray(), "All bytes should be transferred unchanged");
//     }

    /**
     * Verify that the callback receives the correct byte buffer and count for each
     * transfer iteration when the operation is not cancelled.
     */
//     @Test
//     void testTransferInvokesCallbackWhenNotCancelled() throws IOException {
//         // GIVEN
//         InputStream in = new ByteArrayInputStream(SAMPLE_DATA);
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         // Use a mock TransferCallback
//         IOUtilities.TransferCallback callback = mock(IOUtilities.TransferCallback.class);
//         // The callback never cancels the operation
//         when(callback.isCancelled()).thenReturn(false);
//         // WHEN
//         IOUtilities.transfer(in, out, callback);
//         // THEN
//         // The callback should have been called at least once.
//         verify(callback, atLeastOnce()).bytesTransferred(any(byte[].class), anyInt());
//         // The callback should never have been asked to cancel the operation.
//         // isCancelled is only checked after bytesTransferred
//         verify(callback, never()).isCancelled();
//         // Ensure the output matches the input.
//         assertArrayEquals(SAMPLE_DATA, out.toByteArray(), "Output must contain the same data as the input");
//     }

    /**
     * Verify that the transfer stops as soon as the callback reports cancellation.
     * The test feeds a stream larger than the internal buffer so that more than one
     * iteration would be required without cancellation.
     */
//     @Test
//     void testTransferStopsWhenCallbackCancels() throws IOException {
//         // GIVEN: create a payload larger than the internal 32 KB buffer (the constant is private,
//         // but we can safely exceed it to guarantee multiple read loops).
//         // 100 KB
//         int payloadSize = 100 * 1024;
//         byte[] largePayload = new byte[payloadSize];
//         for (int i = 0; i < payloadSize; i++) {
//             largePayload[i] = (byte) (i % 256);
//         }
//         InputStream in = new ByteArrayInputStream(largePayload);
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         // Mock callback – cancel after the first invocation.
//         IOUtilities.TransferCallback callback = mock(IOUtilities.TransferCallback.class);
//         // First call: not cancelled, second call: cancelled.
//         // after first bytesTransferred
//         // on second check (loop will break)
//         when(callback.isCancelled()).// on second check (loop will break)
//         thenReturn(false).thenReturn(true);
//         // WHEN
//         IOUtilities.transfer(in, out, callback);
//         // THEN
//         // Capture the arguments of the first bytesTransferred call.
//         ArgumentCaptor<byte[]> bufferCaptor = ArgumentCaptor.forClass(byte[].class);
//         ArgumentCaptor<Integer> countCaptor = ArgumentCaptor.forClass(Integer.class);
//         verify(callback, times(1)).bytesTransferred(bufferCaptor.capture(), countCaptor.capture());
//         // The amount written to the output must be exactly the count reported in the first call.
//         int firstCount = countCaptor.getValue();
//         assertEquals(firstCount, out.size(), "Output size must match the number of bytes transferred before cancellation");
//         // The data written must be the first `firstCount` bytes of the original payload.
//         byte[] expected = new byte[firstCount];
//         System.arraycopy(largePayload, 0, expected, 0, firstCount);
//         assertArrayEquals(expected, out.toByteArray(), "Output must contain only the bytes transferred before cancellation");
//     }

    /**
     * Verify that passing a null input stream results in a NullPointerException
     * (the method does not guard against a null input stream).
     */
//     @Test
//     void testTransferWithNullInputStreamThrows() {
//         // GIVEN
//         InputStream in = null;
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> IOUtilities.transfer(in, out, null), "A null InputStream should cause a NullPointerException");
//     }

    /**
     * Verify that passing a null output stream results in a NullPointerException.
     */
//     @Test
//     void testTransferWithNullOutputStreamThrows() {
//         // GIVEN
//         InputStream in = new ByteArrayInputStream(SAMPLE_DATA);
//         OutputStream out = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> IOUtilities.transfer(in, out, null), "A null OutputStream should cause a NullPointerException");
//     }

    /**
     * Transfer with a null callback and an empty input stream should produce an empty output
     * and must not throw any exception.
     */
//     @Test
//     void testTransferEmptyInputWithoutCallback() throws IOException {
//         // GIVEN
//         // empty stream
//         InputStream in = new ByteArrayInputStream(new byte[0]);
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         // WHEN
//         IOUtilities.transfer(in, out, null);
//         // THEN
//         assertEquals(0, out.size(), "Output should be empty for an empty input stream");
//     }

    /**
     * Simulate an {@link IOException} thrown by the input stream during {@code read()}.
     * The method must let the exception propagate.
     */
//     @Test
//     void testTransferPropagatesIOExceptionFromInput() {
//         // GIVEN
//         InputStream faultyIn = new InputStream() {
// 
//             @Override
//             public int read() throws IOException {
//                 throw new IOException("Simulated read failure");
//             }
//         };
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         // WHEN / THEN
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(faultyIn, out, null), "IOException from the input stream should be propagated");
//         assertEquals("Simulated read failure", ex.getMessage());
//     }

    /**
     * Simulate an {@link IOException} thrown by the output stream during {@code write()}.
     * The method must let the exception propagate.
     */
//     @Test
//     void testTransferPropagatesIOExceptionFromOutput() {
//         // GIVEN
//         InputStream in = new ByteArrayInputStream("data".getBytes());
//         OutputStream faultyOut = new OutputStream() {
// 
//             @Override
//             public void write(int b) throws IOException {
//                 throw new IOException("Simulated write failure");
//             }
//         };
//         // WHEN / THEN
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(in, faultyOut, null), "IOException from the output stream should be propagated");
//         assertEquals("Simulated write failure", ex.getMessage());
//     }

    /**
     * If the callback's {@code bytesTransferred} method throws a {@link RuntimeException},
     * the transfer method must let the exception bubble up.
     */
//     @Test
//     void testTransferCallbackThrowsRuntimeInBytesTransferred() {
//         // GIVEN
//         InputStream in = new ByteArrayInputStream("abc".getBytes());
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         IOUtilities.TransferCallback callback = mock(IOUtilities.TransferCallback.class);
//         // Simulate a RuntimeException when bytesTransferred is invoked
//         doThrow(new RuntimeException("Callback failure")).when(callback).bytesTransferred(any(byte[].class), anyInt());
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.transfer(in, out, callback), "RuntimeException from bytesTransferred should be propagated");
//         assertEquals("Callback failure", ex.getMessage());
//         // Verify that the output contains the bytes that were written before the exception was thrown.
//         // Since the exception is thrown *inside* the callback after the write, the data should already be present.
//         assertArrayEquals("abc".getBytes(), out.toByteArray(), "Output should contain the data written before the callback exception");
//     }

    /**
     * If the callback's {@code isCancelled} method throws a {@link RuntimeException},
     * the transfer method must let the exception bubble up.
     */
//     @Test
//     void testTransferCallbackThrowsRuntimeInIsCancelled() throws IOException {
//         // GIVEN
//         InputStream in = new ByteArrayInputStream("xyz".getBytes());
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         IOUtilities.TransferCallback callback = mock(IOUtilities.TransferCallback.class);
//         // bytesTransferred works fine
//         doNothing().when(callback).bytesTransferred(any(byte[].class), anyInt());
//         // isCancelled throws a RuntimeException
//         when(callback.isCancelled()).thenThrow(new RuntimeException("Cancellation check failed"));
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.transfer(in, out, callback), "RuntimeException from isCancelled should be propagated");
//         assertEquals("Cancellation check failed", ex.getMessage());
//         // The data up to the point of the exception (after the first write) should be present.
//         assertArrayEquals("xyz".getBytes(), out.toByteArray(), "Output should contain the data written before the cancellation check exception");
//     }
}