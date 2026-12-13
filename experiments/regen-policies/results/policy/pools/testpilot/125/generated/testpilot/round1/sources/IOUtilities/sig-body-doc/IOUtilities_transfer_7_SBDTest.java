package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream)}.
 */
public class IOUtilities_transfer_7_SBDTest {

    @Test
    public void testTransfer() throws Exception {
        // Prepare a payload larger than the internal buffer to force multiple reads/writes.
        byte[] payload = new byte[20_000];
        for (int i = 0; i < payload.length; i++) {
            payload[i] = (byte) (i % 256);
        }

        // Real streams for functional verification.
        ByteArrayInputStream realIn = new ByteArrayInputStream(payload);
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();

        // Spy the streams to verify that close() is never invoked by the method.
        InputStream spyIn = Mockito.spy(realIn);
        OutputStream spyOut = Mockito.spy(realOut);

        // Execute the method under test.
        IOUtilities.transfer(spyIn, spyOut);

        // Verify that the data was transferred exactly.
        assertArrayEquals("The output stream should contain exactly the bytes read from the input stream",
                payload, realOut.toByteArray());

        // Verify that the method did not close either stream.
        Mockito.verify(spyIn, Mockito.never()).close();
        Mockito.verify(spyOut, Mockito.never()).close();

        // Additional sanity check: the input stream should now be at EOF.
        assertEquals("After transfer the input stream should be exhausted", -1, spyIn.read());
    }
}
