package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;

/**
 * Tests for {@link IOUtilities#transfer(java.io.InputStream, java.io.OutputStream)}.
 */
public class IOUtilities_transfer_7_STest {

    @Test
    public void testTransfer() throws Exception {
        // -------------------------------------------------
        // 1) Normal copy – the output must contain exactly the
        //    bytes that were read from the input.
        // -------------------------------------------------
        byte[] data = new byte[1024];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i & 0xFF);
        }

        ByteArrayInputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.transfer(in, out);

        assertArrayEquals("The transferred bytes must match the source", data, out.toByteArray());

        // -------------------------------------------------
        // 2) The method must not close the streams – we can still
        //    use them after the call.
        // -------------------------------------------------
        // Reset the input stream (ByteArrayInputStream supports reset)
        in.reset();
        // Write an extra byte to the output stream after the transfer
        out.reset();
        out.write(0x5A);
        assertEquals("Output stream should still be usable after transfer", 1, out.size());

        // -------------------------------------------------
        // 3) Propagation of IOException – if the input throws,
        //    the method must let the exception bubble up.
        // -------------------------------------------------
        InputStream badIn = Mockito.mock(InputStream.class);
        // Ensure both overloads of read() throw the exception.
        Mockito.when(badIn.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("forced failure"));
        Mockito.when(badIn.read())
               .thenThrow(new IOException("forced failure"));

        OutputStream dummyOut = new ByteArrayOutputStream();

        try {
            IOUtilities.transfer(badIn, dummyOut);
            fail("Expected IOException to be thrown from transfer");
        } catch (IOException e) {
            assertThat(e.getMessage(), Matchers.containsString("forced"));
        }
    }
}
