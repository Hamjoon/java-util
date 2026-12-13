package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_size_7_STest {

    @Test
    public void testSize() throws Exception {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // initially empty
        assertEquals(0, baos.size());

        // write a single byte
        baos.write(0xAB);
        assertEquals(1, baos.size());

        // write an entire byte array
        byte[] data = new byte[]{1, 2, 3, 4, 5};
        baos.write(data);
        // 1 byte previously + 5 new bytes = 6
        assertEquals(6, baos.size());

        // reset should bring size back to zero
        baos.reset();
        assertEquals(0, baos.size());

        // write a sub‑range of a byte array
        baos.write(data, 1, 3); // writes bytes 2,3,4
        assertEquals(3, baos.size());
    }
}
