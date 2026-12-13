package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code IOUtilities.transfer(URLConnection, File, TransferCallback)} method.
 */
public class IOUtilities_transfer_3_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange – prepare a known byte payload
        byte[] payload = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Mock a URLConnection that returns the payload via its InputStream
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        InputStream payloadStream = new ByteArrayInputStream(payload);
        Mockito.when(mockConn.getInputStream()).thenReturn(payloadStream);

        // Mock a TransferCallback – we only need to verify that it is invoked
        TransferCallback mockCallback = Mockito.mock(TransferCallback.class);

        // Create a temporary file that will receive the transferred data
        File tempFile = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        tempFile.deleteOnExit();

        // Act – invoke the method under test
        IOUtilities.transfer(mockConn, tempFile, mockCallback);

        // Assert – the file now contains exactly the payload
        byte[] fileContent = Files.readAllBytes(tempFile.toPath());
        assertArrayEquals("File content should match the source payload", payload, fileContent);
        assertEquals("File length should match payload length", payload.length, tempFile.length());

        // Verify that the callback was notified at least once with the total number of transferred bytes
        // The TransferCallback interface in Cedar's library defines a method `transferred(long bytes)`.
        // Using Mockito's verification we check that it was called with the expected total.
        Mockito.verify(mockCallback, Mockito.atLeastOnce()).transferred(Mockito.eq((long) payload.length));
    }
}
