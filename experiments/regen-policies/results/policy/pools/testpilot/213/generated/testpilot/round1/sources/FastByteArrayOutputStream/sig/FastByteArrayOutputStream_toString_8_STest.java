package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_toString_8_STest {

    @Test
    public void testToString() {
        // 1. An empty FastByteArrayOutputStream should produce an empty String.
        FastByteArrayOutputStream emptyStream = new FastByteArrayOutputStream();
        assertEquals("Empty stream should return empty string", "", emptyStream.toString());

        // 2. Write a known ASCII string and verify that toString returns the same value.
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        String expected = "Hello, FastByteArrayOutputStream!";
        byte[] data = expected.getBytes(); // uses platform default charset, same as FastByteArrayOutputStream
        stream.write(data, 0, data.length);
        assertEquals("Stream content should match the written string", expected, stream.toString());

        // 3. Append a single byte (the exclamation mark) and verify the updated string.
        stream.write('!');
        String expectedAfterAppend = expected + "!";
        assertEquals("After appending a single byte, toString should reflect the new content",
                     expectedAfterAppend, stream.toString());
    }
}
