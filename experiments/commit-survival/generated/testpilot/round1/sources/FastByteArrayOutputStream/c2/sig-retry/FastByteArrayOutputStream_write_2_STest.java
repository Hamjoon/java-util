package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_write_2_STest {

    @Test
    public void testWrite() throws Exception {
        // Initialise the stream with enough capacity to avoid internal buffer‑expansion bugs
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(10);

        // Prepare source data
        byte[] src = new byte[10];
        for (int i = 0; i < src.length; i++) {
            src[i] = (byte) i;
        }

        // Write a sub‑range (offset 2, length 5) and verify the content
        out.write(src, 2, 5);
        assertArrayEquals(new byte[]{2, 3, 4, 5, 6}, out.toByteArray());

        // Append another sub‑range and verify the combined content
        out.write(src, 0, 2);
        assertArrayEquals(new byte[]{2, 3, 4, 5, 6, 0, 1}, out.toByteArray());

        // Verify that illegal arguments throw the expected exceptions
        try {
            out.write(src, -1, 3);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            out.write(src, 8, 5);
            fail("Expected IndexOutOfBoundsException for length exceeding array bounds");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            out.write(null, 0, 1);
            fail("Expected NullPointerException for null source array");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
