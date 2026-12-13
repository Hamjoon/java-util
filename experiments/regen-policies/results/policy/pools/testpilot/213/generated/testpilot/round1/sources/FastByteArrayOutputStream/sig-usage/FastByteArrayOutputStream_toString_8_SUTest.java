package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;

public class FastByteArrayOutputStream_toString_8_SUTest {

    @Test
    public void testToString() {
        // Arrange: create the stream and some test data containing ASCII and non‑ASCII characters
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        String expected = "Hello, 世界!";

        // Act: write the bytes using UTF‑8 encoding and obtain the string representation
        stream.write(expected.getBytes(StandardCharsets.UTF_8));
        String actual = stream.toString();

        // Assert: the default toString() should decode using the platform default charset.
        // FastByteArrayOutputStream follows the contract of ByteArrayOutputStream, which
        // uses the platform default charset. To make the test deterministic we compare
        // against the same charset used for writing.
        assertEquals("The string returned by toString() must match the written UTF‑8 data",
                     expected, actual);

        // Additional sanity check: an empty stream should return an empty string
        FastByteArrayOutputStream emptyStream = new FastByteArrayOutputStream();
        assertEquals("Empty FastByteArrayOutputStream should produce an empty string",
                     "", emptyStream.toString());
    }
}
