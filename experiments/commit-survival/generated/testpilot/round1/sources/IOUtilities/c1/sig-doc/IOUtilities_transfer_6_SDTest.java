package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, byte[])}.
 */
public class IOUtilities_transfer_6_SDTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Normal operation -------------------------------------------------
        // Prepare a source stream with known content.
        byte[] source = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(source);

        // Buffer that can hold only part of the source.
        byte[] buffer = new byte[5];
        IOUtilities.transfer(in, buffer);

        // Verify that the buffer contains the first 5 bytes ("Hello").
        assertArrayEquals("Hello".getBytes(StandardCharsets.UTF_8), buffer);

        // Verify that the underlying stream has advanced (next 5 bytes are "World").
        byte[] remaining = new byte[5];
        int read = in.read(remaining);
        assertEquals(5, read);
        assertArrayEquals("World".getBytes(StandardCharsets.UTF_8), remaining);

        // ----- Exception propagation -------------------------------------------
        // Mock an InputStream that throws IOException on any read.
        InputStream bad = Mockito.mock(InputStream.class);
        Mockito.when(bad.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("boom"));

        try {
            IOUtilities.transfer(bad, new byte[1]);
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            // Ensure the exception message is the one we injected.
            assertThat(e.getMessage(), Matchers.containsString("boom"));
        }
    }
}
