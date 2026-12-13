package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;

public class FastByteArrayOutputStream_toString_8_SUTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create the stream and some test data containing ASCII and non‑ASCII characters
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        String expected = "Hello, 世界!";

        // Act: write the bytes using UTF‑8 encoding and obtain the string representation
        stream.write(expected.getBytes(StandardCharsets.UTF_8));
        // Use the UTF‑8 overload of toString to decode the bytes correctly
        String actual = stream.toString(StandardCharsets.UTF_8.name());

        // Assert: the string returned by toString(Charset) must match the written UTF‑8 data
        assertEquals("The string returned by toString() must match the written UTF‑8 data",
                     expected, actual);

        // Additional sanity check: an empty stream should return an empty string
        FastByteArrayOutputStream emptyStream = new FastByteArrayOutputStream();
        assertEquals("Empty FastByteArrayOutputStream should produce an empty string",
                     "", emptyStream.toString());
    }
}
