package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream, TransferCallback)}.
 */
public class IOUtilities_transfer_5_SBDTest {

    @Test
    public void testTransfer() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a deterministic payload larger than the internal buffer.
        // --------------------------------------------------------------------
        byte[] payload = new byte[20_000];
        for (int i = 0; i < payload.length; i++) {
            payload[i] = (byte) (i % 256);
        }

        // --------------------------------------------------------------------
        // 2. Normal (non‑cancelling) transfer – verify full copy and callback.
        // --------------------------------------------------------------------
        InputStream inFull = new ByteArrayInputStream(payload);
        ByteArrayOutputStream outFull = new ByteArrayOutputStream();

        IOUtilities.TransferCallback cbFull = Mockito.mock(IOUtilities.TransferCallback.class);
        // callback never cancels
        Mockito.when(cbFull.isCancelled()).thenReturn(false);

        // perform the transfer
        IOUtilities.transfer(inFull, outFull, cbFull);

        // the output must be identical to the input
        assertArrayEquals("Full transfer should copy all bytes", payload, outFull.toByteArray());

        // the callback must have been invoked at least once and never reported cancellation
        Mockito.verify(cbFull, Mockito.atLeastOnce())
                .bytesTransferred(Mockito.any(byte[].class), Mockito.anyInt());

        // The implementation may query isCancelled before each iteration; we only need to
        // ensure that it never reports cancellation during a normal transfer.
        Mockito.verify(cbFull, Mockito.atLeastOnce()).isCancelled();

        // --------------------------------------------------------------------
        // 3. Cancelling transfer – verify early termination.
        // --------------------------------------------------------------------
        // Reflectively obtain the internal buffer size used by IOUtilities.
        Field bufField = IOUtilities.class.getDeclaredField("TRANSFER_BUFFER");
        bufField.setAccessible(true);
        int bufferSize = bufField.getInt(null);

        InputStream inCancel = new ByteArrayInputStream(payload);
        ByteArrayOutputStream outCancel = new ByteArrayOutputStream();

        IOUtilities.TransferCallback cbCancel = Mockito.mock(IOUtilities.TransferCallback.class);
        AtomicBoolean cancelled = new AtomicBoolean(false);
        // After the first bytesTransferred call we signal cancellation.
        Mockito.doAnswer(inv -> {
            cancelled.set(true);
            return null;
        }).when(cbCancel).bytesTransferred(Mockito.any(byte[].class), Mockito.anyInt());
        Mockito.when(cbCancel.isCancelled()).thenAnswer(inv -> cancelled.get());

        // perform the transfer that should stop after the first buffer
        IOUtilities.transfer(inCancel, outCancel, cbCancel);

        // Expected length is the size of the first buffer (or the whole payload if it is smaller)
        int expectedLength = Math.min(payload.length, bufferSize);
        assertThat("Cancelled transfer should stop after first buffer",
                outCancel.size(), is(expectedLength));

        // Verify that the callback was called exactly once and that cancellation was queried.
        Mockito.verify(cbCancel, Mockito.times(1))
                .bytesTransferred(Mockito.any(byte[].class), Mockito.eq(expectedLength));
        Mockito.verify(cbCancel, Mockito.atLeastOnce()).isCancelled();
    }
}
