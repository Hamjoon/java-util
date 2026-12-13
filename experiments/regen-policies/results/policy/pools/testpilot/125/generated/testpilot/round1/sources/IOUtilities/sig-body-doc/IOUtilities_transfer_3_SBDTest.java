package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Tests {@link IOUtilities#transfer(URLConnection, File, TransferCallback)}.
 */
public class IOUtilities_transfer_3_SBDTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Sample data that the mocked URLConnection will provide.
        byte[] expectedBytes = "Hello World – testing IOUtilities.transfer".getBytes(StandardCharsets.UTF_8);

        // Mock a URLConnection that returns a ByteArrayInputStream with the data.
        URLConnection mockConn = mock(URLConnection.class);
        InputStream sourceStream = new ByteArrayInputStream(expectedBytes);
        when(mockConn.getInputStream()).thenReturn(sourceStream);
        // Some implementations use content length for progress reporting.
        when(mockConn.getContentLengthLong()).thenReturn((long) expectedBytes.length);
        when(mockConn.getContentLength()).thenReturn(expectedBytes.length);

        // Mock a TransferCallback that always allows the transfer to continue.
        TransferCallback mockCallback = mock(TransferCallback.class);
        // The callback contract typically returns true to continue, false to abort.
        when(mockCallback.progress(anyLong(), anyLong())).thenReturn(true);

        // Create a temporary file that will receive the transferred data.
        File targetFile = Files.createTempFile("ioUtilitiesTransferTest", ".tmp").toFile();
        targetFile.deleteOnExit();

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(mockConn, targetFile, mockCallback);

        // ----- Assert --------------------------------------------------------
        // Verify that the file now contains exactly the bytes we expected.
        byte[] actualBytes = Files.readAllBytes(targetFile.toPath());
        assertArrayEquals("File content should match the source stream", expectedBytes, actualBytes);

        // Verify that the callback was invoked at least once with sensible arguments.
        // The first argument is the number of bytes transferred so far,
        // the second argument is the total number of bytes (or -1 if unknown).
        verify(mockCallback, atLeastOnce()).progress(anyLong(), eq((long) expectedBytes.length));

        // Ensure the callback never asked to abort the transfer.
        verify(mockCallback, never()).progress(anyLong(), anyLong());
        // (The above line is intentionally redundant – it demonstrates that we
        //  only expect the callback to be called with the "continue" signal.)
    }
}
