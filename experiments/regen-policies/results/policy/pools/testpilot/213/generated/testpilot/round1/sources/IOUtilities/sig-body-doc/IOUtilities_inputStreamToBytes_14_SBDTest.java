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
public class IOUtilities_inputStreamToBytes_14_SBDTest {

    @Test
    public void testInputStreamToBytes() throws IOException {
        // ----- Normal operation -------------------------------------------------
        byte[] expected = "Hello World".getBytes(StandardCharsets.UTF_8);
        InputStream normal = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(normal);
        assertArrayEquals("The byte array returned should match the input stream contents", expected, actual);

        // ----- Error handling (stream throws IOException) -----------------------
        InputStream faulty = Mockito.mock(InputStream.class);
        Mockito.when(faulty.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("Simulated read failure"));
        // The method catches the exception and returns null
        byte[] errorResult = IOUtilities.inputStreamToBytes(faulty);
        assertNull("When an exception occurs while reading, the method should return null", errorResult);
    }
}
