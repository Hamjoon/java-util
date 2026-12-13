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
import java.util.Random;

public class IOUtilities_transfer_7_SBTest {

    @Test
    public void testTransfer() throws IOException {
        // ----- Part 1: normal transfer of non‑empty data -----
        byte[] original = new byte[1024];
        new Random().nextBytes(original);
        InputStream in = new ByteArrayInputStream(original);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.transfer(in, out);

        // Verify that the output contains exactly the same bytes as the input
        assertArrayEquals("Transferred bytes should match the source", original, out.toByteArray());

        // ----- Part 2: transfer of an empty stream -----
        InputStream emptyIn = new ByteArrayInputStream(new byte[0]);
        ByteArrayOutputStream emptyOut = new ByteArrayOutputStream();

        IOUtilities.transfer(emptyIn, emptyOut);
        assertEquals("Empty input should produce empty output", 0, emptyOut.size());

        // ----- Part 3: ensure IOException is propagated -----
        InputStream badIn = Mockito.mock(InputStream.class);
        // Simulate an IOException on the first read call
        Mockito.when(badIn.read(Mockito.any(byte[].class))).thenThrow(new IOException("simulated read failure"));

        ByteArrayOutputStream dummyOut = new ByteArrayOutputStream();
        try {
            IOUtilities.transfer(badIn, dummyOut);
            fail("Expected IOException to be thrown from transfer when InputStream.read fails");
        } catch (IOException e) {
            assertThat(e.getMessage(), Matchers.containsString("simulated read failure"));
        }
    }
}
