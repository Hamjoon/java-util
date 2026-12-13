package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Random;

public class IOUtilities_transfer_7_SBDTest {

    @Test
    public void testTransfer() throws IOException {
        // Create a deterministic but non‑trivial byte array (larger than typical buffer sizes)
        byte[] source = new byte[20_000];
        new Random(12345L).nextBytes(source);

        // Prepare input and output streams
        ByteArrayInputStream in = new ByteArrayInputStream(source);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Exercise the method under test
        IOUtilities.transfer(in, out);

        // Verify that all bytes were transferred unchanged
        assertArrayEquals("The output stream should contain exactly the bytes read from the input stream",
                source, out.toByteArray());

        // Verify that the input stream is exhausted after the transfer
        assertEquals("Input stream should be at EOF after transfer", -1, in.read());
    }
}
