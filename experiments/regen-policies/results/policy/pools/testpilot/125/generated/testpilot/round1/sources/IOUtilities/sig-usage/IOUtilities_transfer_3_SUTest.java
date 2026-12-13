package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.net.URLConnection;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests {@link IOUtilities#transfer(URLConnection, File, TransferCallback)}.
 */
public class IOUtilities_transfer_3_SUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Known data that will be "downloaded" via the mocked URLConnection.
        final byte[] sourceData = "Hello, world! This is test data.".getBytes("UTF-8");

        // Mock a URLConnection to return an InputStream over the source data.
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getInputStream())
               .thenReturn(new ByteArrayInputStream(sourceData));

        // Destination file (temporary, will be deleted on JVM exit).
        File destFile = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        destFile.deleteOnExit();

        // Track how many times the callback is invoked.
        final AtomicInteger callbackInvocations = new AtomicInteger(0);
        TransferCallback callback = new TransferCallback() {
            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                // Verify that the callback receives a non‑null buffer and a positive count.
                assertNotNull("Callback buffer must not be null", bytes);
                assertTrue("Callback count must be > 0", count > 0);
                callbackInvocations.incrementAndGet();
            }

            @Override
            public boolean isCancelled() {
                // Never cancel for this test.
                return false;
            }
        };

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(mockConn, destFile, callback);

        // ----- Assert --------------------------------------------------------
        // 1. The destination file must contain exactly the source data.
        byte[] destData = Files.readAllBytes(destFile.toPath());
        assertArrayEquals("Destination file content must match source data", sourceData, destData);

        // 2. The callback must have been invoked at least once.
        assertTrue("Callback should have been invoked at least once",
                callbackInvocations.get() > 0);

        // 3. Verify that the URLConnection's getInputStream() was called exactly once.
        Mockito.verify(mockConn, Mockito.times(1)).getInputStream();
    }
}
