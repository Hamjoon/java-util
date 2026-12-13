package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.*;
import java.net.URLConnection;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link IOUtilities#transfer(File, URLConnection, TransferCallback)}.
 */
public class IOUtilities_transfer_2_SDUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Prepare a temporary source file -----
        File sourceFile = File.createTempFile("ioUtilTest", ".dat");
        sourceFile.deleteOnExit();
        byte[] fileContent = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(sourceFile)) {
            fos.write(fileContent);
        }

        // ----- Scenario 1: normal transfer, no cancellation -----
        // Mock a URLConnection that returns a ByteArrayOutputStream
        ByteArrayOutputStream outStream1 = new ByteArrayOutputStream();
        URLConnection conn1 = Mockito.mock(URLConnection.class);
        Mockito.when(conn1.getOutputStream()).thenReturn(outStream1);

        // Callback that just counts transferred bytes
        AtomicInteger transferredBytes1 = new AtomicInteger(0);
        TransferCallback callback1 = new TransferCallback() {
            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                transferredBytes1.addAndGet(count);
            }

            @Override
            public boolean isCancelled() {
                return false;
            }
        };

        // Perform the transfer
        IOUtilities.transfer(sourceFile, conn1, callback1);

        // Verify that the destination received exactly the file content
        assertArrayEquals("Destination stream should contain the same bytes as the source file",
                fileContent, outStream1.toByteArray());

        // Verify that the callback reported the total number of bytes
        assertEquals("Callback should have been notified of the total byte count",
                fileContent.length, transferredBytes1.get());

        // ----- Scenario 2: transfer with cancellation after half the file -----
        ByteArrayOutputStream outStream2 = new ByteArrayOutputStream();
        URLConnection conn2 = Mockito.mock(URLConnection.class);
        Mockito.when(conn2.getOutputStream()).thenReturn(outStream2);

        // Cancel after half the bytes have been transferred
        AtomicInteger transferredBytes2 = new AtomicInteger(0);
        TransferCallback callback2 = new TransferCallback() {
            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                transferredBytes2.addAndGet(count);
            }

            @Override
            public boolean isCancelled() {
                // Cancel once we have transferred at least half of the file
                return transferredBytes2.get() >= fileContent.length / 2;
            }
        };

        // Perform the transfer (should stop early)
        IOUtilities.transfer(sourceFile, conn2, callback2);

        // The output should contain only the first half of the file
        byte[] expectedPartial = new byte[fileContent.length / 2];
        System.arraycopy(fileContent, 0, expectedPartial, 0, expectedPartial.length);
        assertArrayEquals("Destination stream should contain only the first half of the file due to cancellation",
                expectedPartial, outStream2.toByteArray());

        // The callback should have reported at least half the bytes (exact amount depends on buffer size)
        assertTrue("Callback should have reported at least half the bytes before cancellation",
                transferredBytes2.get() >= expectedPartial.length);
    }
}
