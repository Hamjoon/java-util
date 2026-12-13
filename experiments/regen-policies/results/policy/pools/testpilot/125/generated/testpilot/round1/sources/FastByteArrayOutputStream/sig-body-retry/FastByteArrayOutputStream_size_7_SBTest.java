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

        // write a single byte
        baos.write(0x5A);
        assertEquals("Size after writing one byte", 1, baos.size());

        // write a byte array
        byte[] data = new byte[] {1, 2, 3, 4, 5};
        baos.write(data);
        assertEquals("Size after writing a 5‑byte array", 6, baos.size());

        // write a portion of a byte array
        byte[] more = new byte[] {9, 8, 7, 6, 5, 4};
        baos.write(more, 2, 3); // writes 7,6,5
        assertEquals("Size after writing 3 bytes from array", 9, baos.size());

        // reset and verify size goes back to 0
        baos.reset();
        assertEquals("Size after reset should be 0", 0, baos.size());
    }
}
