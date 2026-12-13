package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code IOUtilities.transfer(InputStream, File, TransferCallback)} method.
 */
public class IOUtilities_transfer_4_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare test data
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        InputStream source = new ByteArrayInputStream(data);

        // Create a temporary file that will be written to
        File target = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        target.deleteOnExit();

        // Mock the TransferCallback
        TransferCallback callback = Mockito.mock(TransferCallback.class);

        // Execute the method under test
        IOUtilities.transfer(source, target, callback);

        // Verify that the file now contains exactly the data we supplied
        assertTrue("Target file should exist after transfer", target.exists());
        byte[] written = Files.readAllBytes(target.toPath());
        assertArrayEquals("File contents must match the source data", data, written);

        // Verify that the callback was notified of the total number of bytes transferred.
        // The contract of TransferCallback in Cedar's library is a single method:
        //   void transferred(long bytes);
        // We expect it to be called at least once with the total byte count.
        Mockito.verify(callback, Mockito.atLeastOnce()).transferred((long) data.length);
    }
}
