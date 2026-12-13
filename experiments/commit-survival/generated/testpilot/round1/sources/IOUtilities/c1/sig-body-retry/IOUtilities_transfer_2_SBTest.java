package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests the {@code IOUtilities.transfer(File, URLConnection, TransferCallback)} method.
 */
public class IOUtilities_transfer_2_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content
        File tempFile = File.createTempFile("ioUtilTest", ".txt");
        tempFile.deleteOnExit();
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(expected);
        }

        // Mock a URLConnection that supplies a ByteArrayOutputStream
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getOutputStream()).thenReturn(capturedOut);
        // URLConnection requires a URL; provide a dummy one for completeness
        Mockito.when(mockConn.getURL()).thenReturn(new URL("http://example.com/"));

        // TransferCallback implementation that records the total bytes transferred
        AtomicLong transferredBytes = new AtomicLong(0);
        IOUtilities.TransferCallback callback = new IOUtilities.TransferCallback() {
            @Override
            public void transferred(long bytes) {
                transferredBytes.addAndGet(bytes);
            }

            @Override
            public boolean isCancelled() {
                // For this test we never cancel the transfer
                return false;
            }
        };

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(tempFile, mockConn, callback);

        // ----- Assert ---------------------------------------------------------
        // Verify that the data written to the connection matches the file content
        byte[] actual = capturedOut.toByteArray();
        assertArrayEquals("The bytes written to the URLConnection must match the file content",
                expected, actual);

        // Verify that the callback reported the correct total number of bytes
        assertEquals("Callback should report the exact number of bytes transferred",
                expected.length, transferredBytes.get());

        // Verify that getOutputStream was called exactly once
        Mockito.verify(mockConn, Mockito.times(1)).getOutputStream();
    }
}
