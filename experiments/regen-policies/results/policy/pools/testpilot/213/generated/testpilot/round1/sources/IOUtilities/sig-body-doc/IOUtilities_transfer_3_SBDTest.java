package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.URLConnection;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests {@link IOUtilities#transfer(URLConnection, File, TransferCallback)}.
 */
public class IOUtilities_transfer_3_SBDTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // 1. Prepare a byte array that will be "downloaded" from the URLConnection.
        byte[] sourceData = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");

        // 2. Mock a URLConnection that returns a ByteArrayInputStream over the data.
        URLConnection mockConn = mock(URLConnection.class);
        when(mockConn.getInputStream()).thenReturn(new ByteArrayInputStream(sourceData));

        // 3. Mock a TransferCallback that always returns true (i.e. never cancels).
        TransferCallback mockCallback = mock(TransferCallback.class);
        // Assume the callback method is `boolean progress(long bytesTransferred)`.
        // Return true to indicate the transfer should continue.
        when(mockCallback.progress(anyLong())).thenReturn(true);

        // 4. Create a temporary file that will receive the transferred data.
        File tempFile = File.createTempFile("ioUtilTransferTest", ".tmp");
        tempFile.deleteOnExit();

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(mockConn, tempFile, mockCallback);

        // ----- Assert --------------------------------------------------------
        // 1. Verify the file now contains exactly the source data.
        byte[] writtenData = new byte[sourceData.length];
        try (FileInputStream fis = new FileInputStream(tempFile)) {
            int read = fis.read(writtenData);
            assertEquals("All bytes should be read from the file", sourceData.length, read);
        }
        assertArrayEquals("File content must match source data", sourceData, writtenData);

        // 2. Verify the callback was invoked at least once and received the correct
        //    cumulative byte counts.
        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        verify(mockCallback, atLeastOnce()).progress(captor.capture());

        // The last reported value should equal the total number of bytes transferred.
        Long lastReported = captor.getAllValues()
                                 .get(captor.getAllValues().size() - 1);
        assertThat("Callback should report total bytes transferred", lastReported,
                is((long) sourceData.length));
    }
}
