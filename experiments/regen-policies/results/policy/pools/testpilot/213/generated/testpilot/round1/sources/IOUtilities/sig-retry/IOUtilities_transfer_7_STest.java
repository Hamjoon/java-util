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
import java.util.Random;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream)}.
 */
public class IOUtilities_transfer_7_STest {

    /**
     * The test is limited to 5 seconds to avoid runaway execution in case
     * {@link IOUtilities#transfer(InputStream, OutputStream)} misbehaves.
     */
    @Test(timeout = 5000)
    public void testTransfer() throws Exception {
        // ----- Normal transfer -------------------------------------------------
        // Prepare a deterministic but non‑trivial byte array (256 bytes is enough
        // to exercise the buffer handling while keeping the test fast).
        byte[] source = new byte[256];
        new Random(0xDEADBEEF).nextBytes(source);

        InputStream in = new ByteArrayInputStream(source);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Perform the transfer.
        IOUtilities.transfer(in, out);

        // Verify that the output exactly matches the input.
        assertArrayEquals("The transferred bytes must be identical to the source",
                source, out.toByteArray());

        // Verify that the input stream is exhausted.
        assertEquals("Input stream should be at EOF after transfer", -1, in.read());

        // ----- Exception propagation -------------------------------------------
        // Mock an InputStream that throws IOException on the first read().
        InputStream badIn = Mockito.mock(InputStream.class);
        Mockito.when(badIn.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
                .thenThrow(new IOException("simulated read failure"));
        // The OutputStream can be a normal one; it should never be used.
        OutputStream dummyOut = new ByteArrayOutputStream();

        try {
            IOUtilities.transfer(badIn, dummyOut);
            fail("Expected IOException to be thrown from transfer when the input stream fails");
        } catch (IOException e) {
            // The exception message should contain our simulated text.
            assertThat(e.getMessage(), Matchers.containsString("simulated read failure"));
        }

        // Verify that the mocked InputStream's read method was indeed invoked.
        Mockito.verify(badIn, Mockito.atLeastOnce())
                .read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());
    }
}
