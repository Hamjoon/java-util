package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream, TransferCallback)}.
 */
public class IOUtilities_transfer_5_SDTest {

    @Test
    public void testTransfer() throws IOException {
        // Prepare test data
        byte[] data = new byte[1024];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 256);
        }

        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Create a mock TransferCallback
        TransferCallback callback = Mockito.mock(TransferCallback.class);

        // Perform the transfer
        IOUtilities.transfer(in, out, callback);

        // Verify that all bytes were transferred correctly
        byte[] result = out.toByteArray();
        assertThat("Output length should match input length", result.length, is(data.length));
        assertArrayEquals("Output bytes must equal input bytes", data, result);

        // Capture the callback arguments (the callback reports the number of bytes transferred per call)
        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        Mockito.verify(callback, Mockito.atLeastOnce()).transferred(captor.capture());

        // The sum of all transferred byte counts should equal the total number of bytes
        long totalTransferred = captor.getAllValues().stream()
                                      .mapToLong(Long::longValue)
                                      .sum();

        assertThat("Callback should report total transferred bytes equal to input size",
                totalTransferred, is((long) data.length));
    }
}
