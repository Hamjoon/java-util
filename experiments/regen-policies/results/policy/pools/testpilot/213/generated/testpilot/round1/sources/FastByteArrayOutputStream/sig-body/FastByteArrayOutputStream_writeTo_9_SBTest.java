package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link FastByteArrayOutputStream#writeTo(java.io.OutputStream)}.
 */
public class FastByteArrayOutputStream_writeTo_9_SBTest {

    @Test
    public void testWriteTo() throws IOException {
        // Arrange: create a FastByteArrayOutputStream and fill it with known data
        FastByteArrayOutputStream fastOut = new FastByteArrayOutputStream();
        byte[] expected = "FastByteArrayOutputStream test payload".getBytes(StandardCharsets.UTF_8);
        fastOut.write(expected);

        // Act: write the contents to a regular ByteArrayOutputStream
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        fastOut.writeTo(target);

        // Assert: the target stream contains exactly the same bytes as the source
        byte[] actual = target.toByteArray();
        assertArrayEquals("The bytes written to the target OutputStream must match the source data",
                expected, actual);

        // Additional sanity check: FastByteArrayOutputStream's own toByteArray should match as well
        assertArrayEquals("FastByteArrayOutputStream's internal buffer should remain unchanged after writeTo",
                expected, fastOut.toByteArray());
    }
}
