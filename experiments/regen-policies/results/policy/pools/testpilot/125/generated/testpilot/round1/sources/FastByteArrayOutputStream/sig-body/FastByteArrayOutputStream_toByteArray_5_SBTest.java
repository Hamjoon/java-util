package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_toByteArray_5_SBTest {

    @Test
    public void testToByteArray() {
        // Create a fresh stream and verify that an empty stream returns an empty array.
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] empty = baos.toByteArray();
        assertEquals("Empty stream should produce zero‑length array", 0, empty.length);

        // Write a known sequence of bytes.
        byte[] data = new byte[] {1, 2, 3, 4, 5};
        baos.write(data, 0, data.length);

        // toByteArray should return a copy containing exactly the written bytes.
        byte[] firstCopy = baos.toByteArray();
        assertArrayEquals("toByteArray must return the exact data written", data, firstCopy);
        assertEquals("Returned array length must match written byte count", data.length, firstCopy.length);

        // Mutate the returned array and ensure the stream's internal buffer is unaffected.
        firstCopy[0] = 99;
        byte[] secondCopy = baos.toByteArray();
        assertEquals("Internal buffer must be immutable via the returned array", 1, secondCopy[0]);
        assertArrayEquals("Subsequent toByteArray call must still match original data", data, secondCopy);
    }
}
