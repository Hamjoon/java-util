package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream, TransferCallback)}.
 */
public class IOUtilities_transfer_5_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // Obtain the internal buffer size used by IOUtilities (normally 8192)
        Field bufferField = IOUtilities.class.getDeclaredField("TRANSFER_BUFFER");
        bufferField.setAccessible(true);
        int bufferSize = (int) bufferField.get(null);
        assertTrue("Buffer size must be positive", bufferSize > 0);

        // Prepare input data that is larger than one buffer so the loop iterates at least twice
        byte[] data = new byte[bufferSize * 2];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 256);
        }

        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Mock the TransferCallback
        IOUtilities.TransferCallback cb = Mockito.mock(IOUtilities.TransferCallback.class);
        // After the first iteration we want the transfer to be cancelled.
        // The loop checks cb.isCancelled() after each bytesTransferred call.
        Mockito.when(cb.isCancelled()).thenReturn(true);

        // Perform the transfer
        IOUtilities.transfer(in, out, cb);

        // Verify that only one buffer's worth of data was written (because of cancellation)
        byte[] written = out.toByteArray();
        assertEquals("Only one buffer should have been transferred due to cancellation",
                bufferSize, written.length);
        // The written bytes should match the first buffer of the original data
        for (int i = 0; i < bufferSize; i++) {
            assertEquals("Byte at position " + i + " differs", data[i], written[i]);
        }

        // Capture the arguments passed to bytesTransferred
        ArgumentCaptor<byte[]> bufferCaptor = ArgumentCaptor.forClass(byte[].class);
        ArgumentCaptor<Integer> countCaptor = ArgumentCaptor.forClass(Integer.class);
        Mockito.verify(cb, Mockito.times(1)).bytesTransferred(bufferCaptor.capture(), countCaptor.capture());

        // The buffer passed to the callback should be the same size as the internal buffer
        assertThat(bufferCaptor.getValue().length, Matchers.greaterThanOrEqualTo(bufferSize));
        // The count reported should equal the number of bytes actually transferred in that call
        assertEquals(bufferSize, (int) countCaptor.getValue());

        // Verify that isCancelled was consulted at least once
        Mockito.verify(cb, Mockito.atLeastOnce()).isCancelled();
    }
}
