package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_read_2_SBTest {

    @Test
    public void testRead() {
        // ----- Null array should throw NullPointerException -----
        FastByteArrayInputStream inNull = new FastByteArrayInputStream(new byte[]{10, 20, 30});
        try {
            inNull.read(null, 0, 1);
            fail("Expected NullPointerException when buffer is null");
        } catch (NullPointerException expected) {
            // expected
        }

        // ----- Invalid offset / length should throw IndexOutOfBoundsException -----
        byte[] buf = new byte[5];
        try {
            inNull.read(buf, -1, 1);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException expected) {
        }

        try {
            inNull.read(buf, 0, -1);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException expected) {
        }

        try {
            inNull.read(buf, 4, 2); // 4 + 2 > buf.length
            fail("Expected IndexOutOfBoundsException for length beyond buffer");
        } catch (IndexOutOfBoundsException expected) {
        }

        // ----- Normal read (full length) -----
        FastByteArrayInputStream in = new FastByteArrayInputStream(new byte[]{10, 20, 30});
        byte[] target = new byte[3];
        int read = in.read(target, 0, 3);
        assertEquals("Should read exactly 3 bytes", 3, read);
        assertArrayEquals("Buffer content must match source", new byte[]{10, 20, 30}, target);

        // ----- End‑of‑stream returns -1 -----
        read = in.read(target, 0, 1);
        assertEquals("After all bytes consumed, read should return -1", -1, read);

        // ----- Read with length larger than remaining bytes (partial read) -----
        FastByteArrayInputStream inPartial = new FastByteArrayInputStream(new byte[]{5, 6});
        byte[] partialTarget = new byte[5];
        read = inPartial.read(partialTarget, 1, 4); // only 2 bytes available
        assertEquals("Should read only the available 2 bytes", 2, read);
        assertEquals("First byte should be placed at offset 1", 5, partialTarget[1]);
        assertEquals("Second byte should be placed at offset 2", 6, partialTarget[2]);

        // ----- Zero‑length read should return 0 and not advance position -----
        FastByteArrayInputStream inZero = new FastByteArrayInputStream(new byte[]{7, 8, 9});
        byte[] zeroTarget = new byte[3];
        read = inZero.read(zeroTarget, 0, 0);
        assertEquals("Zero‑length read must return 0", 0, read);
        // Verify position unchanged: next read should return the first byte
        read = inZero.read(zeroTarget, 0, 1);
        assertEquals("After zero‑length read, next byte should still be readable", 1, read);
        assertEquals("First byte must be 7", 7, zeroTarget[0]);
    }
}
