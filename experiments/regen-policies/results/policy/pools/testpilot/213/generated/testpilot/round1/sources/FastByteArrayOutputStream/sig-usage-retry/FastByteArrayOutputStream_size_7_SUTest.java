package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_size_7_SUTest {

    @Test
    public void testSize() throws java.io.IOException {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // Initially empty
        assertEquals(0, baos.size());

        // Write single bytes
        baos.write(0x01);
        baos.write(0xFF);
        assertEquals(2, baos.size());

        // Write a portion of a byte array
        byte[] data = new byte[] {10, 20, 30, 40, 50};
        baos.write(data, 1, 3); // writes 20,30,40
        assertEquals(5, baos.size());

        // Write an entire byte array
        baos.write(data);
        assertEquals(10, baos.size());

        // Reset should clear the buffer
        baos.reset();
        assertEquals(0, baos.size());

        // Write after reset
        baos.write(new byte[7]);
        assertEquals(7, baos.size());
    }
}
