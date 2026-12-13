package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Tests {@link IOUtilities#transfer(URLConnection, File, TransferCallback)}.
 */
public class IOUtilities_transfer_3_SBDTest {

    /**
     * Simple {@link TransferCallback} implementation that records progress calls.
     */
    private static class RecordingCallback implements TransferCallback {
        private long lastBytesRead = -1;
        private long lastTotal = -1;
        private int callCount = 0;

        @Override
        public boolean progress(long bytesRead, long totalBytes) {
            this.lastBytesRead = bytesRead;
            this.lastTotal = totalBytes;
            this.callCount++;
            // Always continue the transfer.
            return true;
        }

        public long getLastBytesRead() {
            return lastBytesRead;
        }

        public long getLastTotal() {
            return lastTotal;
        }

        public int getCallCount() {
            return callCount;
        }
    }

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Sample data that the mocked URLConnection will provide.
        byte[] expectedBytes = "Hello World – testing IOUtilities.transfer".getBytes(StandardCharsets.UTF_8);

        // Mock a URLConnection that returns a ByteArrayInputStream with the data.
        URLConnection mockConn = org.mockito.Mockito.mock(URLConnection.class);
        InputStream sourceStream = new ByteArrayInputStream(expectedBytes);
        org.mockito.Mockito.when(mockConn.getInputStream()).thenReturn(sourceStream);
        // Some implementations use content length for progress reporting.
        org.mockito.Mockito.when(mockConn.getContentLengthLong()).thenReturn((long) expectedBytes.length);
        org.mockito.Mockito.when(mockConn.getContentLength()).thenReturn(expectedBytes.length);

        // Use a real callback implementation that records progress.
        RecordingCallback callback = new RecordingCallback();

        // Create a temporary file that will receive the transferred data.
        File targetFile = Files.createTempFile("ioUtilitiesTransferTest", ".tmp").toFile();
        targetFile.deleteOnExit();

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(mockConn, targetFile, callback);

        // ----- Assert --------------------------------------------------------
        // Verify that the file now contains exactly the bytes we expected.
        byte[] actualBytes = Files.readAllBytes(targetFile.toPath());
        assertArrayEquals("File content should match the source stream", expectedBytes, actualBytes);

        // Verify that the callback was invoked at least once.
        assertTrue("Callback should have been called at least once", callback.getCallCount() > 0);

        // Verify that the total bytes reported by the callback matches the expected length.
        assertEquals("Callback should report the correct total number of bytes",
                (long) expectedBytes.length, callback.getLastTotal());

        // Verify that the final bytesRead reported equals the total length (i.e., full transfer).
        assertEquals("Callback should report full transfer at the end",
                (long) expectedBytes.length, callback.getLastBytesRead());
    }
}
