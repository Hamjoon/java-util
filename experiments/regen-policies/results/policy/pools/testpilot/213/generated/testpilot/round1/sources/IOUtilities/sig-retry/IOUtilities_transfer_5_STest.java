package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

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
        // Use a concrete ByteArrayOutputStream so we can inspect the written bytes
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Mock the TransferCallback
        IOUtilities.TransferCallback callback = Mockito.mock(IOUtilities.TransferCallback.class);

        // Execute the method under test
        IOUtilities.transfer(in, out, callback);

        // Verify that all bytes were transferred correctly
        assertArrayEquals(
                "The output stream should contain exactly the bytes read from the input stream",
                source,
                out.toByteArray()
        );

        // Verify that the callback was invoked at least once
        Mockito.verify(callback, Mockito.atLeastOnce()).transferred(Mockito.anyInt());

        // Sum all the values reported via the callback
        List<Invocation> invocations = Mockito.mockingDetails(callback).getInvocations();
        int totalReported = 0;
        for (Invocation invocation : invocations) {
            Object[] args = invocation.getArguments();
            if (args != null && args.length > 0 && args[0] instanceof Integer) {
                totalReported += (Integer) args[0];
            }
        }

        assertEquals(
                "The sum of bytes reported via the callback must equal the total number of bytes transferred",
                source.length,
                totalReported
        );
    }
}
