package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_size_7_SBTest {

    @Test
    public void testSize() throws IOException {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // initially empty
        assertEquals("Initial size should be 0", 0, baos.size());

        // write a whole array
        baos.write(new byte[]{1, 2, 3});
        assertEquals("Size after writing three bytes", 3, baos.size());

        // write a single byte
        baos.write(4);
        assertEquals("Size after writing one more byte", 4, baos.size());

        // reset should bring size back to zero
        baos.reset();
        assertEquals("Size after reset", 0, baos.size());

        // write with offset and length
        baos.write(new byte[]{5, 6, 7, 8, 9}, 1, 3); // writes 6,7,8
        assertEquals("Size after write with offset/len", 3, baos.size());

        // zero‑length write must not affect size
        baos.write(new byte[]{10}, 0, 0);
        assertEquals("Size should remain unchanged after zero‑length write", 3, baos.size());
    }
}
