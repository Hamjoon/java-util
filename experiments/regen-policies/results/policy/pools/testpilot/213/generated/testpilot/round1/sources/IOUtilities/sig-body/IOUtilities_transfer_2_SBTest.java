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
import java.nio.file.Path;

/**
 * Tests the {@code IOUtilities.transfer(File, URLConnection, TransferCallback)} method.
 */
public class IOUtilities_transfer_2_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content.
        Path tempFile = Files.createTempFile("ioUtilTest", ".txt");
        byte[] expected = "Hello Cedar Software!".getBytes("UTF-8");
        Files.write(tempFile, expected);
        File file = tempFile.toFile();

        // Mock a URLConnection that returns a ByteArrayOutputStream.
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Mockito.when(mockConn.getOutputStream()).thenReturn(baos);

        // Mock a TransferCallback – we only need to verify that it is invoked.
        TransferCallback mockCb = Mockito.mock(TransferCallback.class);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(file, mockConn, mockCb);

        // ----- Assert --------------------------------------------------------
        // The data written to the mocked connection must equal the file content.
        byte[] actual = baos.toByteArray();
        assertArrayEquals("The transferred bytes must match the source file", expected, actual);

        // Verify that the callback was called at least once with the total byte count.
        // The exact number of invocations is implementation‑dependent, so we only check that
        // a call with the full length occurred.
        Mockito.verify(mockCb, Mockito.atLeastOnce()).transferred(Mockito.eq((long) expected.length));
    }
}
