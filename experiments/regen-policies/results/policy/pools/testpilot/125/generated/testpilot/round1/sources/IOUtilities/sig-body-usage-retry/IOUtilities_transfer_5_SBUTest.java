package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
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
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream, TransferCallback)}.
 */
public class IOUtilities_transfer_5_SBUTest {

    @Test
    public void testTransfer() throws Exception {
        // -------------------------------------------------
        // 1) Normal transfer – verify data integrity & callback
        // -------------------------------------------------
        byte[] sourceData = "Hello world! This is a test of IOUtilities.transfer.".getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(sourceData);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.TransferCallback callback = Mockito.mock(IOUtilities.TransferCallback.class);
        // never cancel
        Mockito.when(callback.isCancelled()).thenReturn(false);

        IOUtilities.transfer(in, out, callback);

        // data must be identical
        assertArrayEquals("All bytes must be transferred unchanged", sourceData, out.toByteArray());

        // callback must have been invoked at least once with the correct count
        ArgumentCaptor<byte[]> bytesCaptor = ArgumentCaptor.forClass(byte[].class);
        ArgumentCaptor<Integer> countCaptor = ArgumentCaptor.forClass(Integer.class);
        Mockito.verify(callback, Mockito.atLeastOnce())
               .bytesTransferred(bytesCaptor.capture(), countCaptor.capture());

        // the sum of all counts reported by the callback must equal the total length
        int totalReported = countCaptor.getAllValues().stream().mapToInt(Integer::intValue).sum();
        assertEquals("Callback must report total transferred bytes", sourceData.length, totalReported);

        // -------------------------------------------------
        // 2) Cancellation – verify transfer stops early
        // -------------------------------------------------
        // Build a payload larger than the internal buffer (default 8192). Use 20 KB.
        byte[] largeData = new byte[20 * 1024];
        for (int i = 0; i < largeData.length; i++) {
            largeData[i] = (byte) (i % 256);
        }

        InputStream largeIn = new ByteArrayInputStream(largeData);
        ByteArrayOutputStream largeOut = new ByteArrayOutputStream();

        IOUtilities.TransferCallback cancelCallback = Mockito.mock(IOUtilities.TransferCallback.class);
        // Cancel after the first iteration
        Mockito.when(cancelCallback.isCancelled()).thenReturn(true);
        // No need to stub bytesTransferred – we just want to capture the count

        IOUtilities.transfer(largeIn, largeOut, cancelCallback);

        // Capture the count from the single callback invocation
        ArgumentCaptor<Integer> cancelCountCaptor = ArgumentCaptor.forClass(Integer.class);
        Mockito.verify(cancelCallback, Mockito.times(1))
               .bytesTransferred(Mockito.any(byte[].class), cancelCountCaptor.capture());

        int transferred = cancelCountCaptor.getValue();
        assertThat("Cancelled transfer should write no more than the reported count", largeOut.size(), is(transferred));
        assertThat("Cancelled transfer should write fewer bytes than the source", largeOut.size(), lessThan(largeData.length));
    }
}
