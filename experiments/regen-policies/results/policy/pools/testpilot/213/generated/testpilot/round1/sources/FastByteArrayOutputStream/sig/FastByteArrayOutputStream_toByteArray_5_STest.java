package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_toByteArray_5_STest {

    @Test
    public void testToByteArray() throws Exception {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();

        // 1. Empty stream should return an empty array
        assertEquals(0, stream.toByteArray().length);

        // 2. Write a known byte sequence and verify the returned array matches
        byte[] data = new byte[]{10, 20, 30, 40, 50};
        stream.write(data);
        byte[] firstCopy = stream.toByteArray();
        assertArrayEquals(data, firstCopy);

        // 3. Ensure the returned array is a defensive copy (modifying it does not affect the stream)
        firstCopy[0] = 99;
        byte[] afterModification = stream.toByteArray();
        assertEquals(10, afterModification[0]);

        // 4. Append more data and verify the cumulative result
        byte[] more = new byte[]{60, 70};
        stream.write(more);
        byte[] combined = stream.toByteArray();
        byte[] expected = new byte[]{10, 20, 30, 40, 50, 60, 70};
        assertArrayEquals(expected, combined);
    }
}
