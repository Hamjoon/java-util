package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Tests {@link IOUtilities#transfer(InputStream, OutputStream, TransferCallback)}.
 */
public class IOUtilities_transfer_5_SDTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare deterministic input data
        byte[] source = new byte[1024];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) (i & 0xFF);
        }
        InputStream in = new ByteArrayInputStream(source);
        OutputStream out = new ByteArrayOutputStream();

        // Mock a TransferCallback that always allows the transfer to continue
        TransferCallback cb = Mockito.mock(TransferCallback.class);
        Mockito.when(cb.progress(Mockito.anyLong())).thenReturn(true);

        // Execute the method under test
        IOUtilities.transfer(in, out, cb);

        // Verify that the output matches the input exactly
        assertArrayEquals("The transferred bytes must be identical to the source bytes",
                source, ((ByteArrayOutputStream) out).toByteArray());

        // Verify that the callback was invoked at least once
        Mockito.verify(cb, Mockito.atLeastOnce()).progress(Mockito.anyLong());

        // Capture all progress values and ensure the final value equals the total length
        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        Mockito.verify(cb, Mockito.atLeastOnce()).progress(captor.capture());
        Long lastProgress = captor.getAllValues()
                                 .get(captor.getAllValues().size() - 1);
        assertEquals("The final progress callback must report the total number of bytes transferred",
                source.length, lastProgress.longValue());
    }
}
