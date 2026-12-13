package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URLConnection;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_2_SBUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // 1. Create a temporary file with known content.
        File tempFile = File.createTempFile("ioUtilTest", ".tmp");
        tempFile.deleteOnExit();
        byte[] expectedBytes = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(expectedBytes);
        }

        // 2. Mock a URLConnection that returns a ByteArrayOutputStream.
        URLConnection mockConn = mock(URLConnection.class);
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        when(mockConn.getOutputStream()).thenReturn(capturedOut);

        // 3. Mock a TransferCallback to verify progress reporting.
        // TransferCallback is a nested interface inside IOUtilities.
        IOUtilities.TransferCallback mockCallback = mock(IOUtilities.TransferCallback.class);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(tempFile, mockConn, mockCallback);

        // ----- Assert --------------------------------------------------------
        // Verify that the bytes written to the connection match the file content.
        assertArrayEquals(
                "The data transferred to the URLConnection must match the file content",
                expectedBytes,
                capturedOut.toByteArray()
        );

        // Verify that the callback was notified with the total number of bytes.
        // The TransferCallback contract defines a single method:
        //   void transferred(long bytes);
        // We check that it was called at least once with the exact file length.
        verify(mockCallback, atLeastOnce()).transferred(eq(tempFile.length()));

        // Ensure no other unexpected interactions occurred.
        verifyNoMoreInteractions(mockCallback, mockConn);
    }
}
