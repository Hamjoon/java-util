package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class FastByteArrayOutputStream_toString_8_SBUTest {

    @Test
    public void testToString() throws Exception {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // Empty stream should return an empty string
        assertEquals("", baos.toString());

        // Write a UTF‑8 string and verify toString returns the same value
        String s1 = "Hello, 世界!";
        byte[] bytes1 = s1.getBytes(StandardCharsets.UTF_8);
        baos.write(bytes1, 0, bytes1.length);
        assertEquals(s1, baos.toString());

        // Append more data and verify the concatenated result
        String s2 = " More data.";
        baos.write(s2.getBytes(StandardCharsets.UTF_8));
        assertEquals(s1 + s2, baos.toString());

        // Reset the stream and write a different string
        baos.reset();
        String s3 = "New content";
        baos.write(s3.getBytes(StandardCharsets.UTF_8));
        assertEquals(s3, baos.toString());
    }
}
