package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_toByteArray_5_SBTest {

    @Test
    public void testToByteArray() throws Exception {
        // Create a fresh stream and verify that an empty byte array is returned.
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] empty = baos.toByteArray();
        assertEquals("Empty stream should return zero‑length array", 0, empty.length);

        // Write a known sequence of bytes.
        byte[] data = new byte[] {1, 2, 3, 4, 5};
        baos.write(data, 0, data.length);

        // toByteArray should return a copy containing exactly the written bytes.
        byte[] copy = baos.toByteArray();
        assertArrayEquals("Returned array should match written data", data, copy);
        assertEquals("Returned array length should equal count", data.length, copy.length);

        // Modifying the returned array must not affect the stream's internal buffer.
        copy[0] = 99;
        byte[] copyAfterModification = baos.toByteArray();
        assertEquals("Stream's internal data must remain unchanged after external modification",
                     1, copyAfterModification[0]);

        // Each call must return a new array instance.
        assertNotSame("Each call to toByteArray should produce a new array instance", copy, copyAfterModification);
    }
}
