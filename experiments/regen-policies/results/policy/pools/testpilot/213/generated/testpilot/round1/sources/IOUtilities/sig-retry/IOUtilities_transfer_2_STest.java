package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests {@link IOUtilities#transfer(File, URLConnection, TransferCallback)}.
 */
public class IOUtilities_transfer_2_STest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content.
        Path tempPath = Files.createTempFile("ioUtilTest", ".txt");
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();

        byte[] expectedBytes = "Hello Cedar Software!".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(expectedBytes);
        }

        // Mock a URLConnection that returns a ByteArrayOutputStream.
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream outStream = new ByteArrayOutputStream();
        Mockito.when(mockConn.getOutputStream()).thenReturn(outStream);

        // Mock the TransferCallback.
        TransferCallback mockCallback = Mockito.mock(TransferCallback.class);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(tempFile, mockConn, mockCallback);

        // ----- Assert --------------------------------------------------------
        // Verify that the data written to the connection matches the file content.
        byte[] actualBytes = outStream.toByteArray();
        assertArrayEquals("The bytes transferred must equal the file content", expectedBytes, actualBytes);

        // Verify that the callback was notified of progress and completion.
        // The contract of TransferCallback (as used by IOUtilities) is that
        // progress(long) is called with the total number of bytes transferred,
        // and done() is called once the transfer finishes without error.
        Mockito.verify(mockCallback, Mockito.atLeastOnce())
               .progress(Mockito.eq((long) expectedBytes.length));
        Mockito.verify(mockCallback, Mockito.times(1)).done();

        // Ensure no error callback was invoked.
        Mockito.verify(mockCallback, Mockito.never()).error(Mockito.any(Exception.class));
    }
}
