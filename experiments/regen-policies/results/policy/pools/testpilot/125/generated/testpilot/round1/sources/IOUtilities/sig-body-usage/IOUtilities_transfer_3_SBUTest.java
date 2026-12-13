package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class IOUtilities_transfer_3_SBUTest {

    /**
     * Tests that {@link IOUtilities#transfer(URLConnection, File, TransferCallback)} correctly
     * obtains an InputStream from the URLConnection, writes its contents to the target file,
     * invokes the callback with the transferred byte count, and closes the InputStream.
     */
    @Test
    public void testTransfer() throws Exception {
        // --- Arrange ---------------------------------------------------------
        final byte[] payload = "Hello world from IOUtilities!".getBytes(StandardCharsets.UTF_8);

        // TrackingInputStream records whether close() was called.
        class TrackingInputStream extends ByteArrayInputStream {
            boolean closed = false;
            TrackingInputStream(byte[] buf) { super(buf); }
            @Override public void close() throws IOException {
                super.close();
                closed = true;
            }
        }
        TrackingInputStream trackingIn = new TrackingInputStream(payload);

        // Mock a URLConnection to return our tracking InputStream.
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getInputStream()).thenReturn(trackingIn);

        // Temporary file that will receive the transferred data.
        File targetFile = File.createTempFile("ioUtilTest", ".dat");
        targetFile.deleteOnExit();

        // Simple callback that accumulates the total number of bytes reported.
        class TestCallback implements IOUtilities.TransferCallback {
            int totalBytes = 0;
            @Override public void bytesTransferred(byte[] bytes, int count) {
                totalBytes += count;
            }
            @Override public boolean isCancelled() { return false; }
        }
        TestCallback callback = new TestCallback();

        // --- Act -------------------------------------------------------------
        IOUtilities.transfer(mockConn, targetFile, callback);

        // --- Assert ----------------------------------------------------------
        // 1. The file now contains exactly the payload.
        byte[] fileBytes = Files.readAllBytes(targetFile.toPath());
        assertArrayEquals("File content should match the source payload", payload, fileBytes);

        // 2. The callback saw the correct total number of transferred bytes.
        assertEquals("Callback should have been notified of the full byte count",
                payload.length, callback.totalBytes);

        // 3. The InputStream obtained from the URLConnection was closed.
        assertTrue("InputStream should be closed after transfer", trackingIn.closed);
    }
}
