package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_size_7_SBTest {

    @Test
    public void testSize() throws IOException {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // initially empty
        assertEquals("Initial size should be 0", 0, out.size());

        // write a full byte array
        out.write(new byte[]{1, 2, 3, 4, 5});
        assertEquals("Size after writing 5 bytes", 5, out.size());

        // write a single byte
        out.write(6);
        assertEquals("Size after writing one more byte", 6, out.size());

        // write a portion of a byte array (offset 1, length 2 -> bytes 8 and 9)
        out.write(new byte[]{7, 8, 9}, 1, 2);
        assertEquals("Size after writing a sub‑array of 2 bytes", 8, out.size());

        // reset should bring size back to zero
        out.reset();
        assertEquals("Size after reset should be 0", 0, out.size());
    }
}
