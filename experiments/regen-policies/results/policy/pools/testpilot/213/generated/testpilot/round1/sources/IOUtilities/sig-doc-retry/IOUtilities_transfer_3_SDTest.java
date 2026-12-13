package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.*;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Tests {@link IOUtilities#transfer(URLConnection, File, TransferCallback)}.
 */
public class IOUtilities_transfer_3_SDTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Data that will be "downloaded" from the mocked URLConnection.
        final byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Mock a URLConnection that returns an InputStream over the data.
        URLConnection mockConn = org.mockito.Mockito.mock(URLConnection.class);
        org.mockito.Mockito.when(mockConn.getInputStream()).thenReturn(new ByteArrayInputStream(expected));
        // Some implementations of transfer() use content length for progress reporting.
        org.mockito.Mockito.when(mockConn.getContentLengthLong()).thenReturn((long) expected.length);
        // No compression header – we are testing the plain‑stream path.
        org.mockito.Mockito.when(mockConn.getHeaderField("Content-Encoding")).thenReturn(null);

        // Create a temporary file that will receive the transferred data.
        File target = Files.createTempFile("ioUtilTransferTest", ".tmp").toFile();
        target.deleteOnExit();

        // ----- Act -----------------------------------------------------------
        // Pass null for the callback – the test only verifies the data transfer.
        IOUtilities.transfer(mockConn, target, null);

        // ----- Assert --------------------------------------------------------
        // Verify the file now contains exactly the expected bytes.
        byte[] actual = Files.readAllBytes(target.toPath());
        assertArrayEquals("File content should match the source stream", expected, actual);
    }
}
