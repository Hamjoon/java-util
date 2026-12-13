package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_write_2_STest {

    @Test
    public void testWrite() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // Normal write with offset and length
        byte[] data = new byte[] {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
        out.write(data, 2, 5); // writes 2,3,4,5,6
        assertEquals("Size after normal write", 5, out.size());
        assertArrayEquals("Content after normal write", new byte[] {2, 3, 4, 5, 6}, out.toByteArray());

        // Zero‑length write should be a no‑op
        out.write(data, 0, 0);
        assertEquals("Size after zero‑length write", 5, out.size());

        // Null array should throw NullPointerException
        try {
            out.write(null, 0, 1);
            fail("Expected NullPointerException when writing a null array");
        } catch (NullPointerException expected) {
            // expected
        }

        // Negative offset should throw IndexOutOfBoundsException
        try {
            out.write(data, -1, 1);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        // Length that exceeds array bounds should throw IndexOutOfBoundsException
        try {
            out.write(data, 0, data.length + 1);
            fail("Expected IndexOutOfBoundsException for length exceeding array bounds");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }
}
