package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicInteger;
import java.net.URLConnection;

/**
 * Tests for {@link IOUtilities#transfer(URLConnection, File, TransferCallback)}.
 */
public class IOUtilities_transfer_3_SBDUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create deterministic test data
        byte[] testData = new byte[2048];
        for (int i = 0; i < testData.length; i++) {
            testData[i] = (byte) (i % 256);
        }

        // Mock a URLConnection that returns a ByteArrayInputStream over the test data
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getInputStream()).thenReturn(new ByteArrayInputStream(testData));

        // Destination temporary file
        File destFile = Files.createTempFile("ioUtilitiesTransferTest", ".tmp").toFile();
        destFile.deleteOnExit();

        // Capture callback activity
        AtomicInteger totalBytesReported = new AtomicInteger(0);
        TransferCallback callback = new TransferCallback() {
            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                // count is the number of bytes transferred in this callback invocation
                totalBytesReported.addAndGet(count);
            }

            @Override
            public boolean isCancelled() {
                // never cancel for this part of the test
                return false;
            }
        };

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(mockConn, destFile, callback);

        // ----- Assert --------------------------------------------------------
        // Verify that the file now contains exactly the original data
        byte[] fileContent = Files.readAllBytes(destFile.toPath());
        assertArrayEquals("File content should match the source data", testData, fileContent);

        // Verify that the callback reported the correct total number of bytes
        assertThat("Callback should have been invoked with the total byte count",
                totalBytesReported.get(), is(testData.length));

        // ----- Additional scenario: cancellation --------------------------------
        // Prepare a second, larger data set
        byte[] largeData = new byte[4096];
        for (int i = 0; i < largeData.length; i++) {
            largeData[i] = (byte) ((i * 7) % 256);
        }

        // Mock a new connection for the large data
        URLConnection mockConn2 = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn2.getInputStream()).thenReturn(new ByteArrayInputStream(largeData));

        // Destination file for the cancelled transfer
        File cancelledFile = Files.createTempFile("ioUtilitiesTransferCancelled", ".tmp").toFile();
        cancelledFile.deleteOnExit();

        // Callback that cancels after the first 1024 bytes have been reported
        AtomicInteger bytesSeen = new AtomicInteger(0);
        AtomicInteger callbackCalls = new AtomicInteger(0);
        TransferCallback cancellingCallback = new TransferCallback() {
            private volatile boolean cancelled = false;

            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                callbackCalls.incrementAndGet();
                int accumulated = bytesSeen.addAndGet(count);
                if (accumulated >= 1024) {
                    cancelled = true; // request cancellation
                }
            }

            @Override
            public boolean isCancelled() {
                return cancelled;
            }
        };

        // Perform the transfer that should be cancelled part‑way through
        IOUtilities.transfer(mockConn2, cancelledFile, cancellingCallback);

        // Verify that the file size is less than the full source size (i.e., cancellation worked)
        long writtenSize = cancelledFile.length();
        assertThat("Cancelled transfer should write fewer bytes than the source",
                writtenSize, lessThan((long) largeData.length));

        // Verify that the callback was invoked at least once but not for the whole data set
        assertThat("Callback should have been called at least once", callbackCalls.get(), greaterThan(0));
        assertThat("Callback should not have been called for the full data set",
                callbackCalls.get(), lessThanOrEqualTo(largeData.length / 1024 + 1));
    }
}
