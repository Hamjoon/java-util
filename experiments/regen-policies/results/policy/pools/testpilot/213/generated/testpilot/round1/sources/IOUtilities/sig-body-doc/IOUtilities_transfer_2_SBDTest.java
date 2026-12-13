package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URLConnection;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_2_SBDTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- arrange -------------------------------------------------------
        // 1. create a temporary file with known content
        File source = File.createTempFile("ioUtilTest", ".txt");
        source.deleteOnExit();
        byte[] payload = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(source)) {
            fos.write(payload);
        }

        // 2. mock a URLConnection that returns a controllable OutputStream
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        URLConnection mockConn = mock(URLConnection.class);
        when(mockConn.getOutputStream()).thenReturn(capturedOut);

        // 3. mock a TransferCallback that always allows the transfer to continue
        TransferCallback mockCb = mock(TransferCallback.class);
        // assume the callback returns true to continue the transfer
        when(mockCb.progress(anyLong())).thenReturn(true);

        // ----- act -----------------------------------------------------------
        IOUtilities.transfer(source, mockConn, mockCb);

        // ----- assert --------------------------------------------------------
        // 1. the data written to the connection's output stream must equal the file content
        assertArrayEquals("The transferred bytes must match the source file bytes",
                payload, capturedOut.toByteArray());

        // 2. the callback should have been invoked at least once
        verify(mockCb, atLeastOnce()).progress(anyLong());

        // 3. capture the arguments passed to the callback to ensure the final call reports the full length
        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        verify(mockCb, atLeast(1)).progress(captor.capture());
        // the last reported value should be the total number of bytes transferred
        assertThat("Callback should eventually report the total number of bytes transferred",
                captor.getAllValues().get(captor.getAllValues().size() - 1), is((long) payload.length));
    }
}
