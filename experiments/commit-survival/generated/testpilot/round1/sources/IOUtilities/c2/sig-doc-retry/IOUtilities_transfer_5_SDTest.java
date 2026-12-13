package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Tests the {@link IOUtilities#transfer(InputStream, OutputStream, TransferCallback)} method.
 */
public class IOUtilities_transfer_5_SDTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare deterministic input data
        byte[] source = new byte[2048];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) (i % 256);
        }

        InputStream in = new ByteArrayInputStream(source);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Mock the TransferCallback
        TransferCallback cb = Mockito.mock(TransferCallback.class);

        // Execute the method under test
        IOUtilities.transfer(in, out, cb);

        // Verify that the output matches the input exactly
        byte[] result = out.toByteArray();
        assertThat("Output stream should contain exactly the same bytes as the input stream",
                result, is(source));

        // Capture all callback invocations and sum the transferred byte counts
        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        Mockito.verify(cb, Mockito.atLeastOnce()).transferred(captor.capture());

        long totalTransferred = captor.getAllValues()
                                      .stream()
                                      .mapToLong(Long::longValue)
                                      .sum();

        // The callback should have reported the total number of bytes transferred
        assertEquals("Callback should report the total number of bytes transferred",
                source.length, totalTransferred);
    }
}
