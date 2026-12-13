package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;

public class IOUtilities_transfer_7_SDUTest {

    @Test
    public void testTransfer() throws IOException {
        // Prepare a deterministic byte array (0..255)
        byte[] source = new byte[256];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) i;
        }

        // Input and output streams
        InputStream in = new ByteArrayInputStream(source);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Perform the transfer
        IOUtilities.transfer(in, out);

        // Verify that all bytes were copied correctly
        byte[] result = out.toByteArray();
        assertArrayEquals("The output bytes must match the input bytes", source, result);

        // Verify that the input stream is exhausted but not closed
        assertEquals("Input stream should be at EOF after transfer", 0, in.available());

        // Verify that the output stream is still usable after the transfer
        out.write(0x55);
        assertEquals("Output stream should remain open after transfer", 0x55,
                out.toByteArray()[out.size() - 1]);
    }
}
