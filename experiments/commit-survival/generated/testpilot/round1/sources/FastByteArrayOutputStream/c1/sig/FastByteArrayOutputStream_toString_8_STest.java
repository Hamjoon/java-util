package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link FastByteArrayOutputStream#toString()} method.
 */
public class FastByteArrayOutputStream_toString_8_STest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create the stream and a known ASCII string.
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        String expected = "The quick brown fox jumps over the lazy dog";

        // Act: write the bytes using a known charset (UTF‑8) and obtain the string.
        baos.write(expected.getBytes(StandardCharsets.UTF_8));
        String actual = baos.toString();

        // Assert: the default toString() must produce the original string.
        assertEquals("toString() should return the exact characters written", expected, actual);

        // Additional check: after writing more data, toString() reflects the new content.
        String addition = " and then runs away.";
        baos.write(addition.getBytes(StandardCharsets.UTF_8));
        String combined = baos.toString();
        assertEquals("toString() should reflect all data written so far",
                expected + addition, combined);
    }
}
