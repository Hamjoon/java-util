package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class IOUtilities_inputStreamToBytes_14_SUTest {

    @Test
    public void testInputStreamToBytes() throws Exception {
        // Arrange: create a known byte sequence
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(expected);

        // Act: convert the InputStream to a byte array using the SUT
        byte[] actual = IOUtilities.inputStreamToBytes(in);

        // Assert: the returned array matches the original data
        assertArrayEquals("The byte array returned by inputStreamToBytes should match the source data", expected, actual);

        // Additional sanity check: the method should have consumed the entire stream
        assertEquals("Stream should be at EOF after conversion", -1, in.read());
    }
}
