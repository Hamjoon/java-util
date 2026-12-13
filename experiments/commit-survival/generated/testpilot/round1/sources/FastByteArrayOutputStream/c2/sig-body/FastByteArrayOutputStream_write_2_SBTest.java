package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_write_2_SBTest {

    @Test
    public void testWrite() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // Normal write with offset and length
        byte[] data = new byte[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
        out.write(data, 2, 5); // writes 2,3,4,5,6
        assertArrayEquals(new byte[]{2, 3, 4, 5, 6}, out.toByteArray());

        // Append another segment
        out.write(data, 7, 3); // writes 7,8,9
        assertArrayEquals(new byte[]{2, 3, 4, 5, 6, 7, 8, 9}, out.toByteArray());

        // ---- Exception cases ----

        // null array
        try {
            out.write(null, 0, 1);
            fail("Expected IndexOutOfBoundsException for null array");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // negative offset
        try {
            out.write(data, -1, 1);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // negative length
        try {
            out.write(data, 0, -1);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // offset greater than array length
        try {
            out.write(data, data.length + 1, 0);
            fail("Expected IndexOutOfBoundsException for offset > array length");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // offset + length exceeds array length
        try {
            out.write(data, 8, 5);
            fail("Expected IndexOutOfBoundsException for offset+length beyond array");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }
}
