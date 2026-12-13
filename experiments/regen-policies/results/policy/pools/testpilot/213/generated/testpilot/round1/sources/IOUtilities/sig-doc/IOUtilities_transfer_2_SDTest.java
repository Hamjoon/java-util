package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.OutputStream;
import java.net.URLConnection;
import java.nio.file.Files;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_2_SDTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary file with known content
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        File source = File.createTempFile("ioUtilTransferTest", ".txt");
        source.deleteOnExit();
        Files.write(source.toPath(), expected);

        // mock a URLConnection that returns a controllable OutputStream
        URLConnection mockConn = mock(URLConnection.class);
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        // URLConnection#getOutputStream returns an OutputStream; we give it our capture stream
        when(mockConn.getOutputStream()).thenReturn(captured);

        // ----- act -----------------------------------------------------------
        // invoke the method under test (no callback needed for this simple verification)
        IOUtilities.transfer(source, mockConn, null);

        // ----- assert --------------------------------------------------------
        // verify that the connection's output stream was obtained exactly once
        verify(mockConn, times(1)).getOutputStream();

        // the bytes written to the mock output stream must match the file's bytes
        byte[] actual = captured.toByteArray();
        assertArrayEquals("Transferred bytes must equal source file bytes", expected, actual);
    }
}
