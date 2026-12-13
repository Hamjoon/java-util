package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.io.TransferCallback;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class IOUtilities_transfer_5_SDUTest {

    @Test
    public void testTransfer() throws IOException {
        // ----- arrange -------------------------------------------------------
        // create a deterministic byte array
        byte[] data = new byte[2048];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i & 0xFF);
        }

        InputStream in = new ByteArrayInputStream(data);
        OutputStream out = new ByteArrayOutputStream();

        // mock a TransferCallback – default isCancelled = false
        TransferCallback cb = Mockito.mock(TransferCallback.class);
        Mockito.when(cb.isCancelled()).thenReturn(false);

        // ----- act -----------------------------------------------------------
        IOUtilities.transfer(in, out, cb);

        // ----- assert --------------------------------------------------------
        // 1. All bytes must have been transferred unchanged
        assertArrayEquals("The output stream should contain exactly the input bytes",
                data, ((ByteArrayOutputStream) out).toByteArray());

        // 2. The callback's progress method must have been invoked at least once
        Mockito.verify(cb, Mockito.atLeastOnce()).progress(Mockito.anyLong());

        // 3. Capture the progress values and ensure the final reported value equals the total size
        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        Mockito.verify(cb, Mockito.atLeastOnce()).progress(captor.capture());
        Long lastProgress = captor.getAllValues()
                                 .get(captor.getAllValues().size() - 1);
        assertEquals("The final progress callback should report the total number of bytes transferred",
                (long) data.length, lastProgress.longValue());
    }
}
