package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class IOUtilities_inputStreamToBytes_14_SBUTest {

    @Test
    public void testInputStreamToBytes() {
        // Arrange: known byte content
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(expected);

        // Act: convert the InputStream to a byte array
        byte[] actual = IOUtilities.inputStreamToBytes(in);

        // Assert: the returned array matches the original content
        assertNotNull("Result should not be null", actual);
        assertArrayEquals("Byte array content should be identical to the source", expected, actual);
    }
}
