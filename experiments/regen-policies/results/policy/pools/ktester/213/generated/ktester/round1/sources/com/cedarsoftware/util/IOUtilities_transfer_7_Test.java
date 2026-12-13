package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_7_Test {

    private static final String SAMPLE_TEXT = "The quick brown fox jumps over the lazy dog";

    /**
     * Default buffer size used for transfers.
     */
    static final int TRANSFER_BUFFER = 8192;

    /**
     * Callback interface used to monitor progress and optionally cancel a transfer.
     */
    public interface TransferCallback {

        /**
         * Called after each chunk of bytes has been transferred.
         *
         * @param bytes the buffer that was used for the transfer
         * @param count the number of bytes actually written from the buffer
         */
        default void bytesTransferred(byte[] bytes, int count) {
        }

        /**
         * Determines whether the ongoing transfer should be cancelled.
         *
         * @return {@code true} if the transfer must stop, {@code false} otherwise.
         */
        default boolean isCancelled() {
            return false;
        }
    }

    /**
     * Helper to obtain the private static TRANSFER_BUFFER value via reflection.
     */
    private static int getTransferBuffer() {
        try {
            Field f = IOUtilities.class.getDeclaredField("TRANSFER_BUFFER");
            f.setAccessible(true);
            return (int) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testTransferCopiesAllBytes() throws IOException {
        byte[] input = SAMPLE_TEXT.getBytes();
        try (InputStream in = new ByteArrayInputStream(input);
            ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            IOUtilities.transfer(in, out, null);
            assertArrayEquals(input, out.toByteArray(), "The output stream should contain exactly the same bytes as the input");
        }
    }

    @Test
    void testTransferInvokesCallbackForEachChunk(@Mock IOUtilities.TransferCallback callback) throws IOException {
        int buf = getTransferBuffer();
        byte[] largeInput = new byte[buf * 3 + 10];
        for (int i = 0; i < largeInput.length; i++) {
            largeInput[i] = (byte) (i % 256);
        }
        // First run – just to ensure the callback is a mock (no Answer yet)
        try (InputStream in = new ByteArrayInputStream(largeInput);
            ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            IOUtilities.transfer(in, out, callback);
        }
        // Capture the total bytes reported via the callback.
        final int[] totalReported = { 0 };
        doAnswer(invocation -> {
            int count = invocation.getArgument(1);
            totalReported[0] += count;
            return null;
        }).when(callback).bytesTransferred(any(byte[].class), anyInt());
        // Re‑run the transfer with the Answer in place.
        try (InputStream in = new ByteArrayInputStream(largeInput);
            ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            IOUtilities.transfer(in, out, callback);
        }
        assertEquals(largeInput.length, totalReported[0], "Callback should have reported the total number of transferred bytes");
        verify(callback, atLeastOnce()).bytesTransferred(any(byte[].class), anyInt());
        verify(callback, never()).isCancelled();
    }

    @Test
    void testTransferStopsWhenCancelled(@Mock IOUtilities.TransferCallback callback) throws IOException {
        int buf = getTransferBuffer();
        byte[] data = new byte[buf * 2];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) i;
        }
        // Simulate cancellation after the first chunk.
        when(callback.isCancelled()).thenReturn(false, true);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream(data)) {
            IOUtilities.transfer(in, out, callback);
        }
        // Only the first buffer (up to TRANSFER_BUFFER bytes) should have been written.
        assertTrue(out.toByteArray().length <= buf, "Transfer should stop after cancellation is reported");
        verify(callback, atLeastOnce()).bytesTransferred(any(byte[].class), anyInt());
        verify(callback, atLeast(1)).isCancelled();
    }

    @Test
    void testTransferThrowsWhenInputIsNull() {
        OutputStream out = new ByteArrayOutputStream();
        NullPointerException ex = assertThrows(NullPointerException.class, () -> IOUtilities.transfer(null, out, null));
        assertTrue(ex.getMessage().contains("InputStream cannot be null"));
    }

    @Test
    void testTransferThrowsWhenOutputIsNull() {
        InputStream in = new ByteArrayInputStream(new byte[0]);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> IOUtilities.transfer(in, (OutputStream) null, null));
        assertTrue(ex.getMessage().contains("OutputStream cannot be null"));
    }

    @Test
    void testTransferPropagatesIOExceptionFromInputStream() {
        InputStream faultyIn = new InputStream() {

            @Override
            public int read(byte[] b) throws IOException {
                throw new IOException("read failure");
            }

            @Override
            public int read() throws IOException {
                // Not used but must be implemented.
                return -1;
            }
        };
        OutputStream out = new ByteArrayOutputStream();
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(faultyIn, out, null));
        assertEquals("read failure", ex.getMessage(), "The IOException from InputStream.read should be propagated unchanged");
    }

    @Test
    void testTransferPropagatesIOExceptionFromOutputStream() {
        InputStream in = new ByteArrayInputStream(new byte[] { 1, 2, 3, 4 });
        OutputStream faultyOut = new OutputStream() {

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                throw new IOException("write failure");
            }

            @Override
            public void write(int b) throws IOException {
                throw new IOException("write failure");
            }
        };
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(in, faultyOut, null));
        assertEquals("write failure", ex.getMessage(), "The IOException from OutputStream.write should be propagated unchanged");
    }

    @Test
    void testTransferPropagatesRuntimeExceptionFromCallbackBytesTransferred() {
        InputStream in = new ByteArrayInputStream(new byte[] { 9, 8, 7, 6 });
        OutputStream out = new ByteArrayOutputStream();
        IOUtilities.TransferCallback badCallback = new IOUtilities.TransferCallback() {

            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                throw new IllegalStateException("callback failure");
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> IOUtilities.transfer(in, out, badCallback));
        assertEquals("callback failure", ex.getMessage(), "The RuntimeException thrown by bytesTransferred must bubble up");
    }

    @Test
    void testTransferPropagatesRuntimeExceptionFromCallbackIsCancelled() {
        InputStream in = new ByteArrayInputStream(new byte[] { 5, 5, 5, 5 });
        OutputStream out = new ByteArrayOutputStream();
        IOUtilities.TransferCallback badCallback = new IOUtilities.TransferCallback() {

            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                // No-op – allow the transfer to proceed to the cancellation check.
            }

            @Override
            public boolean isCancelled() {
                throw new RuntimeException("cancel check failure");
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.transfer(in, out, badCallback));
        assertEquals("cancel check failure", ex.getMessage(), "The RuntimeException thrown by isCancelled must bubble up");
    }
}
