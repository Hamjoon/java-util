package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class IOUtilities_transfer_5_SBDUTest {

    @Test
    public void testTransfer() throws Exception {
        // Create input data larger than the internal transfer buffer (default is 8192)
        byte[] data = new byte[20_000];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i & 0xFF);
        }

        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Mock a TransferCallback that cancels after the first chunk
        TransferCallback cb = mock(TransferCallback.class);
        // First call: not cancelled, second call: cancelled
        when(cb.isCancelled()).thenReturn(false).thenReturn(true);

        // Execute the method under test
        IOUtilities.transfer(in, out, cb);

        // Capture the count argument from the first bytesTransferred invocation
        ArgumentCaptor<Integer> countCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(cb, times(1)).bytesTransferred(any(byte[].class), countCaptor.capture());
        int firstChunkSize = countCaptor.getValue();

        // The output should contain exactly the bytes from the first chunk,
        // because the callback signaled cancellation after that chunk.
        assertEquals("Output length should equal the size of the first transferred chunk",
                     firstChunkSize, out.size());

        // Verify that the callback's cancellation check was performed
        verify(cb, atLeastOnce()).isCancelled();
    }
}
