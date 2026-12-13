package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Random;

public class IOUtilities_transfer_7_SUTest {

    @Test
    public void testTransfer() throws IOException {
        // Prepare a deterministic but non‑trivial byte array
        byte[] expected = new byte[4096];
        new Random(12345L).nextBytes(expected);

        // Input stream containing the data
        ByteArrayInputStream in = new ByteArrayInputStream(expected);

        // Output stream to receive the transferred data
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Perform the transfer
        IOUtilities.transfer(in, out);

        // Verify that the output contains exactly the same bytes as the input
        byte[] actual = out.toByteArray();
        assertArrayEquals("The transferred bytes should match the source bytes", expected, actual);

        // Verify that the input stream is exhausted (read returns -1)
        assertEquals("Input stream should be at EOF after transfer", -1, in.read());

        // Verify that the output stream is still open and can accept more data
        out.write(0x7F);
        assertEquals("Output stream should still be writable after transfer", 0x7F, out.toByteArray()[out.size() - 1] & 0xFF);
    }
}
