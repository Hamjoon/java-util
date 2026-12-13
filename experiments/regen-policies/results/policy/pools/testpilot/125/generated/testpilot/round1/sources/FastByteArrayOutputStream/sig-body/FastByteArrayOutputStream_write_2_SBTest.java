package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FastByteArrayOutputStream_write_2_SBTest {

    @Test
    public void testWrite() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // 1️⃣ Write a full array and verify the content.
        byte[] data = new byte[] {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
        out.write(data, 0, data.length);
        assertEquals("size after full write", data.length, out.size());
        assertArrayEquals("content after full write", data, out.toByteArray());

        // 2️⃣ Write a slice of another array and verify the combined content.
        byte[] more = new byte[] {10, 11, 12, 13, 14, 15};
        out.write(more, 2, 3); // writes 12,13,14
        byte[] expected = new byte[] {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 12, 13, 14};
        assertEquals("size after slice write", expected.length, out.size());
        assertArrayEquals("content after slice write", expected, out.toByteArray());

        // 3️⃣ Verify that illegal arguments throw IndexOutOfBoundsException.
        // null array
        try {
            out.write(null, 0, 1);
            fail("Expected IndexOutOfBoundsException for null array");
        } catch (IndexOutOfBoundsException ignored) { }

        // negative offset
        try {
            out.write(data, -1, 5);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException ignored) { }

        // negative length
        try {
            out.write(data, 0, -1);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException ignored) { }

        // offset beyond array length
        try {
            out.write(data, data.length + 1, 1);
            fail("Expected IndexOutOfBoundsException for offset beyond array");
        } catch (IndexOutOfBoundsException ignored) { }

        // offset + length exceeds array length
        try {
            out.write(data, 5, data.length); // 5 + 10 > 10
            fail("Expected IndexOutOfBoundsException for offset+length overflow");
        } catch (IndexOutOfBoundsException ignored) { }
    }
}
