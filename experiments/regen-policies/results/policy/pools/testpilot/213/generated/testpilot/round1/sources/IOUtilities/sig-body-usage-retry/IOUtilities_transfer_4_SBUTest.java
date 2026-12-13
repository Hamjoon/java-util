package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_4_SBUTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare source data
        byte[] source = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(source);

        // Create a temporary file for the destination
        File dest = File.createTempFile("ioUtilTransferTest", ".tmp");
        dest.deleteOnExit();

        // Mock the TransferCallback
        TransferCallback callback = mock(TransferCallback.class);

        // Perform the transfer
        IOUtilities.transfer(in, dest, callback);

        // Verify file content matches source
        byte[] written = Files.readAllBytes(dest.toPath());
        assertArrayEquals("File content should be identical to source data", source, written);

        // Capture the arguments passed to the callback
        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        verify(callback, atLeastOnce()).transferred(captor.capture());

        // The last callback invocation should report the total number of bytes transferred
        Long lastReported = captor.getAllValues()
                                 .get(captor.getAllValues().size() - 1);
        assertThat("Callback should report total bytes transferred", lastReported, is((long) source.length));
    }
}
