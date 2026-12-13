package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code IOUtilities.transfer(URLConnection, File, TransferCallback)} method.
 */
public class IOUtilities_transfer_3_SBUTest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange – prepare a mock URLConnection that returns a known InputStream
        byte[] expectedBytes = "Hello World – JUnit Test".getBytes(StandardCharsets.UTF_8);
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getInputStream()).thenReturn(new ByteArrayInputStream(expectedBytes));

        // Arrange – a temporary file to receive the data
        File tempFile = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        tempFile.deleteOnExit();

        // Arrange – a mock TransferCallback to verify progress reporting
        TransferCallback mockCallback = Mockito.mock(TransferCallback.class);

        // Act – invoke the method under test
        IOUtilities.transfer(mockConn, tempFile, mockCallback);

        // Assert – the file now contains exactly the bytes supplied by the InputStream
        byte[] actualFileBytes = Files.readAllBytes(tempFile.toPath());
        assertArrayEquals("File content should match the source InputStream", expectedBytes, actualFileBytes);

        // Assert – the callback was notified of the total number of transferred bytes
        // The implementation may call the callback multiple times (e.g., per buffer),
        // but the final call must report the total length. We verify that at least one
        // invocation reported the full size.
        Mockito.verify(mockCallback, Mockito.atLeastOnce())
               .transferred(expectedBytes.length);
    }
}
