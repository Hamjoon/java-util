package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link IOUtilities#transfer(java.io.InputStream, java.io.OutputStream, IOUtilities.TransferCallback)}.
 */
public class IOUtilities_transfer_5_SBTest {

    /**
     * Verifies that data is transferred correctly and that the {@link IOUtilities.TransferCallback}
     * is honoured – the callback receives the correct byte chunk and a cancellation request
     * stops further transfer.
     */
    @Test
    public void testTransfer() throws IOException {
        // --- Arrange ---------------------------------------------------------
        final byte[] source = "HelloWorld".getBytes("UTF-8"); // 10 bytes
        // InputStream that returns at most 3 bytes per read to force multiple loop iterations.
        InputStream in = new InputStream() {
            private int pos = 0;
            @Override
            public int read(byte[] b, int off, int len) {
                if (pos >= source.length) {
                    return -1;
                }
                int chunk = Math.min(3, source.length - pos);
                System.arraycopy(source, pos, b, off, chunk);
                pos += chunk;
                return chunk;
            }
            @Override
            public int read() {
                // Not used by the method under test.
                return -1;
            }
        };

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Mock TransferCallback
        IOUtilities.TransferCallback cb = Mockito.mock(IOUtilities.TransferCallback.class);
        AtomicBoolean cancelled = new AtomicBoolean(false);

        // After the first bytesTransferred call we mark the operation as cancelled.
        Mockito.doAnswer(new Answer<Void>() {
            private boolean firstCall = true;
            @Override
            public Void answer(InvocationOnMock invocation) {
                byte[] buf = invocation.getArgument(0);
                int count = invocation.getArgument(1);
                // Ensure the first chunk size is 3 (our InputStream chunk size)
                if (firstCall) {
                    assertEquals(3, count);
                    firstCall = false;
                    cancelled.set(true); // request cancellation after first chunk
                }
                return null;
            }
        }).when(cb).bytesTransferred(Mockito.any(byte[].class), Mockito.anyInt());

        Mockito.when(cb.isCancelled()).thenAnswer(invocation -> cancelled.get());

        // --- Act -------------------------------------------------------------
        IOUtilities.transfer(in, out, cb);

        // --- Assert ----------------------------------------------------------
        byte[] result = out.toByteArray();
        // Only the first 3 bytes should have been written because we cancelled after them.
        byte[] expected = new byte[3];
        System.arraycopy(source, 0, expected, 0, 3);
        assertArrayEquals("Output should contain only the first chunk before cancellation", expected, result);

        // Verify callback interactions
        Mockito.verify(cb, Mockito.times(1)).bytesTransferred(Mockito.any(byte[].class), Mockito.eq(3));
        Mockito.verify(cb, Mockito.atLeastOnce()).isCancelled();
    }
}
