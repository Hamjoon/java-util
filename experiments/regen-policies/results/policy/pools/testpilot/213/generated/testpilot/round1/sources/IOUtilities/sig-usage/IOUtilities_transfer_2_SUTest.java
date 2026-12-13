package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URLConnection;

/**
 * Tests the {@link IOUtilities#transfer(File, URLConnection, TransferCallback)} method.
 */
public class IOUtilities_transfer_2_SUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content.
        File tempFile = File.createTempFile("ioUtilitiesTransferTest", ".txt");
        tempFile.deleteOnExit();
        byte[] expectedBytes = "Hello World".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(expectedBytes);
        }

        // Mock a URLConnection that supplies a ByteArrayOutputStream.
        URLConnection mockConnection = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream connectionOut = new ByteArrayOutputStream();
        Mockito.when(mockConnection.getOutputStream()).thenReturn(connectionOut);

        // Mock a TransferCallback to verify that it receives the correct byte count.
        TransferCallback mockCallback = Mockito.mock(TransferCallback.class);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(tempFile, mockConnection, mockCallback);

        // ----- Assert --------------------------------------------------------
        // The data written to the connection's output stream must match the file content.
        assertArrayEquals("The bytes transferred to the connection must equal the file content",
                expectedBytes, connectionOut.toByteArray());

        // The callback must be notified exactly once with the total number of bytes transferred.
        Mockito.verify(mockCallback, Mockito.times(1)).transferred(expectedBytes.length);
    }
}
