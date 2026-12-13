package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Tests the {@link IOUtilities#transfer(InputStream, OutputStream, TransferCallback)} method.
 */
public class IOUtilities_transfer_5_STest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare deterministic input data
        byte[] source = new byte[1024];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) (i & 0xFF);
        }
        InputStream in = new ByteArrayInputStream(source);
        OutputStream out = new ByteArrayOutputStream();

        // Mock the TransferCallback
        IOUtilities.TransferCallback callback = Mockito.mock(IOUtilities.TransferCallback.class);

        // Execute the method under test
        IOUtilities.transfer(in, out, callback);

        // Verify that all bytes were transferred correctly
        assertArrayEquals("The output stream should contain exactly the bytes read from the input stream",
                source, out.toByteArray());

        // Capture the callback arguments to ensure the total number of transferred bytes equals the source length
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);
        Mockito.verify(callback, Mockito.atLeastOnce()).transferred(captor.capture());

        int totalReported = 0;
        for (Integer chunk : captor.getAllValues()) {
            totalReported += chunk;
        }
        assertEquals("The sum of bytes reported via the callback must equal the total number of bytes transferred",
                source.length, totalReported);
    }
}
