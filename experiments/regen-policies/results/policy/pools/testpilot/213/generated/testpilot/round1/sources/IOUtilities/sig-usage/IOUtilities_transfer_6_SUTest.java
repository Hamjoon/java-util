package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, byte[])}.
 */
public class IOUtilities_transfer_6_SUTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: known byte content
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(expected);
        byte[] actual = new byte[expected.length];

        // Act: transfer the bytes from the stream into the array
        IOUtilities.transfer(in, actual);

        // Assert: the destination array now contains exactly the same bytes
        assertArrayEquals("The transferred bytes should match the source bytes", expected, actual);

        // Also verify that the stream is exhausted after the transfer
        assertEquals("Stream should be at EOF after transfer", -1, in.read());
    }
}
