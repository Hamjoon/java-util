package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

/**
 * Tests the {@link FastByteArrayOutputStream#close()} method.
 */
public class FastByteArrayOutputStream_close_10_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a stream and write some data.
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = new byte[] { 10, 20, 30, 40 };
        stream.write(data);

        // Act: close the stream.
        stream.close();

        // Assert 1: the data written before close is still accessible.
        assertArrayEquals("Data should be retained after close()", data, stream.toByteArray());

        // Assert 2: further writes after close should throw an IllegalStateException.
        try {
            stream.write(50);
            fail("Expected IllegalStateException when writing to a closed FastByteArrayOutputStream");
        } catch (IllegalStateException expected) {
            // Expected path – the stream is closed.
        }

        // Assert 3: writing a byte array after close should also throw an IllegalStateException.
        try {
            stream.write(new byte[] { 60, 70 });
            fail("Expected IllegalStateException when writing a byte array to a closed FastByteArrayOutputStream");
        } catch (IllegalStateException expected) {
            // Expected path – the stream is closed.
        }
    }
}
