package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.mockito.invocation.InvocationOnMock;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream, TransferCallback)}.
 */
public class IOUtilities_transfer_5_SBDTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a payload larger than the internal buffer (default 8192) to force
        // multiple read/write cycles.
        final int payloadSize = 20_000;
        byte[] payload = new byte[payloadSize];
        for (int i = 0; i < payloadSize; i++) {
            payload[i] = (byte) (i & 0xFF);
        }

        InputStream in = new ByteArrayInputStream(payload);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // mock the TransferCallback
        IOUtilities.TransferCallback cb = Mockito.mock(IOUtilities.TransferCallback.class);

        // capture the count argument of the first bytesTransferred call
        final int[] firstChunkSize = new int[1];
        Mockito.doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) {
                // arguments: (byte[] buffer, int count)
                int count = invocation.getArgument(1);
                // store the count only for the first invocation
                if (firstChunkSize[0] == 0) {
                    firstChunkSize[0] = count;
                }
                return null;
            }
        }).when(cb).bytesTransferred(Mockito.any(byte[].class), Mockito.anyInt());

        // make the callback report cancellation after the first chunk
        Mockito.when(cb.isCancelled()).thenReturn(false, true);

        // ----- act -----------------------------------------------------------
        IOUtilities.transfer(in, out, cb);

        // ----- assert --------------------------------------------------------
        byte[] result = out.toByteArray();

        // the transfer should have stopped after the first chunk because of cancellation
        assertThat("Result length should equal the size of the first transferred chunk",
                result.length, is(firstChunkSize[0]));

        // the bytes transferred should match the beginning of the original payload
        assertArrayEquals("Transferred bytes must match the source data up to the first chunk",
                Arrays.copyOfRange(payload, 0, firstChunkSize[0]), result);

        // verify that the callback was invoked at least once for bytesTransferred
        Mockito.verify(cb, Mockito.atLeastOnce()).bytesTransferred(Mockito.any(byte[].class), Mockito.anyInt());

        // verify that isCancelled was consulted (it should have been called at least once)
        Mockito.verify(cb, Mockito.atLeastOnce()).isCancelled();
    }
}
