package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_write_2_SBTest {

    @Test
    public void testWrite() {
        // Prepare a source array with known values.
        byte[] src = new byte[10];
        for (int i = 0; i < src.length; i++) {
            src[i] = (byte) i; // 0,1,2,...,9
        }

        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // ---- Normal write with offset and length ----
        // Write bytes 2..6 (values 2,3,4,5,6)
        out.write(src, 2, 5);
        assertArrayEquals(new byte[]{2, 3, 4, 5, 6}, out.toByteArray());

        // ---- Append another write to verify buffer growth ----
        byte[] src2 = new byte[]{9, 8, 7};
        out.write(src2, 0, 3);
        assertArrayEquals(new byte[]{2, 3, 4, 5, 6, 9, 8, 7}, out.toByteArray());

        // ---- Exception cases ----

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
            out.write(src, 0, -2);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // offset greater than array length
        try {
            out.write(src, 11, 0);
            fail("Expected IndexOutOfBoundsException for offset > array length");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // off + len exceeds array length
        try {
            out.write(src, 8, 5);
            fail("Expected IndexOutOfBoundsException for off+len > array length");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // overflow: off + len wraps around to negative
        try {
            out.write(src, Integer.MAX_VALUE, 1);
            fail("Expected IndexOutOfBoundsException for overflow condition");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }
}
