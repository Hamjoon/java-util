package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_size_7_STest {

    @Test
    public void testSize() throws IOException {
        // a fresh stream should report size 0
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        assertEquals("Initial size should be 0", 0, baos.size());

        // write a single byte and verify size increments to 1
        baos.write(0xAB);
        assertEquals("Size after writing one byte", 1, baos.size());

        // write a full byte array and verify cumulative size
        byte[] data = new byte[10];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) i;
        }
        baos.write(data);
        assertEquals("Size after writing 10‑byte array", 11, baos.size());

        // write a sub‑range of the array and verify size again
        baos.write(data, 2, 5); // writes bytes at indices 2‑6 (5 bytes)
        assertEquals("Size after writing 5‑byte slice", 16, baos.size());

        // create a new stream to ensure size starts over at 0
        FastByteArrayOutputStream fresh = new FastByteArrayOutputStream();
        assertEquals("Size of a new stream should be 0", 0, fresh.size());
    }
}
