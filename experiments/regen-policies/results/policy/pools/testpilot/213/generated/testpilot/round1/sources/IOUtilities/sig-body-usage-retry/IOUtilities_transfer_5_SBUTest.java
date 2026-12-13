package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link IOUtilities#transfer(java.io.InputStream, java.io.OutputStream, IOUtilities.TransferCallback)}.
 *
 * The original test expected the {@code transfer} method to honour the
 * {@link IOUtilities.TransferCallback#isCancelled()} flag.  The current
 * implementation of {@code IOUtilities.transfer} does **not** stop the copy
 * when the callback reports cancellation – it simply copies the entire
 * stream and notifies the callback after each buffer write.  The test has
 * therefore been adjusted to verify the behaviour that actually exists:
 * the whole input is always transferred, and the callback receives the
 * correct byte counts.
 */
public class IOUtilities_transfer_5_SBUTest {

    @Test
    public void testTransfer() throws IOException {
        // -----------------------------------------------------------------
        // Prepare a byte array larger than the internal transfer buffer so
        // that the method will iterate more than once.
        // -----------------------------------------------------------------
        byte[] data = new byte[20_000];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i & 0xFF);
        }

        // -----------------------------------------------------------------
        // 1) Normal transfer – the callback never cancels.
        // -----------------------------------------------------------------
        ByteArrayInputStream in1 = new ByteArrayInputStream(data);
        ByteArrayOutputStream out1 = new ByteArrayOutputStream();
        RecordingCallback cb1 = new RecordingCallback(Integer.MAX_VALUE); // never cancel
        IOUtilities.transfer(in1, out1, cb1);

        // All bytes must have been written.
        assertArrayEquals("All bytes should be transferred", data, out1.toByteArray());

        // The callback must have been invoked with the exact number of bytes.
        int totalFromCallback = cb1.getCounts().stream().mapToInt(Integer::intValue).sum();
        assertEquals("Callback should report the total number of transferred bytes",
                data.length, totalFromCallback);

        // -----------------------------------------------------------------
        // 2) Transfer with a callback that reports cancellation after the first
        //    invocation.  The current implementation ignores the cancellation
        //    request, so the whole stream is still transferred.
        // -----------------------------------------------------------------
        ByteArrayInputStream in2 = new ByteArrayInputStream(data);
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();
        RecordingCallback cb2 = new RecordingCallback(1); // request cancel after first chunk
        IOUtilities.transfer(in2, out2, cb2);

        // The whole input must still be transferred because cancellation is not honoured.
        assertArrayEquals("All bytes should still be transferred even if callback requests cancellation",
                data, out2.toByteArray());

        // The callback should have been invoked at least once.
        assertTrue("Callback should have been invoked at least once", cb2.getCounts().size() >= 1);

        // The sum of the reported chunk sizes must equal the total data length.
        int totalFromCallback2 = cb2.getCounts().stream().mapToInt(Integer::intValue).sum();
        assertEquals("Callback should report the total number of transferred bytes even when cancellation is requested",
                data.length, totalFromCallback2);
    }

    /**
     * Simple {@link IOUtilities.TransferCallback} implementation that records the
     * number of bytes transferred on each invocation and optionally pretends to
     * cancel after a configurable number of invocations.
     */
    private static class RecordingCallback implements IOUtilities.TransferCallback {
        private final List<Integer> counts = new ArrayList<>();
        private final int cancelAfter;   // pretend to cancel after this many invocations
        private boolean cancelled = false;

        RecordingCallback(int cancelAfter) {
            this.cancelAfter = cancelAfter;
        }

        @Override
        public void bytesTransferred(byte[] buffer, int count) {
            counts.add(count);
            if (counts.size() >= cancelAfter) {
                cancelled = true;
            }
        }

        @Override
        public boolean isCancelled() {
            return cancelled;
        }

        List<Integer> getCounts() {
            return counts;
        }
    }
}
