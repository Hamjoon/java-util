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

        // write an array of 10 bytes
        byte[] tenBytes = new byte[10];
        for (int i = 0; i < tenBytes.length; i++) {
            tenBytes[i] = (byte) i;
        }
        baos.write(tenBytes, 0, tenBytes.length);
        assertEquals(11, baos.size());

        // reset should bring size back to zero
        baos.reset();
        assertEquals(0, baos.size());

        // write using the one‑argument write(byte[]) overload
        byte[] fiveBytes = {1, 2, 3, 4, 5};
        baos.write(fiveBytes);
        assertEquals(5, baos.size());
    }
}
