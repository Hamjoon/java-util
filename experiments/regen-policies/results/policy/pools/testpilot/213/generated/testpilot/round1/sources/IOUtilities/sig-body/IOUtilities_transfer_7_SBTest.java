package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Random;

public class IOUtilities_transfer_7_SBTest {

    @Test
    public void testTransfer() throws IOException {
        // Prepare a random byte array of reasonable size to exercise the buffer loop
        byte[] original = new byte[1024];
        new Random().nextBytes(original);

        // Input stream containing the data
        ByteArrayInputStream in = new ByteArrayInputStream(original);
        // Output stream to receive the transferred data
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Perform the transfer
        IOUtilities.transfer(in, out);

        // Verify that the output matches the original input exactly
        byte[] transferred = out.toByteArray();
        assertArrayEquals("The transferred bytes should be identical to the source bytes", original, transferred);
    }
}
