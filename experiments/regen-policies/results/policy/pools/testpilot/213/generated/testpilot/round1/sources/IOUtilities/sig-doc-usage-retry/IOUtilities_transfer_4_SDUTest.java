package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class IOUtilities_transfer_4_SDUTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare source data
        byte[] source = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(source);

        // Create a temporary destination file
        File dest = File.createTempFile("ioUtilTest", ".tmp");
        dest.deleteOnExit();

        // Mock TransferCallback (inner interface of IOUtilities)
        IOUtilities.TransferCallback callback = Mockito.mock(IOUtilities.TransferCallback.class);
        // The transfer should never be cancelled
        Mockito.when(callback.isCancelled()).thenReturn(false);

        // Perform the transfer
        IOUtilities.transfer(in, dest, callback);

        // Verify file content matches source
        byte[] written = Files.readAllBytes(dest.toPath());
        assertArrayEquals("File content must match the source bytes", source, written);

        // Verify callback interactions
        // start should be called once with the total number of bytes
        Mockito.verify(callback, Mockito.times(1)).start((long) source.length);

        // progress should be called at least once and the final call should report the total bytes transferred
        ArgumentCaptor<Long> progressCaptor = ArgumentCaptor.forClass(Long.class);
        Mockito.verify(callback, Mockito.atLeastOnce()).progress(progressCaptor.capture());
        assertThat("Progress must eventually report the total number of bytes transferred",
                progressCaptor.getAllValues(), hasItem((long) source.length));

        // done should be called once after successful transfer
        Mockito.verify(callback, Mockito.times(1)).done();

        // isCancelled should be queried at least once during the transfer
        Mockito.verify(callback, Mockito.atLeastOnce()).isCancelled();
    }
}
