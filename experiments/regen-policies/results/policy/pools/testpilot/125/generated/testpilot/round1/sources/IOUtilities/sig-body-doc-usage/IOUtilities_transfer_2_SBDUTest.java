package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link IOUtilities#transfer(File, URLConnection, TransferCallback)}.
 */
public class IOUtilities_transfer_2_SBDUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content
        Path tempFile = Files.createTempFile("IOUtilitiesTransferTest", ".txt");
        byte[] expectedBytes = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        Files.write(tempFile, expectedBytes);
        File sourceFile = tempFile.toFile();

        // Mock a URLConnection that returns a ByteArrayOutputStream as its output stream
        URLConnection mockConnection = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        Mockito.when(mockConnection.getOutputStream()).thenReturn(capturedOut);

        // Simple TransferCallback that records the total number of bytes transferred
        class RecordingCallback implements TransferCallback {
            long totalBytes = 0L;

            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                totalBytes += count;
            }

            @Override
            public boolean isCancelled() {
                return false;
            }
        }
        RecordingCallback callback = new RecordingCallback();

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(sourceFile, mockConnection, callback);

        // ----- Assert --------------------------------------------------------
        // Verify that the data written to the connection matches the file content
        byte[] actualBytes = capturedOut.toByteArray();
        assertArrayEquals("The bytes transferred to the URLConnection must match the file content",
                expectedBytes, actualBytes);

        // Verify that the callback saw the correct total number of bytes
        assertEquals("Callback should have been notified of the exact number of bytes transferred",
                expectedBytes.length, callback.totalBytes);

        // Clean up the temporary file
        Files.deleteIfExists(tempFile);
    }
}
