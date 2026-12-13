package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_4_SUTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare test data
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        InputStream source = new ByteArrayInputStream(original);

        // Create a temporary file that will receive the data
        Path tempPath = Files.createTempFile("ioUtilitiesTransferTest", ".tmp");
        File destFile = tempPath.toFile();
        destFile.deleteOnExit();

        // Mock a TransferCallback
        TransferCallback callback = mock(TransferCallback.class);
        // By default, isCancelled returns false so the transfer proceeds
        when(callback.isCancelled()).thenReturn(false);

        // Perform the transfer
        IOUtilities.transfer(source, destFile, callback);

        // Verify that the file now contains exactly the original bytes
        byte[] written = Files.readAllBytes(tempPath);
        assertThat(written, is(equalTo(original)));

        // Verify that the callback was invoked at least once with the correct total count.
        // The exact number of invocations depends on the internal buffer size of IOUtilities,
        // but the sum of all 'count' arguments should equal the total length.
        // Capture the arguments to compute the total transferred bytes.
        verify(callback, atLeastOnce()).bytesTransferred(
                org.mockito.ArgumentMatchers.any(byte[].class), anyInt());

        // Compute the total bytes reported via the callback
        // (using an ArgumentCaptor for thoroughness)
        org.mockito.ArgumentCaptor<Integer> countCaptor = org.mockito.ArgumentCaptor.forClass(Integer.class);
        verify(callback, atLeastOnce()).bytesTransferred(
                org.mockito.ArgumentMatchers.any(byte[].class), countCaptor.capture());
        int totalReported = countCaptor.getAllValues().stream().mapToInt(Integer::intValue).sum();
        assertEquals("Callback should report the total number of bytes transferred",
                     original.length, totalReported);

        // Ensure that isCancelled was queried (could be zero or more times)
        verify(callback, atLeastOnce()).isCancelled();
    }
}
