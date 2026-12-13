package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_write_2_SBTest {

    @Test
    public void testWrite() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // prepare source data
        byte[] src = new byte[10];
        for (int i = 0; i < src.length; i++) {
            src[i] = (byte) i;
        }

        // ---- normal writes -------------------------------------------------
        // write a slice (offset 2, length 5) -> {2,3,4,5,6}
        out.write(src, 2, 5);
        assertEquals("size after first write", 5, out.size());
        assertArrayEquals("content after first write",
                new byte[]{2, 3, 4, 5, 6},
                out.toByteArray());

        // write another slice (offset 0, length 3) -> {0,1,2} appended
        out.write(src, 0, 3);
        assertEquals("size after second write", 8, out.size());
        assertArrayEquals("content after second write",
                new byte[]{2, 3, 4, 5, 6, 0, 1, 2},
                out.toByteArray());

        // ---- exceptional cases ---------------------------------------------
        // null array
        try {
            out.write(null, 0, 1);
            fail("Expected IndexOutOfBoundsException for null array");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // negative offset
        try {
            out.write(src, -1, 2);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // negative length
        try {
            out.write(src, 0, -1);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // offset greater than array length
        try {
            out.write(src, src.length + 1, 1);
            fail("Expected IndexOutOfBoundsException for offset > array length");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // offset + length exceeds array length
        try {
            out.write(src, 8, 5);
            fail("Expected IndexOutOfBoundsException for offset+len > array length");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // overflow of offset+length (off + len < 0)
        try {
            out.write(src, Integer.MAX_VALUE - 5, 10);
            fail("Expected IndexOutOfBoundsException for overflow condition");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }
}
