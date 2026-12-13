package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;

public class IOUtilities_transfer_5_SUTest {

    @Test
    public void testTransfer() throws IOException {
        // Prepare deterministic source data
        byte[] source = new byte[2048];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) (i % 256);
        }

        InputStream in = new ByteArrayInputStream(source);
        OutputStream out = new ByteArrayOutputStream();

        // Callback that records the total number of bytes reported as transferred
        final int[] reportedTotal = {0};
        TransferCallback callback = new TransferCallback() {
            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                // Accumulate the count; the actual byte array content is not needed for this test
                reportedTotal[0] += count;
            }

            @Override
            public boolean isCancelled() {
                return false; // never cancel
            }
        };

        // Perform the transfer
        IOUtilities.transfer(in, out, callback);

        // Verify that the output matches the input exactly
        assertArrayEquals("The transferred bytes must be identical to the source", source, ((ByteArrayOutputStream) out).toByteArray());

        // Verify that the callback reported the correct total number of bytes
        assertEquals("Callback should have been notified of the total number of bytes transferred",
                     source.length, reportedTotal[0]);
    }
}
