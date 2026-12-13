package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.*;
import java.net.URLConnection;

/**
 * Tests the {@link IOUtilities#transfer(File, URLConnection, TransferCallback)} method.
 */
public class IOUtilities_transfer_2_STest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // 1. Create a temporary file with known content.
        File tempFile = File.createTempFile("ioUtilitiesTransferTest", ".txt");
        tempFile.deleteOnExit();
        byte[] expectedBytes = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(expectedBytes);
        }

        // 2. Mock a URLConnection whose output stream we can inspect.
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        Mockito.when(mockConn.getOutputStream()).thenReturn(capturedOut);

        // 3. Create a simple TransferCallback that records the total number of bytes reported.
        class RecordingCallback implements TransferCallback {
            long total = 0L;

            @Override
            public void transferred(long bytes) {
                total += bytes;
            }

            @Override
            public boolean isCancelled() {
                // For this test we never cancel the transfer.
                return false;
            }
        }
        RecordingCallback callback = new RecordingCallback();

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(tempFile, mockConn, callback);

        // ----- Assert --------------------------------------------------------
        // 1. The data written to the URLConnection's output stream must match the file content.
        byte[] actualBytes = capturedOut.toByteArray();
        assertArrayEquals("The bytes transferred to the connection must equal the file content",
                expectedBytes, actualBytes);

        // 2. The callback must have been invoked with the total number of bytes transferred.
        assertEquals("Callback should have been notified of the total number of bytes transferred",
                expectedBytes.length, callback.total);
    }
}
