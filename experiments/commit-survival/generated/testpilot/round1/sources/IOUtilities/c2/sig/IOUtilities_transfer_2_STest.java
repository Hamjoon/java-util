package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.*;
import java.net.URLConnection;
import java.util.Arrays;

/**
 * Tests the {@link IOUtilities#transfer(File, URLConnection, TransferCallback)} method.
 */
public class IOUtilities_transfer_2_STest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content
        File tempFile = File.createTempFile("ioUtilTest", ".tmp");
        tempFile.deleteOnExit();
        byte[] fileContent = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(fileContent);
        }

        // Mock a URLConnection that supplies a ByteArrayOutputStream as its output stream
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream connOut = new ByteArrayOutputStream();
        Mockito.when(mockConn.getOutputStream()).thenReturn(connOut);

        // Mock the TransferCallback
        TransferCallback mockCallback = Mockito.mock(TransferCallback.class);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(tempFile, mockConn, mockCallback);

        // ----- Assert --------------------------------------------------------
        // 1. Verify that the data written to the connection matches the file content
        byte[] transferred = connOut.toByteArray();
        assertThat("Transferred bytes must equal file bytes", transferred,
                Matchers.equalTo(fileContent));

        // 2. Verify that the callback was invoked correctly
        // start(totalBytes) should be called once with the file length
        Mockito.verify(mockCallback, Mockito.times(1)).start(tempFile.length());

        // progress(bytes) should be called at least once and the final call should be the full length
        ArgumentCaptor<Long> progressCaptor = ArgumentCaptor.forClass(Long.class);
        Mockito.verify(mockCallback, Mockito.atLeastOnce()).progress(progressCaptor.capture());
        // The last captured value must be the total length
        assertEquals("Final progress must equal file length",
                tempFile.length(),
                (long) progressCaptor.getAllValues().get(progressCaptor.getAllValues().size() - 1));

        // done() should be called once
        Mockito.verify(mockCallback, Mockito.times(1)).done();
    }
}
