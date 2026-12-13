package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.URLConnection;

/**
 * Tests {@link IOUtilities#transfer(URLConnection, File, TransferCallback)}.
 */
public class IOUtilities_transfer_3_STest {

    @Test
    public void testTransfer() throws Exception {
        // --- Arrange ---------------------------------------------------------
        // Data that the mocked URLConnection will provide.
        final byte[] sourceData = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");

        // Mock a URLConnection that returns a ByteArrayInputStream over sourceData.
        URLConnection mockConn = mock(URLConnection.class);
        when(mockConn.getInputStream()).thenReturn(new ByteArrayInputStream(sourceData));

        // Mock a TransferCallback – the real interface has a single method
        //   void transferred(long bytes);
        // We only need to verify that it is called with the total number of bytes.
        IOUtilities.TransferCallback mockCallback = mock(IOUtilities.TransferCallback.class);

        // Create a temporary file that will receive the transferred data.
        File targetFile = File.createTempFile("ioUtilTransferTest", ".tmp");
        targetFile.deleteOnExit();

        // --- Act -------------------------------------------------------------
        IOUtilities.transfer(mockConn, targetFile, mockCallback);

        // --- Assert ----------------------------------------------------------
        // Verify that the file now contains exactly the source data.
        byte[] fileData = new byte[sourceData.length];
        try (FileInputStream fis = new FileInputStream(targetFile)) {
            int read = fis.read(fileData);
            assertEquals("All bytes should be read from the file", sourceData.length, read);
        }
        assertArrayEquals("File content must match source data", sourceData, fileData);

        // Verify that the callback was invoked at least once and that the final
        // call reported the total number of transferred bytes.
        // The implementation may call the callback multiple times (e.g., per buffer),
        // so we capture the last argument.
        verify(mockCallback, atLeastOnce()).transferred(anyLong());

        // Capture the arguments to ensure the final total equals sourceData.length.
        // Using an ArgumentCaptor for clarity.
        org.mockito.ArgumentCaptor<Long> captor = org.mockito.ArgumentCaptor.forClass(Long.class);
        verify(mockCallback, atLeastOnce()).transferred(captor.capture());
        Long lastReported = captor.getAllValues()
                                 .get(captor.getAllValues().size() - 1);
        assertThat("Callback must report total bytes transferred", lastReported, is((long) sourceData.length));
    }
}
