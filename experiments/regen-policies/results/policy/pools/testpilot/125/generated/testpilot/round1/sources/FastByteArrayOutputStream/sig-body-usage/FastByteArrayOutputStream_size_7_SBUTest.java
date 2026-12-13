package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_size_7_SBUTest {

    @Test
    public void testSize() throws Exception {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // initially empty
        assertEquals("Initial size should be 0", 0, out.size());

        // write a byte array and verify size
        byte[] firstChunk = {10, 20, 30, 40, 50};
        out.write(firstChunk);
        assertEquals("Size after writing firstChunk", firstChunk.length, out.size());

        // write a single byte and verify size increments
        out.write(99);
        assertEquals("Size after writing a single byte", firstChunk.length + 1, out.size());

        // reset the stream and verify size returns to 0
        out.reset();
        assertEquals("Size after reset should be 0", 0, out.size());

        // write again after reset to ensure size works post‑reset
        byte[] secondChunk = {1, 2, 3};
        out.write(secondChunk);
        assertEquals("Size after writing secondChunk", secondChunk.length, out.size());
    }
}
