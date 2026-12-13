package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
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
        // Use a simple InputStream that always throws IOException on any read operation.
        InputStream faulty = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("Simulated read failure");
            }

            @Override
            public int read(byte[] b, int off, int len) throws IOException {
                throw new IOException("Simulated read failure");
            }
        };

        // The method catches the exception and returns null
        byte[] errorResult = IOUtilities.inputStreamToBytes(faulty);
        assertNull("When an exception occurs while reading, the method should return null", errorResult);
    }
}
