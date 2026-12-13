package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream)}.
 */
public class IOUtilities_transfer_7_STest {

    @Test
    public void testTransfer() throws Exception {
        // ------------------------------------------------------------
        // 1) Normal transfer – all bytes are copied unchanged.
        // ------------------------------------------------------------
        byte[] source = new byte[256];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) i;
        }

        InputStream in = new ByteArrayInputStream(source);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // method under test
        IOUtilities.transfer(in, out);

        // verify that the output matches the input exactly
        assertArrayEquals("The transferred bytes must be identical to the source bytes",
                source, out.toByteArray());

        // ------------------------------------------------------------
        // 2) Propagation of IOException from the InputStream.
        // ------------------------------------------------------------
        InputStream badIn = Mockito.mock(InputStream.class);
        // Simulate an IOException on the first read()
        Mockito.when(badIn.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("simulated read failure"));

        OutputStream dummyOut = new ByteArrayOutputStream();

        try {
            IOUtilities.transfer(badIn, dummyOut);
            fail("Expected IOException to be thrown from transfer when the InputStream fails");
        } catch (IOException e) {
            assertThat(e.getMessage(), Matchers.containsString("simulated read failure"));
        }

        // ------------------------------------------------------------
        // 3) Propagation of IOException from the OutputStream.
        // ------------------------------------------------------------
        InputStream goodIn = new ByteArrayInputStream(new byte[]{1, 2, 3});
        OutputStream badOut = Mockito.mock(OutputStream.class);
        // Simulate an IOException on the first write()
        Mockito.doThrow(new IOException("simulated write failure"))
               .when(badOut).write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        try {
            IOUtilities.transfer(goodIn, badOut);
            fail("Expected IOException to be thrown from transfer when the OutputStream fails");
        } catch (IOException e) {
            assertThat(e.getMessage(), Matchers.containsString("simulated write failure"));
        }
    }
}
