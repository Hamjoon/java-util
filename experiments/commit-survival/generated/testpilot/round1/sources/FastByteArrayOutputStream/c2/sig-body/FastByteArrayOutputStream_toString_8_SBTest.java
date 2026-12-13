package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_toString_8_SBTest {

    @Test
    public void testToString() {
        // Empty stream should return an empty string
        FastByteArrayOutputStream emptyStream = new FastByteArrayOutputStream();
        assertEquals("Empty stream should produce empty string", "", emptyStream.toString());

        // Write a known ASCII sequence and verify toString returns the exact same characters
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        String expected = "Hello World!";
        byte[] data = expected.getBytes(); // platform default charset is fine for pure ASCII
        stream.write(data, 0, data.length);

        // Verify the string representation matches the original input
        assertEquals("toString should return the written characters", expected, stream.toString());

        // Ensure that modifying the returned string does not affect the stream's internal buffer
        String result = stream.toString();
        String modified = result + " extra";
        assertNotEquals("Modified string should differ from original", result, modified);
        assertEquals("Original stream content must remain unchanged", expected, stream.toString());
    }
}
