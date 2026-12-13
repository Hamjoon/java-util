package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

public class FastByteArrayOutputStream_toString_8_SBUTest {

    @Test
    public void testToString() throws IOException {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // 1. Empty stream should produce an empty string.
        assertEquals("Empty stream should return empty string", "", baos.toString());

        // 2. Write a known ASCII string and verify toString().
        String first = "Hello, FastByteArrayOutputStream!";
        baos.write(first.getBytes());
        assertEquals("toString should return the written characters", first, baos.toString());

        // 3. Append more data and verify the cumulative result.
        String second = " Additional text.";
        baos.write(second.getBytes());
        String expected = first + second;
        assertEquals("toString should reflect all written data", expected, baos.toString());
    }
}
