package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_toByteArray_5_STest {

    @Test
    public void testToByteArray() {
        // Create a new stream and verify that an empty stream returns an empty array
        FastByteArrayOutputStream emptyStream = new FastByteArrayOutputStream();
        byte[] emptyResult = emptyStream.toByteArray();
        assertNotNull("Result should never be null", emptyResult);
        assertEquals("Empty stream should produce zero‑length array", 0, emptyResult.length);

        // Write a known sequence of bytes
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = new byte[] { 10, 20, 30, 40, 50 };
        stream.write(data, 0, data.length);

        // Retrieve the byte array and verify its contents
        byte[] result = stream.toByteArray();
        assertArrayEquals("toByteArray should return the exact data written", data, result);

        // Modify the returned array and ensure the stream's internal buffer is not affected
        result[0] = (byte) 99;
        byte[] secondRead = stream.toByteArray();
        assertEquals("Internal buffer must be independent of the returned array", 10, secondRead[0] & 0xFF);
        assertNotEquals("Modified external array must not affect subsequent reads", 99, secondRead[0] & 0xFF);
    }
}
