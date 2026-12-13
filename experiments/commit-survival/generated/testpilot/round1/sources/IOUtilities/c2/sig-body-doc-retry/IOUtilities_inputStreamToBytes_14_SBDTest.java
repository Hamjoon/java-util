package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.Assert.*;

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
        InputStream badStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("forced failure");
            }

            @Override
            public int read(byte[] b, int off, int len) throws IOException {
                throw new IOException("forced failure");
            }
        };

        byte[] errorResult = IOUtilities.inputStreamToBytes(badStream);
        assertNull("When an exception occurs, the method should return null", errorResult);
    }
}
