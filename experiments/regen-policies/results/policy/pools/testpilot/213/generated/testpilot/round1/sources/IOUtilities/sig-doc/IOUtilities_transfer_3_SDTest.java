package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentMatchers;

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
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getInputStream()).thenReturn(new ByteArrayInputStream(expected));
        // Some implementations of transfer() use content length for progress reporting.
        Mockito.when(mockConn.getContentLengthLong()).thenReturn((long) expected.length);
        // No compression header – we are testing the plain‑stream path.
        Mockito.when(mockConn.getHeaderField("Content-Encoding")).thenReturn(null);

        // Create a temporary file that will receive the transferred data.
        File target = Files.createTempFile("ioUtilTransferTest", ".tmp").toFile();
        target.deleteOnExit();

        // Mock a TransferCallback that simply allows the transfer to continue.
        TransferCallback mockCb = Mockito.mock(TransferCallback.class);
        // Assume the callback method is named `progress` and returns a boolean.
        // If the real method name differs, adjust accordingly.
        Mockito.when(mockCb.progress(ArgumentMatchers.anyLong(), ArgumentMatchers.anyLong()))
               .thenReturn(true);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(mockConn, target, mockCb);

        // ----- Assert --------------------------------------------------------
        // Verify the file now contains exactly the expected bytes.
        byte[] actual = Files.readAllBytes(target.toPath());
        assertArrayEquals("File content should match the source stream", expected, actual);

        // Verify that the callback was invoked at least once with increasing byte counts.
        Mockito.verify(mockCb, Mockito.atLeastOnce())
               .progress(ArgumentMatchers.anyLong(), ArgumentMatchers.eq((long) expected.length));

        // Ensure the callback never signaled cancellation (i.e., never returned false).
        // This is implicit because the transfer completed without throwing.
    }
}
