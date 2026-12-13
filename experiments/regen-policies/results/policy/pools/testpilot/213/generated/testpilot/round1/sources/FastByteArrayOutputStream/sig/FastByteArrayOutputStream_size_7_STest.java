package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_size_7_STest {

    @Test
    public void testSize() throws Exception {
        // Verify initial size is zero
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        assertEquals("Initial size should be 0", 0, baos.size());

        // Write a byte array and check size
        byte[] data = new byte[] {1, 2, 3, 4, 5};
        baos.write(data, 0, data.length);
        assertEquals("Size after writing byte array", data.length, baos.size());

        // Write a single byte and verify size increments correctly
        baos.write(0xFF);
        assertEquals("Size after writing one more byte", data.length + 1, baos.size());
    }
}
