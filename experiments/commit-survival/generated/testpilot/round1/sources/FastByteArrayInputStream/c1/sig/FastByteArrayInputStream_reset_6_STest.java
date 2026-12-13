package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code reset()} method of {@link FastByteArrayInputStream}.
 * The test verifies that:
 * <ul>
 *   <li>Reading some bytes advances the internal pointer.</li>
 *   <li>Calling {@code reset()} returns the pointer to the beginning (or the last mark, which defaults to 0).</li>
 *   <li>Subsequent reads after {@code reset()} produce the original data.</li>
 * </ul>
 */
public class FastByteArrayInputStream_reset_6_STest {

    @Test
    public void testReset() throws Exception {
        // Arrange: create a stream with known content.
        byte[] original = "Hello World".getBytes(StandardCharsets.UTF_8);
        FastByteArrayInputStream stream = new FastByteArrayInputStream(original);

        // Act: read the first 5 bytes.
        byte[] firstRead = new byte[5];
        int bytesRead = stream.read(firstRead);
        assertEquals("Should read exactly 5 bytes", 5, bytesRead);
        assertArrayEquals("First part of the data must match", "Hello".getBytes(StandardCharsets.UTF_8), firstRead);

        // At this point the internal position is 5. Reset should bring it back to 0.
        stream.reset();

        // Act again: read the whole content after reset.
        byte[] afterReset = new byte[original.length];
        int totalRead = stream.read(afterReset);
        assertEquals("After reset, should be able to read the full length", original.length, totalRead);
        assertArrayEquals("Data after reset must be identical to original", original, afterReset);

        // Additional check: ensure that subsequent reads now return -1 (EOF).
        int eof = stream.read();
        assertEquals("Stream should be at EOF after reading all bytes", -1, eof);
    }
}
