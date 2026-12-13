package com.cedarsoftware.util;

// com.cedarsoftware.util.IOUtilities
// public static void transfer(InputStream s, File f, TransferCallback cb) throws Exception
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

import java.io.*;

public class IOUtilities_transfer_4_STest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare deterministic input data
        byte[] data = new byte[2048];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 256);
        }
        InputStream source = new ByteArrayInputStream(data);

        // Create a temporary file for the destination
        File dest = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        dest.deleteOnExit();

        // Mock the TransferCallback
        TransferCallback callback = mock(TransferCallback.class);

        // Execute the method under test
        IOUtilities.transfer(source, dest, callback);

        // Verify that the file was created and its length matches the input data length
        assertTrue("Destination file should exist", dest.exists());
        assertEquals("File length must match input length", data.length, dest.length());

        // Verify the file content is identical to the source data
        try (InputStream fis = new FileInputStream(dest)) {
            byte[] readBack = new byte[data.length];
            int read;
            int offset = 0;
            while ((read = fis.read(readBack, offset, readBack.length - offset)) != -1) {
                offset += read;
                if (offset == readBack.length) break;
            }
            assertEquals("All bytes should be read from the file", data.length, offset);
            assertArrayEquals("File content must equal source data", data, readBack);
        }

        // Capture the bytes reported to the callback and ensure the total transferred equals the data length
        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        // The TransferCallback method takes a primitive long, so we need to unbox the captured Long.
        verify(callback, atLeastOnce()).transferred(captor.capture().longValue());

        // The callback may be invoked multiple times; the final reported value should be the total size
        long lastReported = captor.getAllValues()
                                 .get(captor.getAllValues().size() - 1);
        assertThat("Callback should report total transferred bytes", lastReported,
                Matchers.equalTo((long) data.length));
    }
}
