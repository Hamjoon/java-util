package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.*;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code IOUtilities.transfer(URLConnection, File, TransferCallback)} method.
 */
public class IOUtilities_transfer_3_SUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Sample data to be "downloaded" from the URLConnection.
        final byte[] expectedBytes = "Hello World from IOUtilities!".getBytes(StandardCharsets.UTF_8);

        // Mock a URLConnection that returns a ByteArrayInputStream with the sample data.
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getInputStream()).thenReturn(new ByteArrayInputStream(expectedBytes));

        // Create a temporary file that will receive the transferred data.
        File targetFile = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        targetFile.deleteOnExit();

        // Capture the number of bytes reported by the TransferCallback.
        final long[] reportedBytes = new long[1];
        TransferCallback callback = new TransferCallback() {
            @Override
            public void bytesTransferred(byte[] buffer, int bytesRead) {
                // Accumulate the total number of bytes transferred.
                reportedBytes[0] += bytesRead;
            }
        };

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(mockConn, targetFile, callback);

        // ----- Assert --------------------------------------------------------
        // Verify that the file now contains exactly the expected bytes.
        byte[] actualFileBytes = readAllBytes(targetFile);
        assertArrayEquals("File content should match the data from the connection",
                expectedBytes, actualFileBytes);

        // Verify that the callback reported the correct total number of transferred bytes.
        assertEquals("Callback should report the total number of transferred bytes",
                expectedBytes.length, reportedBytes[0]);

        // Verify that getInputStream() was indeed called on the mock.
        Mockito.verify(mockConn, Mockito.times(1)).getInputStream();
    }

    /**
     * Utility method to read the entire contents of a file into a byte array.
     */
    private static byte[] readAllBytes(File file) throws IOException {
        try (InputStream in = new FileInputStream(file);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }
            return out.toByteArray();
        }
    }
}
