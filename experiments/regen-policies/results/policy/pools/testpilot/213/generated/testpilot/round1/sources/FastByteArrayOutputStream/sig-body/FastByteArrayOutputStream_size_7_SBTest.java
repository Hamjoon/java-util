package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_size_7_SBTest {

    @Test
    public void testSize() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // initially empty
        assertEquals("Initial size should be 0", 0, baos.size());

        // write a byte array and verify size
        byte[] data = new byte[] {1, 2, 3, 4, 5};
        baos.write(data, 0, data.length);
        assertEquals("Size after writing 5 bytes", 5, baos.size());

        // write a single byte and verify size increments
        baos.write(9);
        assertEquals("Size after writing an additional byte", 6, baos.size());

        // reset the stream and verify size returns to 0
        baos.reset();
        assertEquals("Size after reset should be 0", 0, baos.size());
    }
}
