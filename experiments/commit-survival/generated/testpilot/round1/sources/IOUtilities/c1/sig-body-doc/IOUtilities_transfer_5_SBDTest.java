package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream, TransferCallback)}.
 */
public class IOUtilities_transfer_5_SBDTest {

    /**
     * Verifies that data is transferred correctly, that the callback is invoked for each chunk,
     * and that a cancellation request stops further transfer.
     */
    @Test
    public void testTransfer() throws IOException {
        // --- arrange ---------------------------------------------------------
        // source data: 10 bytes 0..9
        final byte[] source = new byte[10];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) i;
        }

        // InputStream that returns exactly one byte per read(byte[], …) call
        InputStream in = new InputStream() {
            private int pos = 0;

            @Override
            public int read() {
                if (pos >= source.length) {
                    return -1;
                }
                return source[pos++] & 0xFF;
            }

            @Override
            public int read(byte[] b, int off, int len) {
                if (pos >= source.length) {
                    return -1;
                }
                b[off] = source[pos++];
                return 1; // always one byte per call
            }
        };

        OutputStream out = new ByteArrayOutputStream();

        // mock TransferCallback
        TransferCallback cb = Mockito.mock(TransferCallback.class);
        // first call: not cancelled, second call: cancelled
        Mockito.when(cb.isCancelled()).thenReturn(false, true);

        // --- act -------------------------------------------------------------
        IOUtilities.transfer(in, out, cb);

        // --- assert ----------------------------------------------------------
        // Only the first two bytes should have been written because of cancellation after the second chunk
        byte[] result = ((ByteArrayOutputStream) out).toByteArray();
        assertThat("Output should contain exactly two bytes", result.length, is(2));
        assertArrayEquals("First two bytes must match source", new byte[]{0, 1}, result);

        // Verify that bytesTransferred was called exactly twice with a count of 1 each time
        ArgumentCaptor<Integer> countCaptor = ArgumentCaptor.forClass(Integer.class);
        Mockito.verify(cb, Mockito.times(2))
                .bytesTransferred(Mockito.any(byte[].class), countCaptor.capture());
        for (Integer cnt : countCaptor.getAllValues()) {
            assertThat("Each transfer chunk should be of size 1", cnt, is(1));
        }

        // Verify that isCancelled was consulted after each callback invocation
        Mockito.verify(cb, Mockito.atLeast(2)).isCancelled();
    }
}
