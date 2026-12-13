package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream, TransferCallback)}.
 */
public class IOUtilities_transfer_5_SDTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare a deterministic payload
        byte[] payload = new byte[1024];
        for (int i = 0; i < payload.length; i++) {
            payload[i] = (byte) (i & 0xFF);
        }

        InputStream in = new ByteArrayInputStream(payload);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Mock the callback – it should never signal cancellation
        IOUtilities.TransferCallback callback = Mockito.mock(IOUtilities.TransferCallback.class);
        Mockito.when(callback.isCancelled()).thenReturn(false);

        // Execute the method under test
        IOUtilities.transfer(in, out, callback);

        // Verify that the bytes were transferred unchanged
        assertArrayEquals("The output stream must contain exactly the bytes read from the input stream",
                payload, out.toByteArray());

        // Verify that progress was reported at least once
        Mockito.verify(callback, Mockito.atLeastOnce()).progress(Mockito.anyLong());

        // Verify that the final progress report equals the total number of bytes transferred
        Mockito.verify(callback).progress((long) payload.length);
    }
}
