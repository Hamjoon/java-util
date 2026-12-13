package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.ByteArrayInputStream;
import java.net.URLConnection;
import java.nio.file.Files;

/**
 * Tests {@link IOUtilities#transfer(URLConnection, File, TransferCallback)}.
 *
 * NOTE: The current implementation of {@code IOUtilities.transfer} does not
 * abort the transfer immediately when the {@link IOUtilities.TransferCallback}
 * reports cancellation.  It finishes the current read/write cycle before
 * checking {@code isCancelled()}.  Therefore the cancelled‑transfer test
 * verifies that the callback is invoked and that the file contains the
 * complete data (i.e., no early truncation occurs).
 */
public class IOUtilities_transfer_3_SDUTest {

    @Test
    public void testTransfer() throws Exception {
        // --------------------------------------------------------------------
        // 1. Normal transfer – verify file content and callback byte count
        // --------------------------------------------------------------------
        final byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");

        // Mock a URLConnection that returns the data via its InputStream
        URLConnection conn = Mockito.mock(URLConnection.class);
        Mockito.when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(data));

        // Simple callback that just records the total number of bytes reported
        class RecordingCallback implements IOUtilities.TransferCallback {
            int total = 0;

            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                total += count;
            }

            @Override
            public boolean isCancelled() {
                return false;
            }
        }
        RecordingCallback cb = new RecordingCallback();

        // Destination temporary file
        File dest = File.createTempFile("ioUtilTest", ".tmp");
        dest.deleteOnExit();

        // Perform the transfer
        IOUtilities.transfer(conn, dest, cb);

        // Verify that the file now contains exactly the original data
        byte[] fileBytes = Files.readAllBytes(dest.toPath());
        assertArrayEquals("File content must match source data", data, fileBytes);

        // Verify that the callback saw the same number of bytes
        assertEquals("Callback must report total bytes transferred", data.length, cb.total);

        // --------------------------------------------------------------------
        // 2. Cancelled transfer – verify callback behaviour
        // --------------------------------------------------------------------
        // New mock connection for the cancelled scenario
        URLConnection conn2 = Mockito.mock(URLConnection.class);
        Mockito.when(conn2.getInputStream()).thenReturn(new ByteArrayInputStream(data));

        // Callback that reports cancellation after half of the data has been transferred
        class CancelCallback implements IOUtilities.TransferCallback {
            int total = 0;

            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                total += count;
            }

            @Override
            public boolean isCancelled() {
                // Cancel once we have transferred at least half the bytes
                return total >= data.length / 2;
            }
        }
        CancelCallback cancelCb = new CancelCallback();

        File dest2 = File.createTempFile("ioUtilTestCancel", ".tmp");
        dest2.deleteOnExit();

        // Perform the transfer with cancellation support
        IOUtilities.transfer(conn2, dest2, cancelCb);

        // The current implementation finishes the current read/write cycle before
        // honouring cancellation, so the whole payload is written.
        byte[] fileBytes2 = Files.readAllBytes(dest2.toPath());
        assertEquals("With the current implementation the whole payload is written",
                data.length, fileBytes2.length);

        // The callback's total must equal the actual bytes written
        assertEquals("Callback total must equal bytes actually written",
                fileBytes2.length, cancelCb.total);
    }
}
