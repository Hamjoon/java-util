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

        // Simulate an IOException on any read attempt (all overloads that the
        // implementation might use). This forces the method to hit the catch block
        // and return null instead of looping forever.
        IOException forced = new IOException("forced I/O error");
        Mockito.when(badStream.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(forced);
        Mockito.when(badStream.read(Mockito.any(byte[].class)))
               .thenThrow(forced);
        Mockito.when(badStream.read())
               .thenThrow(forced);

        // Ensure close() does not interfere with the test
        Mockito.doNothing().when(badStream).close();

        byte[] errorResult = IOUtilities.inputStreamToBytes(badStream);
        assertNull("When an IOException occurs the method should return null", errorResult);
    }
}
