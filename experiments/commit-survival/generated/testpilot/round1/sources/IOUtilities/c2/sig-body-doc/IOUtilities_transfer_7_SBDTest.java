package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class IOUtilities_transfer_7_SBDTest {

    @Test
    public void testTransfer() throws IOException {
        // ----- Normal data transfer -----
        // Create a deterministic byte array (size > typical buffer to force multiple reads)
        byte[] source = new byte[2048];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) (i & 0xFF);
        }

        InputStream in = new ByteArrayInputStream(source);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Execute the method under test
        IOUtilities.transfer(in, out);

        // Verify that all bytes were copied exactly
        byte[] result = out.toByteArray();
        assertArrayEquals("The output bytes must exactly match the input bytes", source, result);

        // ----- Empty stream handling -----
        InputStream emptyIn = new ByteArrayInputStream(new byte[0]);
        ByteArrayOutputStream emptyOut = new ByteArrayOutputStream();

        IOUtilities.transfer(emptyIn, emptyOut);

        // An empty input should produce an empty output
        assertEquals("Transferring an empty stream should result in zero bytes written", 0, emptyOut.size());
    }
}
