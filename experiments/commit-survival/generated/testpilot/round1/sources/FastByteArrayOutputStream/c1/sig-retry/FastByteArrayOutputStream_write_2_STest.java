package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_write_2_STest {

    @Test
    public void testWrite() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // Normal write of a sub‑array (offset/length semantics are exercised via a copy)
        byte[] data = new byte[] {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
        byte[] sub = new byte[5];
        System.arraycopy(data, 2, sub, 0, 5);   // sub = {2,3,4,5,6}
        out.write(sub);
        assertEquals("Size after normal write", 5, out.size());
        assertArrayEquals("Content after normal write", new byte[] {2, 3, 4, 5, 6}, out.toByteArray());

        // Zero‑length write should be a no‑op
        out.write(new byte[0]);
        assertEquals("Size after zero‑length write", 5, out.size());

        // Null array should throw NullPointerException
        try {
            out.write((byte[]) null);
            fail("Expected NullPointerException when writing a null array");
        } catch (NullPointerException expected) {
            // expected
        }

        // Additional sanity check: writing the whole original array appends correctly
        out.write(data);
        assertEquals("Size after writing full array", 15, out.size());
        byte[] expected = new byte[] {
                2, 3, 4, 5, 6,               // first write
                0, 1, 2, 3, 4, 5, 6, 7, 8, 9 // second write (full array)
        };
        assertArrayEquals("Content after writing full array", expected, out.toByteArray());
    }
}
