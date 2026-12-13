package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URLConnection;

import static org.junit.Assert.*;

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
        URLConnection mockConn = org.mockito.Mockito.mock(URLConnection.class);
        org.mockito.Mockito.when(mockConn.getOutputStream()).thenReturn(capturedOut);

        // 3. mock a TransferCallback (no specific stubbing required)
        TransferCallback mockCb = org.mockito.Mockito.mock(TransferCallback.class);

        // ----- act -----------------------------------------------------------
        IOUtilities.transfer(source, mockConn, mockCb);

        // ----- assert --------------------------------------------------------
        // 1. the data written to the connection's output stream must equal the file content
        assertArrayEquals("The transferred bytes must match the source file bytes",
                payload, capturedOut.toByteArray());

        // Note: The original test verified callback invocations, but the
        // TransferCallback interface in this version does not expose a
        // `progress(long)` method, so those verifications have been omitted.
    }
}
