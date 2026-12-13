package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_read_2_SBTest {

    @Test
    public void testRead() {
        // 1. Null buffer should throw NullPointerException
        FastByteArrayInputStream nullBufStream = new FastByteArrayInputStream(new byte[]{1, 2, 3});
        try {
            nullBufStream.read(null, 0, 1);
            fail("Expected NullPointerException for null buffer");
        } catch (NullPointerException ignored) {
        }

        // 2. Invalid offset / length should throw IndexOutOfBoundsException
        FastByteArrayInputStream iobStream = new FastByteArrayInputStream(new byte[]{1, 2, 3});
        byte[] dummy = new byte[5];
        try {
            iobStream.read(dummy, -1, 1);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException ignored) {
        }
        try {
            iobStream.read(dummy, 0, -1);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException ignored) {
        }
        try {
            iobStream.read(dummy, 0, 6); // length exceeds array size
            fail("Expected IndexOutOfBoundsException for length exceeding array bounds");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // 3. Normal read: verify bytes are copied correctly and return value is correct
        byte[] source = new byte[]{10, 20, 30, 40, 50};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(source);
        byte[] dest = new byte[10]; // all elements initially 0

        // read 3 bytes into dest starting at offset 2
        int read = stream.read(dest, 2, 3);
        assertEquals("Should read 3 bytes", 3, read);
        assertEquals(10, dest[2] & 0xFF);
        assertEquals(20, dest[3] & 0xFF);
        assertEquals(30, dest[4] & 0xFF);
        // untouched positions should remain 0
        assertEquals(0, dest[0]);
        assertEquals(0, dest[1]);

        // 4. Read the remaining bytes (exact length, not larger than the source array)
        read = stream.read(dest, 5, 2); // only 2 bytes left (40,50)
        assertEquals("Should read remaining 2 bytes", 2, read);
        assertEquals(40, dest[5] & 0xFF);
        assertEquals(50, dest[6] & 0xFF);

        // 5. Subsequent read when stream is exhausted should return -1
        read = stream.read(dest, 0, 1);
        assertEquals("Should return -1 when no more data", -1, read);
    }
}
