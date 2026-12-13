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

public class IOUtilities_transfer_7_SBUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Normal transfer of non‑empty data -----
        byte[] data = new byte[4096];
        new Random().nextBytes(data);
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.transfer(in, out);
        assertArrayEquals("Transferred bytes should match the source", data, out.toByteArray());

        // ----- Transfer of an empty stream -----
        InputStream emptyIn = new ByteArrayInputStream(new byte[0]);
        ByteArrayOutputStream emptyOut = new ByteArrayOutputStream();

        IOUtilities.transfer(emptyIn, emptyOut);
        assertEquals("Empty input should produce empty output", 0, emptyOut.size());

        // ----- Propagation of IOException from the InputStream -----
        InputStream badIn = Mockito.mock(InputStream.class);
        Mockito.when(badIn.read(Mockito.any(byte[].class))).thenThrow(new IOException("simulated read error"));
        OutputStream dummyOut = new ByteArrayOutputStream();

        try {
            IOUtilities.transfer(badIn, dummyOut);
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertThat("Exception message should contain the simulated cause",
                    e.getMessage(), Matchers.containsString("simulated read error"));
        }
    }
}
