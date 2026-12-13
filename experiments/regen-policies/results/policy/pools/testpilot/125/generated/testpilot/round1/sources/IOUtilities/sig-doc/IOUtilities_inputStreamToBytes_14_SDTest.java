package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class IOUtilities_inputStreamToBytes_14_SDTest {

    @Test
    public void testInputStreamToBytes() throws IOException {
        // ----- Normal case: read a known byte sequence -----
        byte[] expected = new byte[] {10, 20, 30, 40, 50};
        InputStream normal = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(normal);
        assertArrayEquals("The byte array returned should match the input stream contents", expected, actual);

        // ----- Error case: InputStream throws IOException -----
        InputStream faulty = Mockito.mock(InputStream.class);
        // Simulate an IOException on any read attempt
        Mockito.when(faulty.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("forced failure"));
        // The utility should catch the exception and return null
        byte[] errorResult = IOUtilities.inputStreamToBytes(faulty);
        assertNull("When an IOException occurs, the method should return null", errorResult);
    }
}
