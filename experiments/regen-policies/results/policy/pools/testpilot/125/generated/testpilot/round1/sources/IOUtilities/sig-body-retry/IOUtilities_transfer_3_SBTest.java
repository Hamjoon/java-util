package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.URLConnection;

/**
 * Tests the {@link IOUtilities#transfer(URLConnection, File, TransferCallback)} method.
 */
public class IOUtilities_transfer_3_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // --- Arrange ---------------------------------------------------------
        // Sample data that will be "downloaded" via the mocked URLConnection.
        final byte[] payload = "Hello Cedar Software!".getBytes("UTF-8");

        // Mock a URLConnection that returns a ByteArrayInputStream over the payload.
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getInputStream())
               .thenReturn(new ByteArrayInputStream(payload));

        // Mock the TransferCallback – we only need to verify that it receives the
        // total number of transferred bytes.
        IOUtilities.TransferCallback mockCallback = Mockito.mock(IOUtilities.TransferCallback.class);

        // Create a temporary file that will receive the transferred data.
        File tempFile = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        tempFile.deleteOnExit();

        // --- Act -------------------------------------------------------------
        IOUtilities.transfer(mockConn, tempFile, mockCallback);

        // --- Assert ----------------------------------------------------------
        // Verify that the file now contains exactly the payload.
        byte[] fileContent = new byte[payload.length];
        try (FileInputStream fis = new FileInputStream(tempFile)) {
            int read = fis.read(fileContent);
            assertEquals("Number of bytes read from file", payload.length, read);
        }
        assertArrayEquals("File content must match the payload", payload, fileContent);

        // Verify that the callback was invoked with the total number of bytes.
        // In the current version of IOUtilities the callback method signature is:
        //   void transferred(long bytes, long total);
        // The implementation reports the cumulative total after each chunk, so
        // the final invocation should contain the full payload length for both
        // arguments.
        Mockito.verify(mockCallback, Mockito.atLeastOnce())
               .transferred(Mockito.eq((long) payload.length), Mockito.eq((long) payload.length));

        // No other interactions should have occurred.
        Mockito.verifyNoMoreInteractions(mockCallback);
    }
}
