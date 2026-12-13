package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class IOUtilities_transfer_7_SBTest {

    @Test
    public void testTransfer() throws IOException {
        // Prepare a known byte pattern
        byte[] original = new byte[256];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) i;
        }

        // Input stream containing the data
        ByteArrayInputStream in = new ByteArrayInputStream(original);
        // Output stream to receive the transferred data
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Perform the transfer
        IOUtilities.transfer(in, out);

        // Verify that the output matches the input exactly
        byte[] transferred = out.toByteArray();
        assertArrayEquals("Transferred bytes should be identical to original", original, transferred);

        // Verify that the input stream is exhausted (read returns -1)
        assertEquals("Input stream should be at EOF after transfer", -1, in.read());

        // Verify that calling transfer on an empty stream produces no data and does not fail
        ByteArrayInputStream emptyIn = new ByteArrayInputStream(new byte[0]);
        ByteArrayOutputStream emptyOut = new ByteArrayOutputStream();
        IOUtilities.transfer(emptyIn, emptyOut);
        assertEquals("Empty output stream should have length 0", 0, emptyOut.size());
    }
}
