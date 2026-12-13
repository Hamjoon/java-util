package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

public class FastByteArrayOutputStream_toString_8_SBTest {

    @Test
    public void testToString() throws IOException {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // Empty stream should return an empty string
        assertEquals("", baos.toString());

        // Write a known string and verify toString returns it unchanged
        String first = "Hello, FastByteArrayOutputStream!";
        baos.write(first.getBytes());
        assertEquals(first, baos.toString());

        // Append more data and verify the concatenated result
        String second = " More data.";
        baos.write(second.getBytes());
        assertEquals(first + second, baos.toString());
    }
}
