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
 * Tests for {@link IOUtilities#inputStreamToBytes(InputStream)}.
 */
public class IOUtilities_inputStreamToBytes_14_SDTest {

    @Test
    public void testInputStreamToBytes() throws IOException {
        // ----- Normal case: read a known byte sequence -----
        byte[] expected = "Hello World".getBytes(StandardCharsets.UTF_8);
        InputStream normalStream = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(normalStream);
        assertArrayEquals("The byte array returned should match the input stream contents", expected, actual);

        // ----- Error case: InputStream throws IOException -----
        InputStream errorStream = Mockito.mock(InputStream.class);
        // Simulate an IOException on any read operation
        Mockito.when(errorStream.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("Simulated read error"));
        // Also ensure the single‑byte read method throws, in case the implementation falls back to it
        Mockito.when(errorStream.read()).thenThrow(new IOException("Simulated read error"));

        byte[] errorResult = IOUtilities.inputStreamToBytes(errorStream);
        assertNull("When an IOException occurs, the method should return null", errorResult);
    }
}
