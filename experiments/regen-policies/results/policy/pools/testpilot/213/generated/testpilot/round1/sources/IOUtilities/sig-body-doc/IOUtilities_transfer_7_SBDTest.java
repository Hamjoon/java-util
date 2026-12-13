package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Random;

public class IOUtilities_transfer_7_SBDTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare a deterministic but non‑trivial byte array
        byte[] source = new byte[4096];
        new Random(12345L).nextBytes(source);

        // Create streams
        InputStream in = new ByteArrayInputStream(source);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Perform the transfer
        IOUtilities.transfer(in, out);

        // Verify that all bytes were copied exactly
        byte[] result = out.toByteArray();
        assertArrayEquals("The output stream should contain exactly the same bytes as the input stream", source, result);

        // Verify that the input stream has been fully consumed but not closed
        // (ByteArrayInputStream does not throw when read after EOF, it just returns -1)
        assertEquals("Input stream should be at EOF after transfer", -1, in.read());

        // Verify that the output stream is still usable (e.g., we can write more data)
        out.write(0x7F);
        assertEquals("Additional byte should be appended correctly", 0x7F, out.toByteArray()[result.length] & 0xFF);
    }
}
