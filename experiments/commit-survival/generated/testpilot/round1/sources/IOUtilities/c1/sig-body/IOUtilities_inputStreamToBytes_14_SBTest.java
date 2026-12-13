package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Tests for {@link IOUtilities#inputStreamToBytes(InputStream)}.
 */
public class IOUtilities_inputStreamToBytes_14_SBTest {

    @Test
    public void testInputStreamToBytes() throws IOException {
        // ----- Happy path: verify that a normal InputStream is fully read -----
        byte[] expected = new byte[256];
        for (int i = 0; i < expected.length; i++) {
            expected[i] = (byte) i;
        }
        InputStream goodStream = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(goodStream);
        assertArrayEquals("The byte array returned should match the input stream content", expected, actual);

        // ----- Error path: simulate an InputStream that throws an exception -----
        InputStream badStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("Simulated read failure");
            }
        };
        byte[] resultOnError = IOUtilities.inputStreamToBytes(badStream);
        assertNull("When an exception occurs, the method should return null", resultOnError);
    }
}
