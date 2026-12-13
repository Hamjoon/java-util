package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.Arrays;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream, TransferCallback)}.
 * The test verifies that:
 * <ul>
 *   <li>Data is correctly copied from the input to the output stream.</li>
 *   <li>The {@code TransferCallback} receives the correct byte arrays and counts.</li>
 *   <li>Cancellation via {@code TransferCallback.isCancelled()} stops the transfer early.</li>
 * </ul>
 */
public class IOUtilities_transfer_5_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare a deterministic payload larger than the internal buffer size.
        byte[] source = new byte[10_000];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) (i & 0xFF);
        }
        InputStream in = new ByteArrayInputStream(source);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Mock the TransferCallback.
        TransferCallback cb = Mockito.mock(TransferCallback.class);
        // First call: not cancelled, second call: cancelled.
        Mockito.when(cb.isCancelled()).thenReturn(false, true);

        // Perform the transfer.
        IOUtilities.transfer(in, out, cb);

        // Determine the internal buffer size via reflection (default is 8192 in the library).
        Field bufferField = IOUtilities.class.getDeclaredField("TRANSFER_BUFFER");
        bufferField.setAccessible(true);
        int bufferSize = bufferField.getInt(null);

        // Expected number of bytes transferred: only the first buffer because we cancel after the first callback.
        int expectedBytes = Math.min(bufferSize, source.length);
        byte[] actual = out.toByteArray();

        // Verify the length matches the expected truncated length.
        assertThat("Output length should match the first buffer before cancellation", actual.length, is(expectedBytes));

        // Verify the content matches the first part of the source array.
        assertArrayEquals("Output content should equal the first chunk of the source data",
                Arrays.copyOf(source, expectedBytes), actual);

        // Capture the arguments passed to bytesTransferred.
        ArgumentCaptor<byte[]> bytesCaptor = ArgumentCaptor.forClass(byte[].class);
        ArgumentCaptor<Integer> countCaptor = ArgumentCaptor.forClass(Integer.class);
        Mockito.verify(cb, Mockito.atLeastOnce()).bytesTransferred(bytesCaptor.capture(), countCaptor.capture());

        // The first invocation should contain the exact number of bytes we expect.
        int firstCount = countCaptor.getAllValues().get(0);
        assertThat("First callback count should equal the transferred bytes", firstCount, is(expectedBytes));

        // Ensure isCancelled was consulted after the first callback.
        Mockito.verify(cb, Mockito.atLeast(1)).isCancelled();
    }
}
