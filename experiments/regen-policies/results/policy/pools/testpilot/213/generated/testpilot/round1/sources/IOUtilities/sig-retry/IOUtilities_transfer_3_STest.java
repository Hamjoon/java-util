package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URLConnection;

/**
 * Tests the {@link IOUtilities#transfer(URLConnection, File, TransferCallback)} method.
 */
public class IOUtilities_transfer_3_STest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Sample data that the mocked URLConnection will provide.
        final byte[] sampleData = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");

        // Mock a URLConnection and stub getInputStream() to return the sample data.
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        InputStream stubInput = new ByteArrayInputStream(sampleData);
        Mockito.when(mockConn.getInputStream()).thenReturn(stubInput);

        // Create a temporary file that will receive the transferred data.
        File tempFile = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        tempFile.deleteOnExit();

        // Mock a TransferCallback to verify that it receives the correct byte count.
        TransferCallback mockCallback = Mockito.mock(TransferCallback.class);

        // ----- Act -----------------------------------------------------------
        // Perform the transfer.
        IOUtilities.transfer(mockConn, tempFile, mockCallback);

        // ----- Assert --------------------------------------------------------
        // Verify that the file now contains exactly the sample data.
        byte[] fileContent = new byte[sampleData.length];
        try (FileInputStream fis = new FileInputStream(tempFile)) {
            int read = fis.read(fileContent);
            assertEquals("All bytes should be read from the file", sampleData.length, read);
        }
        assertArrayEquals("File content must match the source data", sampleData, fileContent);

        // Verify that the callback was invoked at least once with the total byte count.
        // The exact number of invocations depends on the internal buffering of IOUtilities,
        // but the final cumulative count must equal the total number of bytes transferred.
        // The TransferCallback interface defines the method with an int argument,
        // so we verify using an int matcher.
        Mockito.verify(mockCallback, Mockito.atLeastOnce())
               .transferred(Mockito.eq(sampleData.length));
    }
}
