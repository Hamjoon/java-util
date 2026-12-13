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

public class IOUtilities_inputStreamToBytes_14_SBDUTest {

    @Test
    public void testInputStreamToBytes() throws Exception {
        // ----- Normal operation: verify that the bytes are read correctly -----
        byte[] expected = "Hello World".getBytes(StandardCharsets.UTF_8);
        InputStream goodStream = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(goodStream);
        assertArrayEquals("The byte array returned should match the input stream contents", expected, actual);

        // ----- Error handling: simulate an InputStream that throws IOException -----
        InputStream badStream = Mockito.mock(InputStream.class);

        // The implementation of IOUtilities.inputStreamToBytes reads using
        //   read(byte[])   and/or   read(byte[], int, int)
        // Stub both overloads to throw an IOException.
        Mockito.when(badStream.read(Mockito.any(byte[].class)))
               .thenThrow(new IOException("Simulated read failure"));
        Mockito.when(badStream.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("Simulated read failure"));

        // If the method ever falls back to the zero‑argument read(), make it return -1
        // so the loop can terminate safely (even though we already force an exception
        // on the other overloads, this prevents a possible infinite loop).
        Mockito.when(badStream.read()).thenReturn(-1);

        // Ensure close() does not interfere with the test.
        Mockito.doNothing().when(badStream).close();

        byte[] errorResult = IOUtilities.inputStreamToBytes(badStream);
        assertNull("When an exception occurs, the method should return null", errorResult);
    }
}
