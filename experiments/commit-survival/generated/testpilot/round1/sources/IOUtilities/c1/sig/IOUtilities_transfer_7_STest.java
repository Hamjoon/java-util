package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Random;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream)}.
 */
public class IOUtilities_transfer_7_STest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Normal transfer -------------------------------------------------
        // Create a deterministic random byte array.
        byte[] data = new byte[1024];
        new Random(0).nextBytes(data);

        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Perform the transfer.
        IOUtilities.transfer(in, out);

        // Verify that all bytes were copied exactly.
        assertArrayEquals("All bytes should be transferred unchanged", data, out.toByteArray());

        // The input stream should now be exhausted.
        assertEquals("Input stream should be at EOF after transfer", -1, in.read());

        // ----- Exceptional transfer --------------------------------------------
        // Mock an InputStream that returns one byte and then throws IOException.
        InputStream badIn = Mockito.mock(InputStream.class);
        OutputStream mockOut = Mockito.mock(OutputStream.class);

        // First call to read(byte[],int,int) returns 1 byte (value 0x55).
        // Second call throws an IOException.
        Mockito.when(badIn.read(any(byte[].class), anyInt(), anyInt()))
               .thenAnswer(invocation -> {
                   byte[] buf = invocation.getArgument(0);
                   buf[0] = (byte) 0x55;
                   return 1;               // one byte read
               })
               .thenThrow(new IOException("forced"));

        try {
            IOUtilities.transfer(badIn, mockOut);
            fail("Expected IOException to be propagated");
        } catch (IOException e) {
            assertEquals("forced", e.getMessage());
        }

        // Verify that the one byte that was read was written to the output.
        Mockito.verify(mockOut).write((int) 0x55);
        // No further writes should have occurred.
        Mockito.verifyNoMoreInteractions(mockOut);
    }
}
