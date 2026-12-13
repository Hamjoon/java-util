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
public class IOUtilities_inputStreamToBytes_14_SBUTest {

    @Test
    public void testInputStreamToBytes() throws Exception {
        // ----- Normal operation -------------------------------------------------
        byte[] expected = "Hello World – 12345".getBytes(StandardCharsets.UTF_8);
        InputStream goodStream = new ByteArrayInputStream(expected);

        byte[] actual = IOUtilities.inputStreamToBytes(goodStream);
        assertArrayEquals("The byte array returned should match the input stream content", expected, actual);

        // ----- Exceptional path (method catches and returns null) ---------------
        InputStream failingStream = Mockito.mock(InputStream.class);
        // Simulate an IOException on any read attempt (both overloads)
        Mockito.when(failingStream.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("forced failure"));
        Mockito.when(failingStream.read())
               .thenThrow(new IOException("forced failure"));
        // Ensure close() does not interfere
        Mockito.doNothing().when(failingStream).close();

        // The utility method should swallow the exception and return null
        byte[] resultOnError = IOUtilities.inputStreamToBytes(failingStream);
        assertNull("When an exception occurs the method should return null", resultOnError);
    }
}
