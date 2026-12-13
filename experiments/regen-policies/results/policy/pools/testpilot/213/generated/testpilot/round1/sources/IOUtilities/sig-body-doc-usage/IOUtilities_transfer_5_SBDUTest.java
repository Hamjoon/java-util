package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_5_SBDUTest {

    @Test
    public void testTransfer() throws IOException {
        // Prepare source data
        byte[] source = new byte[5000];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) (i % 256);
        }

        // Input and output streams
        InputStream in = new ByteArrayInputStream(source);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Mock TransferCallback
        TransferCallback cb = mock(TransferCallback.class);
        // Callback never cancels the transfer
        when(cb.isCancelled()).thenReturn(false);

        // Perform the transfer
        IOUtilities.transfer(in, out, cb);

        // Verify that the output matches the input
        byte[] result = out.toByteArray();
        assertArrayEquals("All bytes should be transferred unchanged", source, result);

        // Verify that the callback was invoked at least once
        verify(cb, atLeastOnce()).bytesTransferred(any(byte[].class), anyInt());

        // Capture the arguments passed to the callback to ensure correct counts
        ArgumentCaptor<byte[]> bufferCaptor = ArgumentCaptor.forClass(byte[].class);
        ArgumentCaptor<Integer> countCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(cb, atLeastOnce()).bytesTransferred(bufferCaptor.capture(), countCaptor.capture());

        // Sum all counts reported to the callback and compare with source length
        int totalReported = 0;
        for (Integer cnt : countCaptor.getAllValues()) {
            totalReported += cnt;
        }
        assertThat("Callback should report the total number of transferred bytes",
                totalReported, is(source.length));
    }
}
