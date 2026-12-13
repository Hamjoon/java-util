package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

public class FastByteArrayOutputStream_writeTo_9_SBTest {

    @Test
    public void testWriteTo() throws IOException {
        // Arrange: create a FastByteArrayOutputStream and write a known byte sequence
        FastByteArrayOutputStream fast = new FastByteArrayOutputStream();
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        fast.write(data);
        // Also write a few more bytes to ensure internal buffer grows
        fast.write(new byte[] {1, 2, 3, 4, 5});

        // Act: write the contents to a regular ByteArrayOutputStream
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        fast.writeTo(target);

        // Assert: the target stream contains exactly the bytes that were written to the fast stream
        byte[] expected = Arrays.copyOf(data, data.length + 5);
        expected[data.length] = 1;
        expected[data.length + 1] = 2;
        expected[data.length + 2] = 3;
        expected[data.length + 3] = 4;
        expected[data.length + 4] = 5;

        assertArrayEquals("The bytes written by writeTo should match the source data",
                expected, target.toByteArray());
    }
}
