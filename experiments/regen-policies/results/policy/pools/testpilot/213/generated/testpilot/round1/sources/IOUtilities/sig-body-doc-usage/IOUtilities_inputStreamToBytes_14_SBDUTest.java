package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.mockito.Mockito;
import java.io.IOException;

public class IOUtilities_inputStreamToBytes_14_SBDUTest {

    @Test
    public void testInputStreamToBytes() throws IOException {
        // ----- Normal operation -----
        byte[] expected = "Hello World".getBytes(StandardCharsets.UTF_8);
        InputStream normal = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(normal);
        assertArrayEquals("The byte array returned should match the input stream contents", expected, actual);

        // ----- Exceptional operation (stream throws) -----
        InputStream faulty = Mockito.mock(InputStream.class);
        // Simulate an IOException on any read operation
        Mockito.doThrow(new IOException("forced IO error"))
               .when(faulty).read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        // The utility method catches the exception and returns null
        byte[] result = IOUtilities.inputStreamToBytes(faulty);
        assertNull("When an exception occurs while reading, the method should return null", result);
    }
}
