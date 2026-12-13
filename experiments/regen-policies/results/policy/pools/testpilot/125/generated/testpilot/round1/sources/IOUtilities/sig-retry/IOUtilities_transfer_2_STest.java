package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URLConnection;

/**
 * Tests {@link IOUtilities#transfer(File, URLConnection, TransferCallback)}.
 */
public class IOUtilities_transfer_2_STest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // 1. Create a temporary file with known content.
        File tempFile = File.createTempFile("ioUtilTest", ".txt");
        tempFile.deleteOnExit();
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(expected);
        }

        // 2. Mock a URLConnection whose output stream we can inspect.
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        Mockito.when(mockConn.getOutputStream()).thenReturn(capturedOut);

        // 3. Mock the TransferCallback to verify progress reporting.
        IOUtilities.TransferCallback mockCallback = Mockito.mock(IOUtilities.TransferCallback.class);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(tempFile, mockConn, mockCallback);

        // ----- Assert --------------------------------------------------------
        // The bytes written to the connection must equal the file's bytes.
        assertArrayEquals("Transferred bytes must match file content", expected, capturedOut.toByteArray());

        // The callback should have been notified of the total number of bytes.
        // TransferCallback.transferred uses a long argument, so we verify with a long value.
        Mockito.verify(mockCallback, Mockito.atLeastOnce())
               .transferred(Mockito.eq((long) expected.length));

        // No other interactions with the callback are expected.
        Mockito.verifyNoMoreInteractions(mockCallback);
    }
}
