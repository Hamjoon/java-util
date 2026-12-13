package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class IOUtilities_inputStreamToBytes_14_STest {

    @Test
    public void testInputStreamToBytes() {
        // Normal content
        byte[] data = "Hello, world!".getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(data);
        byte[] result = IOUtilities.inputStreamToBytes(in);
        assertArrayEquals("Byte array should match the original data", data, result);

        // Empty stream
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        byte[] emptyResult = IOUtilities.inputStreamToBytes(empty);
        assertArrayEquals("Empty stream should produce empty byte array", new byte[0], emptyResult);

        // Null argument should throw NPE
        try {
            IOUtilities.inputStreamToBytes(null);
            fail("Expected NullPointerException when input stream is null");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
