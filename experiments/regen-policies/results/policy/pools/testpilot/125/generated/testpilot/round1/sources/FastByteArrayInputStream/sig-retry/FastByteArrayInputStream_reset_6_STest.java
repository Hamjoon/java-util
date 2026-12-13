package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.io.IOException;   // added import for IOException

public class FastByteArrayInputStream_reset_6_STest {

    @Test
    public void testReset() throws IOException {   // declare IOException
        // Prepare a simple byte array
        byte[] data = "abcdef".getBytes(StandardCharsets.UTF_8);

        // -----------------------------------------------------------------
        // 1. Verify that reset() returns the stream to the previously set mark
        // -----------------------------------------------------------------
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Read first three bytes: 'a', 'b', 'c'
        byte[] firstRead = new byte[3];
        int count = stream.read(firstRead);
        assertEquals("Should read 3 bytes", 3, count);
        assertArrayEquals(new byte[]{'a', 'b', 'c'}, firstRead);

        // Set a mark at the current position (right after 'c')
        stream.mark(0);

        // Read next two bytes: 'd', 'e'
        byte[] secondRead = new byte[2];
        count = stream.read(secondRead);
        assertEquals("Should read 2 bytes", 2, count);
        assertArrayEquals(new byte[]{'d', 'e'}, secondRead);

        // Reset to the previously set mark (position after 'c')
        stream.reset();

        // After reset we should read 'd', 'e' again
        byte[] afterReset = new byte[2];
        count = stream.read(afterReset);
        assertEquals("Should read 2 bytes after reset", 2, count);
        assertArrayEquals(new byte[]{'d', 'e'}, afterReset);

        // Reset again (still at the same mark) and verify the same result
        stream.reset();
        count = stream.read(afterReset);
        assertEquals("Should read 2 bytes after second reset", 2, count);
        assertArrayEquals(new byte[]{'d', 'e'}, afterReset);

        // -----------------------------------------------------------------
        // 2. Verify that reset() without an explicit prior mark returns to start
        // -----------------------------------------------------------------
        FastByteArrayInputStream stream2 = new FastByteArrayInputStream(data);
        // Consume a couple of bytes
        stream2.read(); // 'a'
        stream2.read(); // 'b'

        // Reset (no explicit mark was set, default mark is 0)
        stream2.reset();

        // The next byte should be the first one again ('a')
        int firstByte = stream2.read();
        assertEquals("After reset without explicit mark, first byte should be 'a'", 'a', firstByte);
    }
}
