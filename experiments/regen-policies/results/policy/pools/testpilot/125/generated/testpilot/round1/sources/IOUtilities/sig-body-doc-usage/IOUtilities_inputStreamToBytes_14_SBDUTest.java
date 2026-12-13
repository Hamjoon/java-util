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
        // The transfer method in IOUtilities reads using read(byte[], int, int)
        Mockito.when(badStream.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("Simulated read failure"));
        // Also ensure that close() does not interfere
        Mockito.doNothing().when(badStream).close();

        byte[] errorResult = IOUtilities.inputStreamToBytes(badStream);
        assertNull("When an exception occurs, the method should return null", errorResult);
    }
}
