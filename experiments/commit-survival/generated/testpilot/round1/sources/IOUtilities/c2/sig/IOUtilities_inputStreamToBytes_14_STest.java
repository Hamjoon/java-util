package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class IOUtilities_inputStreamToBytes_14_STest {

    @Test
    public void testInputStreamToBytes() throws Exception {
        // Arrange: known byte content
        String original = "Hello, IOUtilities!";
        byte[] expected = original.getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(expected);

        // Act: convert the InputStream to a byte array
        byte[] actual = IOUtilities.inputStreamToBytes(in);

        // Assert: the returned array matches the original content
        assertArrayEquals("The byte array returned by inputStreamToBytes should match the input data",
                          expected, actual);

        // Additional sanity check: an empty stream should yield an empty array
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        byte[] emptyResult = IOUtilities.inputStreamToBytes(empty);
        assertArrayEquals("Empty InputStream should produce an empty byte array", new byte[0], emptyResult);
    }
}
