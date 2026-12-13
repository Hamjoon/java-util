package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.net.URLConnection;
import java.nio.file.Files;

/**
 * Tests for {@link IOUtilities#transfer(URLConnection, File, TransferCallback)}.
 */
public class IOUtilities_transfer_3_STest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Sample data to be "downloaded" via the URLConnection.
        final byte[] data = "Hello World!".getBytes("UTF-8");

        // Mock a URLConnection that returns the sample data as its InputStream.
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getInputStream()).thenReturn(new ByteArrayInputStream(data));
        // Some implementations query the content length; provide a sensible value.
        Mockito.when(mockConn.getContentLengthLong()).thenReturn((long) data.length);

        // Temporary file that will receive the transferred bytes.
        File tempFile = File.createTempFile("ioUtilTest", ".tmp");
        tempFile.deleteOnExit();

        // Capture the total number of bytes reported by the callback.
        final long[] totalTransferred = {0L};
        IOUtilities.TransferCallback callback = new IOUtilities.TransferCallback() {
            @Override
            public void transferred(long bytes) {
                totalTransferred[0] += bytes;
            }

            @Override
            public boolean isCancelled() {
                // For this test we never cancel the transfer.
                return false;
            }
        };

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(mockConn, tempFile, callback);

        // ----- Assert --------------------------------------------------------
        // Verify the file now contains exactly the data we expected.
        byte[] fileBytes = Files.readAllBytes(tempFile.toPath());
        assertArrayEquals("File content should match the source data", data, fileBytes);

        // Verify the callback reported the correct total number of bytes.
        assertEquals("Callback should have been notified of the total byte count",
                data.length, totalTransferred[0]);

        // Verify that the URLConnection's InputStream was obtained exactly once.
        Mockito.verify(mockConn, Mockito.times(1)).getInputStream();
    }
}
