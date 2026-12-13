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
import java.util.Random;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream)}.
 */
public class IOUtilities_transfer_7_SDUTest {

    @Test
    public void testTransfer() throws Exception {
        // ------------------------------------------------------------
        // 1. Normal transfer – verify all bytes are copied correctly.
        // ------------------------------------------------------------
        byte[] data = new byte[2048];
        new Random().nextBytes(data);
        ByteArrayInputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.transfer(in, out);

        // The output must contain exactly the same bytes as the input.
        assertArrayEquals("Output bytes must match input bytes", data, out.toByteArray());

        // The method must NOT close the streams – we should still be able to write.
        out.write(0x7F);
        byte[] expected = new byte[data.length + 1];
        System.arraycopy(data, 0, expected, 0, data.length);
        expected[data.length] = (byte) 0x7F;
        assertArrayEquals("Stream must remain open after transfer", expected, out.toByteArray());

        // ------------------------------------------------------------
        // 2. Empty input – result should be an empty output.
        // ------------------------------------------------------------
        ByteArrayInputStream emptyIn = new ByteArrayInputStream(new byte[0]);
        ByteArrayOutputStream emptyOut = new ByteArrayOutputStream();

        IOUtilities.transfer(emptyIn, emptyOut);
        assertEquals("Empty input must produce empty output", 0, emptyOut.size());

        // ------------------------------------------------------------
        // 3. Propagation of IOException – a failing InputStream must
        //    cause the method to throw the same exception.
        // ------------------------------------------------------------
        InputStream failingIn = Mockito.mock(InputStream.class);
        // Simulate an IOException on the first read call (both overloads).
        Mockito.when(failingIn.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("forced failure"));
        Mockito.when(failingIn.read())
               .thenThrow(new IOException("forced failure"));

        OutputStream dummyOut = new ByteArrayOutputStream();

        try {
            IOUtilities.transfer(failingIn, dummyOut);
            fail("Expected IOException to be propagated");
        } catch (IOException e) {
            assertThat("Exception message must contain the forced text",
                       e.getMessage(), Matchers.containsString("forced"));
        }

        // Verify that the method did not attempt to close the streams.
        Mockito.verify(failingIn, Mockito.never()).close();
        // dummyOut is a real ByteArrayOutputStream, no need to verify close.
    }
}
