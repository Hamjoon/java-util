package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentMatchers;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Tests the {@code IOUtilities.transfer(URLConnection, File, TransferCallback)} method.
 */
public class IOUtilities_transfer_3_SBDUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Data that the mocked URLConnection will provide.
        final byte[] expectedBytes = "Hello World from URLConnection".getBytes(StandardCharsets.UTF_8);
        InputStream sourceStream = new ByteArrayInputStream(expectedBytes);

        // Mock URLConnection to return the above InputStream.
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getInputStream()).thenReturn(sourceStream);

        // Create a temporary file that will receive the transferred data.
        File targetFile = File.createTempFile("ioUtilTransferTest", ".tmp");
        targetFile.deleteOnExit();

        // Mock a TransferCallback that always allows the transfer to continue.
        TransferCallback mockCallback = Mockito.mock(TransferCallback.class);
        // Assume the callback returns true to indicate "continue".
        Mockito.when(mockCallback.progress(ArgumentMatchers.anyLong(), ArgumentMatchers.anyLong()))
               .thenReturn(true);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(mockConn, targetFile, mockCallback);

        // ----- Assert --------------------------------------------------------
        // Verify that the file now contains exactly the bytes we expected.
        byte[] actualBytes = Files.readAllBytes(targetFile.toPath());
        assertThat("File content should match source stream", actualBytes, is(expectedBytes));

        // Verify that the callback was invoked at least once with a positive byte count.
        Mockito.verify(mockCallback, Mockito.atLeastOnce())
               .progress(ArgumentMatchers.longThat(value -> value > 0),
                         ArgumentMatchers.longThat(total -> total >= expectedBytes.length));

        // Verify that the URLConnection's getInputStream method was called.
        Mockito.verify(mockConn, Mockito.times(1)).getInputStream();
    }
}
