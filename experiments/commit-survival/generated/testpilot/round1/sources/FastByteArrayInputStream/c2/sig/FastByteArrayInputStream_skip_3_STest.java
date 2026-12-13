package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

/**
 * Tests for {@link FastByteArrayInputStream#skip(long)}.
 */
public class FastByteArrayInputStream_skip_3_STest {

    @Test
    public void testSkip() throws IOException {
        // Normal skip within bounds
        FastByteArrayInputStream stream = new FastByteArrayInputStream(new byte[]{0, 1, 2, 3, 4, 5});
        long skipped = stream.skip(3);
        assertEquals("Should skip exactly 3 bytes", 3L, skipped);
        int afterSkip = stream.read();
        assertEquals("Byte after skipping 3 should be the 4th element (value 3)", 3, afterSkip);

        // Skip beyond the remaining bytes
        long skippedBeyond = stream.skip(100);
        assertEquals("Should skip only the remaining 2 bytes", 2L, skippedBeyond);
        int eof = stream.read();
        assertEquals("Stream should be at EOF after skipping past the end", -1, eof);

        // Negative skip should be a no‑op and return 0
        FastByteArrayInputStream negStream = new FastByteArrayInputStream(new byte[]{9, 8, 7});
        long negSkipped = negStream.skip(-5);
        assertEquals("Negative skip must return 0", 0L, negSkipped);
        int firstByte = negStream.read();
        assertEquals("Stream position must be unchanged after negative skip", 9, firstByte);
    }
}
