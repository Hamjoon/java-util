package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests the {@code IOUtilities.transfer(File, URLConnection, TransferCallback)} method.
 */
public class IOUtilities_transfer_2_SBUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content
        File sourceFile = Files.createTempFile("ioUtilTest", ".dat").toFile();
        sourceFile.deleteOnExit();
        byte[] expectedBytes = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(sourceFile)) {
            fos.write(expectedBytes);
        }

        // Capture the data written to the URLConnection's output stream
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();

        // Minimal URLConnection implementation that returns our ByteArrayOutputStream
        URLConnection mockConn = new URLConnection(new URL("http://example.com")) {
            @Override
            public void connect() {
                // No real connection needed
            }

            @Override
            public OutputStream getOutputStream() {
                return capturedOut;
            }
        };

        // TransferCallback that records the total number of bytes reported as transferred
        AtomicInteger totalReported = new AtomicInteger(0);
        TransferCallback callback = new TransferCallback() {
            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                // Accumulate the count; the byte array may be reused, so we only sum the count
                totalReported.addAndGet(count);
            }

            @Override
            public boolean isCancelled() {
                return false; // never cancel
            }
        };

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(sourceFile, mockConn, callback);

        // ----- Assert --------------------------------------------------------
        // Verify that the data written to the connection matches the file content
        byte[] actualBytes = capturedOut.toByteArray();
        assertArrayEquals("The bytes transferred to the URLConnection must match the source file",
                expectedBytes, actualBytes);

        // Verify that the callback reported the same total number of bytes
        assertEquals("Callback should report the total number of bytes transferred",
                expectedBytes.length, totalReported.get());
    }
}
