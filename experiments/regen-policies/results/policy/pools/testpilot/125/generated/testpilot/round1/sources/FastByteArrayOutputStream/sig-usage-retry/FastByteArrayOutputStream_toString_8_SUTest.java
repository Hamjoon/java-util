package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;

public class FastByteArrayOutputStream_toString_8_SUTest {

    @Test
    public void testToString() throws IOException {
        // 1. Empty stream should return an empty string
        FastByteArrayOutputStream emptyStream = new FastByteArrayOutputStream();
        assertEquals("Empty FastByteArrayOutputStream should produce empty string", "", emptyStream.toString());

        // 2. Write a known string using the platform default charset and verify toString()
        String original = "Hello, 世界"; // contains ASCII and non‑ASCII characters
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] bytes = original.getBytes(); // default charset
        stream.write(bytes, 0, bytes.length);
        assertEquals("FastByteArrayOutputStream.toString() should return the original string", original, stream.toString());

        // 3. Append more data and ensure toString reflects the full content
        String append = " - appended";
        stream.write(append.getBytes());
        String expected = original + append;
        assertEquals("FastByteArrayOutputStream.toString() should reflect appended data", expected, stream.toString());
    }
}
