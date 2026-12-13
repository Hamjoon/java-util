package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#inputStreamToBytes(InputStream)}.
 */
public class IOUtilities_inputStreamToBytes_14_SDUTest {

    @Test
    public void testInputStreamToBytes() throws Exception {
        // ----- Normal operation -------------------------------------------------
        String text = "Hello, world!";
        byte[] expected = text.getBytes(StandardCharsets.UTF_8);
        InputStream goodStream = new ByteArrayInputStream(expected);

        byte[] actual = IOUtilities.inputStreamToBytes(goodStream);
        assertArrayEquals("The byte array returned should match the stream contents", expected, actual);

        // ----- Error handling (IOException) ------------------------------------
        InputStream badStream = Mockito.mock(InputStream.class);
        // Simulate an IOException on any read attempt
        Mockito.when(badStream.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("forced I/O error"));
        // Also make the single‑byte read throw, because the implementation may call it
        Mockito.when(badStream.read()).thenThrow(new IOException("forced I/O error"));
        // Ensure close() does not interfere with the test
        Mockito.doNothing().when(badStream).close();

        byte[] errorResult = IOUtilities.inputStreamToBytes(badStream);
        assertNull("When an IOException occurs the method should return null", errorResult);
    }
}
