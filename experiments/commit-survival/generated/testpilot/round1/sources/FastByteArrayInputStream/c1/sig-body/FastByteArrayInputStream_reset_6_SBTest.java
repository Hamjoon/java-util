package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_reset_6_SBTest {

    @Test
    public void testReset() throws Exception {
        // Arrange: create a stream with known content
        byte[] data = new byte[] {10, 20, 30, 40, 50};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act: read the first byte, then set a mark
        int firstByte = stream.read();
        assertEquals("First byte should be 10", 10, firstByte);

        // Mark the current position (after the first byte)
        stream.mark(0);

        // Read the next two bytes and capture them
        byte[] afterMark = new byte[2];
        int readCount = stream.read(afterMark);
        assertEquals("Should read two bytes after mark", 2, readCount);
        assertArrayEquals("Bytes after mark should be {20,30}", new byte[]{20, 30}, afterMark);

        // Reset to the previously set mark
        stream.reset();

        // Read again the two bytes after the mark; they should be identical to the previous read
        byte[] afterReset = new byte[2];
        int readCountReset = stream.read(afterReset);
        assertEquals("Should read two bytes after reset", 2, readCountReset);
        assertArrayEquals("Bytes after reset should match bytes after mark", new byte[]{20, 30}, afterReset);

        // Verify that the stream continues correctly after the reset read
        int nextByte = stream.read();
        assertEquals("Next byte after the two-byte block should be 40", 40, nextByte);

        // Clean up
        stream.close();
    }
}
