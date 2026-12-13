package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;

public class FastByteArrayInputStream_available_4_STest {

    @Test
    public void testAvailable() throws IOException {
        // Normal non‑empty array
        byte[] data = new byte[] {1, 2, 3, 4, 5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // initially all bytes are available
        assertEquals(data.length, in.available());

        // read a single byte
        int first = in.read();
        assertEquals(1, first);
        assertEquals(data.length - 1, in.available());

        // read two more bytes into a buffer
        byte[] buf = new byte[2];
        int readCount = in.read(buf);
        assertEquals(2, readCount);
        assertArrayEquals(new byte[] {2, 3}, buf);
        assertEquals(data.length - 3, in.available());

        // skip the remaining bytes (there are 2 left)
        long skipped = in.skip(10);
        assertEquals(2L, skipped);
        assertEquals(0, in.available());

        // further reads should return -1 and available stays 0
        assertEquals(-1, in.read());
        assertEquals(0, in.available());

        // Empty array – available must be 0 from the start
        FastByteArrayInputStream empty = new FastByteArrayInputStream(new byte[0]);
        assertEquals(0, empty.available());
    }
}
