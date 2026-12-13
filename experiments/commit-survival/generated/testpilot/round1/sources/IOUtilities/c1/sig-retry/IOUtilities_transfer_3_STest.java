package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#transfer(URLConnection, File, TransferCallback)}.
 */
public class IOUtilities_transfer_3_STest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Data that the mocked URLConnection will provide.
        final byte[] expectedBytes = "Hello, IOUtilities transfer test!".getBytes(StandardCharsets.UTF_8);

        // Mock URLConnection to return a ByteArrayInputStream with the data.
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getInputStream())
               .thenReturn(new ByteArrayInputStream(expectedBytes));
        // Some implementations of IOUtilities use content length for progress reporting.
        // Stub both the old and the newer methods just in case.
        Mockito.when(mockConn.getContentLength()).thenReturn(expectedBytes.length);
        Mockito.when(mockConn.getContentLengthLong()).thenReturn((long) expectedBytes.length);

        // Mock TransferCallback to capture progress notifications.
        TransferCallback mockCallback = Mockito.mock(TransferCallback.class);

        // Create a temporary file that will receive the transferred data.
        File tempFile = File.createTempFile("ioUtilTransferTest", ".tmp");
        tempFile.deleteOnExit();

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(mockConn, tempFile, mockCallback);

        // ----- Assert --------------------------------------------------------
        // Verify that the file now contains exactly the bytes we expected.
        byte[] actualBytes = new byte[expectedBytes.length];
        try (FileInputStream fis = new FileInputStream(tempFile)) {
            int read = fis.read(actualBytes);
            assertEquals("Number of bytes read from file", expectedBytes.length, read);
        }
        assertArrayEquals("File content must match the source stream", expectedBytes, actualBytes);

        // Capture all callback invocations and ensure the total transferred bytes equal the source size.
        // The TransferCallback interface defines transferred(int) – capture as Integer.
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);
        Mockito.verify(mockCallback, Mockito.atLeastOnce()).transferred(captor.capture());

        long totalTransferred = captor.getAllValues()
                                      .stream()
                                      .mapToLong(Integer::longValue)
                                      .sum();

        assertEquals("Total bytes reported via callback must equal source size",
                     expectedBytes.length, totalTransferred);

        // No unexpected interactions with the mocks.
        Mockito.verifyNoMoreInteractions(mockConn, mockCallback);
    }
}
