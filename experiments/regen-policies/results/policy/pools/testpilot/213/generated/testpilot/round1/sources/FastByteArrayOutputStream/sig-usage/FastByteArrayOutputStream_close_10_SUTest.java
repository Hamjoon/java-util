package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_close_10_SUTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create stream and write some data
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        byte[] data = "hello".getBytes("UTF-8");
        out.write(data);
        assertEquals("Size before close should match data length", data.length, out.size());

        // Act: close the stream
        out.close();

        // Assert: size and content remain unchanged after close
        assertEquals("Size after close should remain unchanged", data.length, out.size());
        assertArrayEquals("Content after close should be unchanged", data, out.toByteArray());

        // Assert: further writes should throw IOException
        try {
            out.write(1);
            fail("Expected IOException when writing to a closed FastByteArrayOutputStream");
        } catch (IOException expected) {
            // Expected exception – test passes
        }
    }
}
