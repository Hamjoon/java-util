package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link FastByteArrayOutputStream#close()} method.
 * The implementation is expected to be a no‑op (like {@link java.io.ByteArrayOutputStream}),
 * therefore closing the stream must not affect its ability to retain data
 * or to accept further writes.
 */
public class FastByteArrayOutputStream_close_10_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a fresh stream and write an initial payload.
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] first = "hello".getBytes(StandardCharsets.UTF_8);
        stream.write(first);

        // Act: close the stream.
        stream.close();

        // Assert: the stream still reports the correct size and content.
        assertEquals("Size after close should equal bytes written before close", first.length, stream.size());
        assertArrayEquals("Content after close should be unchanged",
                first, stream.toByteArray());

        // Act again: write additional data after the stream has been closed.
        byte[] second = "world".getBytes(StandardCharsets.UTF_8);
        stream.write(second);

        // Assert: the stream now contains the concatenated data and size reflects both writes.
        byte[] expected = "helloworld".getBytes(StandardCharsets.UTF_8);
        assertEquals("Size after writing post‑close should reflect total bytes", expected.length, stream.size());
        assertArrayEquals("Content after writing post‑close should be concatenated",
                expected, stream.toByteArray());
    }
}
