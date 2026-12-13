package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_write_2_STest {

    @Test
    public void testWrite() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // Prepare a source array with known values.
        byte[] source = new byte[10];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) i;
        }

        // Write a sub‑range of the source array.
        out.write(source, 2, 5); // should write bytes 2,3,4,5,6

        // Verify size and content.
        assertEquals("Size after first write", 5, out.size());
        byte[] expected = new byte[]{2, 3, 4, 5, 6};
        assertArrayEquals("Content after first write", expected, out.toByteArray());

        // Write zero bytes – size must stay unchanged.
        out.write(source, 0, 0);
        assertEquals("Size after zero‑length write", 5, out.size());

        // Verify that illegal arguments throw the expected exception.
        try {
            out.write(source, -1, 3);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException | ArrayIndexOutOfBoundsException ignored) {
            // Expected exception.
        }

        try {
            out.write(source, 8, 5);
            fail("Expected IndexOutOfBoundsException for length beyond array bounds");
        } catch (IndexOutOfBoundsException | ArrayIndexOutOfBoundsException ignored) {
            // Expected exception.
        }
    }
}
