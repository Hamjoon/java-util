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
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream)}.
 */
public class IOUtilities_transfer_7_SDTest {

    @Test
    public void testTransfer() throws Exception {
        // ------------------------------------------------------------
        // 1. Normal transfer – all bytes are copied and streams stay open
        // ------------------------------------------------------------
        byte[] data = new byte[1024];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i & 0xFF);
        }

        ByteArrayInputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.transfer(in, out);

        // output must equal input
        assertArrayEquals("The output stream should contain exactly the bytes read from the input stream",
                data, out.toByteArray());

        // streams must remain usable after the call
        // – input stream should be at EOF but not closed
        assertEquals("Input stream should be at EOF, not closed", -1, in.read());

        // – output stream should still accept writes
        out.write(0x7F);
        assertEquals("The last byte written after transfer must be present",
                0x7F, out.toByteArray()[out.size() - 1]);

        // ------------------------------------------------------------
        // 2. Propagation of IOException from the input stream
        // ------------------------------------------------------------
        InputStream badIn = Mockito.mock(InputStream.class);
        // First read returns one byte, second read throws IOException
        Mockito.when(badIn.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
                .thenAnswer(invocation -> {
                    byte[] buf = invocation.getArgument(0);
                    int off = invocation.getArgument(1);
                    // write a single byte
                    buf[off] = 0x55;
                    return 1; // one byte read
                })
                .thenThrow(new IOException("forced failure"));

        OutputStream dummyOut = new ByteArrayOutputStream();

        try {
            IOUtilities.transfer(badIn, dummyOut);
            fail("Expected IOException to be thrown from transfer()");
        } catch (IOException e) {
            // verify that the exception message is the one we forced
            assertThat(e.getMessage(), Matchers.containsString("forced"));
        }
    }
}
