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
        // Arrange: create a stream and write a known UTF‑8 string into it.
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        String expected = "Hello, 世界";                     // contains ASCII and non‑ASCII characters
        byte[] data = expected.getBytes(StandardCharsets.UTF_8);
        baos.write(data);

        // Act: obtain the string representation.
        String actual = baos.toString();

        // Assert: the string returned by toString() must match the original string.
        assertEquals("The toString() result should match the original UTF‑8 content", expected, actual);
    }
}
