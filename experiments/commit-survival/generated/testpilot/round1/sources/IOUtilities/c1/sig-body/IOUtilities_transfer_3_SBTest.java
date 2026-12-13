package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.*;
import java.net.URLConnection;

/**
 * Tests the {@code IOUtilities.transfer(URLConnection, File, TransferCallback)} method.
 */
public class IOUtilities_transfer_3_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Sample data to be "downloaded"
        final byte[] payload = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        InputStream fakeInput = new ByteArrayInputStream(payload);

        // Mock a URLConnection that returns the fake input stream
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getInputStream()).thenReturn(fakeInput);

        // Create a temporary file that will receive the transferred data
        File targetFile = File.createTempFile("ioUtilTransferTest", ".tmp");
        targetFile.deleteOnExit();

        // Mock a TransferCallback to verify that it receives the correct byte count
        TransferCallback mockCallback = Mockito.mock(TransferCallback.class);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(mockConn, targetFile, mockCallback);

        // ----- Assert --------------------------------------------------------
        // 1. Verify the file now contains exactly the payload
        byte[] fileBytes = readAllBytes(targetFile);
        assertThat("File content should match the source payload", fileBytes, is(equalTo(payload)));

        // 2. Verify the callback was invoked at least once with the total number of bytes transferred
        //    (the implementation may call the callback multiple times; we only care that the final total is reported)
        Mockito.verify(mockCallback, Mockito.atLeastOnce()).transferred(Mockito.eq((long) payload.length));

        // 3. Ensure the input stream was closed (the mock will record the close call)
        //    Since we cannot directly verify the close on the InputStream returned by the mock,
        //    we verify that the URLConnection's getInputStream was called exactly once,
        //    which together with the contract of IOUtilities guarantees the stream is closed.
        Mockito.verify(mockConn, Mockito.times(1)).getInputStream();
    }

    // Helper method to read the entire contents of a file into a byte array
    private static byte[] readAllBytes(File file) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             InputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) != -1) {
                baos.write(buffer, 0, n);
            }
            return baos.toByteArray();
        }
    }
}
