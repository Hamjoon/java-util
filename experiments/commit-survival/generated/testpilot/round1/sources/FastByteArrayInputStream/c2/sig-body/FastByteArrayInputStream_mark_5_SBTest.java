package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class FastByteArrayInputStream_mark_5_SBTest {

    @Test
    public void testMark() throws IOException {
        // Arrange: a known byte sequence
        byte[] source = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        FastByteArrayInputStream stream = new FastByteArrayInputStream(source);

        // Act: read the first 5 bytes ("Hello")
        byte[] firstPart = new byte[5];
        int readCount = stream.read(firstPart);
        assertEquals(5, readCount);
        assertArrayEquals("Hello".getBytes(StandardCharsets.UTF_8), firstPart);

        // Mark the current position (after "Hello")
        stream.mark(10);   // readLimit is ignored by FastByteArrayInputStream

        // Read the next 5 bytes ("World")
        byte[] secondPart = new byte[5];
        readCount = stream.read(secondPart);
        assertEquals(5, readCount);
        assertArrayEquals("World".getBytes(StandardCharsets.UTF_8), secondPart);

        // Reset should bring us back to the mark (position after "Hello")
        stream.reset();

        // Read again after reset; should get "World" again
        byte[] afterReset = new byte[5];
        readCount = stream.read(afterReset);
        assertEquals(5, readCount);
        assertArrayEquals("World".getBytes(StandardCharsets.UTF_8), afterReset);

        // Verify that further reads now return -1 (end of stream)
        assertEquals(-1, stream.read());
    }
}
