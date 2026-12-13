package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class IOUtilities_inputStreamToBytes_14_SBDTest {

    @Test
    public void testInputStreamToBytes() throws IOException {
        // ----- Normal operation: verify that the bytes read match the source data -----
        String text = "Hello, world!";
        byte[] expected = text.getBytes("UTF-8");
        InputStream goodStream = new ByteArrayInputStream(expected);

        byte[] actual = IOUtilities.inputStreamToBytes(goodStream);
        assertArrayEquals("The returned byte array should match the input data", expected, actual);

        // ----- Error handling: simulate an InputStream that throws an IOException -----
        InputStream badStream = Mockito.mock(InputStream.class);
        // Any read operation should throw an IOException to trigger the catch block in IOUtilities
        Mockito.when(badStream.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("forced failure"));
        Mockito.when(badStream.read()).thenThrow(new IOException("forced failure"));

        byte[] errorResult = IOUtilities.inputStreamToBytes(badStream);
        assertNull("When an exception occurs, the method should return null", errorResult);
    }
}
