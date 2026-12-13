package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class IOUtilities_transfer_7_SUTest {

    @Test
    public void testTransfer() throws Exception {
        // -------------------------------------------------
        // 1) Normal transfer – verify all bytes are copied
        // -------------------------------------------------
        byte[] original = new byte[256];
        new java.util.Random().nextBytes(original);

        java.io.InputStream in = new java.io.ByteArrayInputStream(original);
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();

        IOUtilities.transfer(in, out);

        assertArrayEquals("The output bytes must match the input bytes", original, out.toByteArray());

        // -------------------------------------------------
        // 2) Exception propagation – InputStream throws IOException
        // -------------------------------------------------
        java.io.InputStream badIn = Mockito.mock(java.io.InputStream.class);
        // Simulate a read that always throws IOException (both overloads)
        Mockito.when(badIn.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new java.io.IOException("forced failure"));
        Mockito.when(badIn.read())
               .thenThrow(new java.io.IOException("forced failure"));

        java.io.OutputStream dummyOut = new java.io.ByteArrayOutputStream();

        try {
            IOUtilities.transfer(badIn, dummyOut);
            fail("Expected IOException to be thrown from transfer");
        } catch (java.io.IOException e) {
            // Verify that the exception message is the one we forced
            assertThat(e.getMessage(), Matchers.containsString("forced"));
        }
    }
}
