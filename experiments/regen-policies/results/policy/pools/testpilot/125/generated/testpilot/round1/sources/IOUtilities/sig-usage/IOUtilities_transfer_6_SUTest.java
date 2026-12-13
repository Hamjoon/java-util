package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class IOUtilities_transfer_6_SUTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: known byte sequence
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(expected);

        // Act: transfer into a buffer of the same size
        byte[] actual = new byte[expected.length];
        IOUtilities.transfer(in, actual);

        // Assert: the buffer now contains exactly the original bytes
        assertArrayEquals("The transferred bytes should match the source", expected, actual);

        // Additional sanity check: the InputStream should now be exhausted
        assertEquals("After transfer the stream should be at EOF", -1, in.read());
    }
}
