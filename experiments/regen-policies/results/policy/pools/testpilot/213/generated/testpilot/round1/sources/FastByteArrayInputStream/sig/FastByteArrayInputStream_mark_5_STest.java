package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link FastByteArrayInputStream#mark(int)} method.
 */
public class FastByteArrayInputStream_mark_5_STest {

    @Test
    public void testMark() {
        // Prepare a known byte sequence.
        byte[] source = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);

        // Read the first byte to move the cursor forward.
        int first = in.read();
        assertEquals('H', first);

        // Mark the current position (right after 'H') with a read limit that exceeds the remaining bytes.
        in.mark(100);

        // Read the next five bytes.
        byte[] buffer = new byte[5];
        int readCount = in.read(buffer, 0, buffer.length);
        assertEquals(5, readCount);
        assertArrayEquals("elloW".getBytes(StandardCharsets.UTF_8), buffer);

        // Reset to the previously marked position.
        in.reset();

        // After reset the next byte should be the first byte we read after the mark ('e').
        int afterReset = in.read();
        assertEquals('e', afterReset);

        // Read the remaining bytes to ensure the stream continues correctly.
        byte[] remaining = new byte[4];
        int remainingCount = in.read(remaining);
        assertEquals(4, remainingCount);
        assertArrayEquals("llo".getBytes(StandardCharsets.UTF_8), new byte[]{remaining[0], remaining[1], remaining[2]});
        // The last byte should be 'd' (the final character of the original string).
        int lastByte = in.read();
        assertEquals('d', lastByte);

        // Verify that the stream is now at EOF.
        assertEquals(-1, in.read());
    }
}
