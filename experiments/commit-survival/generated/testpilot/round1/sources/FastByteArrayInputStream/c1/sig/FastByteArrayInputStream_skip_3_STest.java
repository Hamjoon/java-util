package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_skip_3_STest {

    @Test
    public void testSkip() throws Exception {
        byte[] data = new byte[]{0, 1, 2, 3, 4, 5};

        // 1. Skip a positive number that is within the array bounds
        FastByteArrayInputStream in1 = new FastByteArrayInputStream(data);
        long skipped1 = in1.skip(2);
        assertEquals(2L, skipped1);
        // after skipping two bytes (0,1) the next byte should be 2
        assertEquals(2, in1.read());

        // 2. Skip more bytes than are available – should skip to the end
        FastByteArrayInputStream in2 = new FastByteArrayInputStream(data);
        long skipped2 = in2.skip(10);
        assertEquals(data.length, skipped2);
        // stream is now exhausted
        assertEquals(-1, in2.read());

        // 3. Skip zero bytes – position should not change
        FastByteArrayInputStream in3 = new FastByteArrayInputStream(data);
        long skipped3 = in3.skip(0);
        assertEquals(0L, skipped3);
        // first byte should still be 0
        assertEquals(0, in3.read());

        // 4. Skip a negative number – per InputStream contract, should behave like skip(0)
        FastByteArrayInputStream in4 = new FastByteArrayInputStream(data);
        long skipped4 = in4.skip(-5);
        assertEquals(0L, skipped4);
        // position unchanged, first byte still 0
        assertEquals(0, in4.read());
    }
}
