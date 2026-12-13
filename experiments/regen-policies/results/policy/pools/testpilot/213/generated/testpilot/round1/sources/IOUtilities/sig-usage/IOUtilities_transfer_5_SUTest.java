package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_5_SUTest {

    @Test
    public void testTransfer() throws IOException {
        // Prepare test data
        byte[] source = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(source);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Create a mock TransferCallback
        TransferCallback callback = mock(TransferCallback.class);

        // Execute the method under test
        IOUtilities.transfer(in, out, callback);

        // Verify that all bytes were transferred correctly
        assertArrayEquals("Output stream should contain exactly the source bytes", source, out.toByteArray());

        // Verify that the callback was notified at least once with the total number of bytes transferred
        // The contract of TransferCallback (as used by IOUtilities) is a single method:
        //   void transferred(long bytes);
        // We expect it to be called with the total length of the source data.
        verify(callback, atLeastOnce()).transferred(source.length);
        // No other interactions should have occurred
        verifyNoMoreInteractions(callback);
    }
}
