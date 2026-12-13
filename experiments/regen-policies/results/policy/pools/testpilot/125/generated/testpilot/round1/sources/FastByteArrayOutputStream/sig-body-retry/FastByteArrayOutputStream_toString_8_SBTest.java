package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_toString_8_SBTest {

    @Test
    public void testToString() throws IOException {
        // Verify that an empty FastByteArrayOutputStream returns an empty string
        FastByteArrayOutputStream empty = new FastByteArrayOutputStream();
        assertEquals("Empty stream should produce empty string", "", empty.toString());

        // Write a known ASCII string and verify toString returns the same content
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        String expected = "JUnit Test";
        baos.write(expected.getBytes()); // uses platform default charset, safe for ASCII
        String actual = baos.toString();

        assertEquals("toString should return the written bytes as a String", expected, actual);
    }
}
