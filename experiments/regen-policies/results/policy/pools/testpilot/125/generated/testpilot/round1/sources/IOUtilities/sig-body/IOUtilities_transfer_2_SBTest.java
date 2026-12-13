package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.*;
import java.net.URLConnection;
import java.nio.file.Files;

/**
 * Tests {@link IOUtilities#transfer(File, URLConnection, TransferCallback)}.
 */
public class IOUtilities_transfer_2_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // 1. Create a temporary file with known content.
        File tempFile = File.createTempFile("ioUtilTest", ".txt");
        tempFile.deleteOnExit();
        byte[] expectedBytes = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        Files.write(tempFile.toPath(), expectedBytes);

        // 2. Mock a URLConnection that returns a ByteArrayOutputStream.
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        Mockito.when(mockConn.getOutputStream()).thenReturn(capturedOut);

        // 3. Mock a TransferCallback to verify that progress is reported.
        TransferCallback mockCallback = Mockito.mock(TransferCallback.class);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(tempFile, mockConn, mockCallback);

        // ----- Assert --------------------------------------------------------
        // 1. The data written to the connection's output stream must equal the file content.
        byte[] actualBytes = capturedOut.toByteArray();
        assertArrayEquals("The bytes written to the connection must match the file content",
                expectedBytes, actualBytes);

        // 2. The callback should have been invoked at least once with the total number of bytes.
        //    We cannot guarantee the exact number of invocations (the implementation may call
        //    progress per buffer), but we can verify that a call with the total length occurred.
        Mockito.verify(mockCallback, Mockito.atLeastOnce())
                .progress(Mockito.eq((long) expectedBytes.length));

        // 3. Verify that the connection's getOutputStream() was called exactly once.
        Mockito.verify(mockConn, Mockito.times(1)).getOutputStream();
    }
}
