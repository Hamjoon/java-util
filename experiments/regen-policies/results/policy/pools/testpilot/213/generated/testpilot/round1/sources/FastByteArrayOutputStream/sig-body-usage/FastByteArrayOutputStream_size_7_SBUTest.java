package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_size_7_SBUTest {

    @Test
    public void testSize() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // initially empty
        assertEquals(0, baos.size());

        // write a byte array and verify size
        byte[] data = new byte[] {1, 2, 3, 4, 5};
        baos.write(data, 0, data.length);
        assertEquals(data.length, baos.size());

        // write a single byte and verify size increments
        baos.write(0xFF);
        assertEquals(data.length + 1, baos.size());

        // reset the stream and verify size returns to zero
        baos.reset();
        assertEquals(0, baos.size());
    }
}
