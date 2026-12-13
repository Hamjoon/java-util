package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Tests the {@code IOUtilities.transfer(InputStream, File, TransferCallback)} method.
 */
public class IOUtilities_transfer_4_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare test data
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(data);

        // Create a temporary file that will be deleted after the test
        File tempFile = File.createTempFile("ioUtilitiesTransferTest", ".tmp");
        tempFile.deleteOnExit();

        // Mock the TransferCallback – we only need to verify that it is invoked with the total byte count
        TransferCallback callback = Mockito.mock(TransferCallback.class);

        // Execute the method under test
        IOUtilities.transfer(in, tempFile, callback);

        // Verify that the file now contains exactly the bytes we supplied
        byte[] written = Files.readAllBytes(tempFile.toPath());
        assertArrayEquals("File content must match the input stream data", data, written);

        // Verify that the callback was called at least once and that the final call reported the full length
        // (the exact number of invocations is implementation‑dependent, so we only check the final value)
        Mockito.verify(callback, Mockito.atLeastOnce()).transferred(data.length);
    }
}
