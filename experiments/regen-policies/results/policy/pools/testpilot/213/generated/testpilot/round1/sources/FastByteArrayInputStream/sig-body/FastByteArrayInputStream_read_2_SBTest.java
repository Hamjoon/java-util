package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_read_2_SBTest {

    @Test
    public void testRead() {
        // Normal read with offset and length
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{10, 20, 30, 40, 50});
        byte[] buf = new byte[5]; // initially all zeros

        int n = in.read(buf, 1, 3);               // read 3 bytes into positions 1‑3
        assertEquals(3, n);
        assertArrayEquals(new byte[]{0, 10, 20, 30, 0}, buf);

        // Read remaining bytes (only 2 left, request 5)
        n = in.read(buf, 0, 5);
        assertEquals(2, n);
        // positions 0‑1 are overwritten, the rest stay as they were
        assertArrayEquals(new byte[]{40, 50, 20, 30, 0}, buf);

        // Stream exhausted – should return -1
        n = in.read(buf, 0, 1);
        assertEquals(-1, n);

        // Zero‑length read – should return 0 and not modify the buffer
        FastByteArrayInputStream inZero = new FastByteArrayInputStream(new byte[]{1, 2, 3});
        byte[] zeroBuf = new byte[]{9, 9, 9};
        n = inZero.read(zeroBuf, 0, 0);
        assertEquals(0, n);
        assertArrayEquals(new byte[]{9, 9, 9}, zeroBuf);

        // Null buffer – expect NullPointerException
        try {
            inZero.read(null, 0, 1);
            fail("Expected NullPointerException for null buffer");
        } catch (NullPointerException expected) {
            // ok
        }

        // Invalid offset – expect IndexOutOfBoundsException
        try {
            inZero.read(new byte[5], -1, 2);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException expected) {
            // ok
        }

        // Invalid length – expect IndexOutOfBoundsException
        try {
            inZero.read(new byte[5], 1, -2);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException expected) {
            // ok
        }

        // Length exceeds buffer capacity – expect IndexOutOfBoundsException
        try {
            inZero.read(new byte[5], 3, 3); // 3 + 3 > 5
            fail("Expected IndexOutOfBoundsException for length exceeding buffer bounds");
        } catch (IndexOutOfBoundsException expected) {
            // ok
        }
    }
}
