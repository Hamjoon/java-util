package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream, TransferCallback)}.
 */
public class IOUtilities_transfer_5_SBTest {

    @Test
    public void testTransfer() throws IOException {
        // Prepare a small data set that will be read one byte at a time.
        final byte[] source = new byte[]{0, 1, 2, 3, 4};

        // Custom InputStream that returns at most one byte per read call.
        InputStream in = new InputStream() {
            private int pos = 0;

            @Override
            public int read() throws IOException {
                return (pos < source.length) ? (source[pos++] & 0xFF) : -1;
            }

            @Override
            public int read(byte[] b, int off, int len) throws IOException {
                // honour the contract of InputStream.read(byte[],int,int)
                if (b == null) {
                    throw new NullPointerException();
                }
                if (off < 0 || len < 0 || len > b.length - off) {
                    throw new IndexOutOfBoundsException();
                }
                if (pos >= source.length) {
                    return -1;
                }
                // return exactly one byte each call
                b[off] = source[pos++];
                return 1;
            }
        };

        OutputStream out = new ByteArrayOutputStream();

        // Mock the TransferCallback
        IOUtilities.TransferCallback cb = Mockito.mock(IOUtilities.TransferCallback.class);
        // No-op for the bytesTransferred method
        Mockito.doNothing().when(cb).bytesTransferred(Mockito.any(byte[].class), Mockito.anyInt());
        // Cancel after the third byte has been transferred (i.e., after three callbacks)
        Mockito.when(cb.isCancelled()).thenReturn(false, false, true);

        // Execute the method under test
        IOUtilities.transfer(in, out, cb);

        // Verify that only the first three bytes were written to the output
        byte[] expected = new byte[]{0, 1, 2};
        assertArrayEquals("Output should contain only the bytes transferred before cancellation",
                expected, ((ByteArrayOutputStream) out).toByteArray());

        // Verify that the callback was invoked exactly three times
        Mockito.verify(cb, Mockito.times(3))
                .bytesTransferred(Mockito.any(byte[].class), Mockito.anyInt());

        // Verify that isCancelled was consulted after each callback
        Mockito.verify(cb, Mockito.times(3)).isCancelled();
    }
}
