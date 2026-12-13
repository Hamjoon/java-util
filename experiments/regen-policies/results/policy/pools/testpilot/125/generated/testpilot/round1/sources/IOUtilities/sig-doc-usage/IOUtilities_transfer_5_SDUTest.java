package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_5_SDUTest {

    @Test
    public void testTransfer() throws IOException {
        // Prepare a deterministic data set (1 KiB)
        byte[] data = new byte[1024];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i & 0xFF);
        }

        // Input and output streams
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Mock TransferCallback
        TransferCallback cb = mock(TransferCallback.class);
        // Callback never cancels the operation
        when(cb.isCancelled()).thenReturn(false);

        // Perform the transfer
        IOUtilities.transfer(in, out, cb);

        // Verify that all bytes were transferred correctly
        assertArrayEquals("Output stream should contain exactly the input data", data, out.toByteArray());

        // Verify that the callback was invoked at least once with the correct total byte count
        ArgumentCaptor<byte[]> bufferCaptor = ArgumentCaptor.forClass(byte[].class);
        ArgumentCaptor<Integer> countCaptor   = ArgumentCaptor.forClass(Integer.class);
        verify(cb, atLeastOnce()).bytesTransferred(bufferCaptor.capture(), countCaptor.capture());

        int totalReported = 0;
        for (Integer cnt : countCaptor.getAllValues()) {
            totalReported += cnt;
        }
        assertEquals("Callback should report the total number of transferred bytes", data.length, totalReported);

        // Verify that the cancellation check was performed (at least once)
        verify(cb, atLeastOnce()).isCancelled();

        // Ensure that the method does NOT close the streams (ByteArrayInputStream throws if closed)
        // After transfer the stream is at EOF but still usable.
        assertEquals("Input stream should be at EOF, not closed", -1, in.read());
    }
}
