package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.net.URLConnection;
import java.nio.file.Files;
import java.util.Arrays;
import org.mockito.Mockito;

/**
 * Tests the {@code IOUtilities.transfer(URLConnection, File, TransferCallback)} method.
 */
public class IOUtilities_transfer_3_SDUTest {

    @Test
    public void testTransfer() throws Exception {
        // --- Arrange ---------------------------------------------------------
        // Sample data that the mocked URLConnection will provide.
        final byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");

        // Mock a URLConnection that returns a ByteArrayInputStream over the data.
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getInputStream()).thenReturn(new ByteArrayInputStream(expected));

        // Create a temporary file that will receive the transferred data.
        File targetFile = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        targetFile.deleteOnExit();

        // --- Act -------------------------------------------------------------
        // Transfer the data from the mocked connection to the file.
        // The callback is not needed for this test, so we pass null.
        IOUtilities.transfer(mockConn, targetFile, null);

        // --- Assert ----------------------------------------------------------
        // Verify that the file now contains exactly the bytes we expected.
        byte[] actual = Files.readAllBytes(targetFile.toPath());
        assertArrayEquals("File content should match the source stream", expected, actual);
    }
}
