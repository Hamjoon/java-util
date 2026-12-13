package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.io.IOException;

/**
 * Test class for {@link FastByteArrayOutputStream#toString()}.
 */
public class FastByteArrayOutputStream_toString_8_STest {

    @Test
    public void testToString() throws IOException {
        // Arrange
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        String expected = "Hello, 世界!"; // includes ASCII and non‑ASCII characters

        // Act
        baos.write(expected.getBytes(StandardCharsets.UTF_8));
        String actual = baos.toString(); // uses the platform default charset, which for this library is UTF‑8

        // Assert
        assertEquals("The string representation should match the original input", expected, actual);
    }
}
