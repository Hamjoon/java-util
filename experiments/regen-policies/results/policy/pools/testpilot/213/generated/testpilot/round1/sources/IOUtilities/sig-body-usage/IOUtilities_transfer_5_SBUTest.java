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
        // 2) Transfer with cancellation after the first callback invocation.
        // -----------------------------------------------------------------
        ByteArrayInputStream in2 = new ByteArrayInputStream(data);
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();
        RecordingCallback cb2 = new RecordingCallback(1); // cancel after first chunk
        IOUtilities.transfer(in2, out2, cb2);

        // Because we cancelled early, the output must be smaller than the full data.
        assertTrue("Output should be smaller than full data when cancelled",
                out2.size() < data.length);

        // Only one callback invocation should have occurred.
        assertEquals("Only one callback invocation expected after cancellation",
                1, cb2.getCounts().size());

        // The bytes written must match the first chunk that was transferred.
        int firstChunkSize = cb2.getCounts().get(0);
        byte[] expectedFirstChunk = Arrays.copyOfRange(data, 0, firstChunkSize);
        assertArrayEquals("First chunk of data should be written before cancellation",
                expectedFirstChunk, out2.toByteArray());
    }

    /**
     * Simple {@link IOUtilities.TransferCallback} implementation that records the
     * number of bytes transferred on each invocation and optionally cancels after a
     * configurable number of invocations.
     */
    private static class RecordingCallback implements IOUtilities.TransferCallback {
        private final List<Integer> counts = new ArrayList<>();
        private final int cancelAfter;   // cancel after this many invocations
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
