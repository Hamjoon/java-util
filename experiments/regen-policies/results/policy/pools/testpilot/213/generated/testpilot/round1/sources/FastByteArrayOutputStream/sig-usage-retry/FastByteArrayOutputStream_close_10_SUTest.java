package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class FastByteArrayOutputStream_close_10_SUTest {

    @Test
    public void testClose() {
        // Arrange: create stream and write some data
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        byte[] data = "hello".getBytes(StandardCharsets.UTF_8);
        out.write(data);
        assertEquals("Size before close should match data length", data.length, out.size());

        // Act: close the stream
        out.close();

        // Assert: size and content remain unchanged immediately after close
        assertEquals("Size after close should remain unchanged", data.length, out.size());
        assertArrayEquals("Content after close should be unchanged", data, out.toByteArray());

        // Act: write another byte after close (FastByteArrayOutputStream permits this)
        int previousSize = out.size();
        out.write(1);

        // Assert: the stream has grown by one byte and contains the new data at the end
        assertEquals("Size should increase by one after writing post‑close", previousSize + 1, out.size());

        byte[] expected = new byte[previousSize + 1];
        System.arraycopy(data, 0, expected, 0, data.length);
        expected[previousSize] = 1;
        assertArrayEquals("Content after writing post‑close should match expected", expected, out.toByteArray());
    }
}
