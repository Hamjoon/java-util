package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_reset_6_SBTest {

    @Test
    public void testReset() throws Exception {
        // Arrange: a simple byte array and a stream over it
        byte[] data = new byte[] {10, 20, 30, 40, 50};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Verify that the stream supports mark/reset
        assertTrue("FastByteArrayInputStream should support mark/reset", stream.markSupported());

        // Act: read two bytes, set a mark, read another byte, then reset
        int first = stream.read();   // 10
        int second = stream.read();  // 20
        assertEquals(10, first);
        assertEquals(20, second);

        // Mark the current position (after having read two bytes)
        stream.mark(0);

        // Read the next byte (should be 30)
        int third = stream.read();
        assertEquals(30, third);

        // Reset should bring the position back to the mark (i.e., before the 30)
        stream.reset();

        // After reset, reading again should return the same byte (30)
        int afterReset = stream.read();
        assertEquals("After reset the stream should return the same byte as before", 30, afterReset);

        // Subsequent reads should continue normally (40, then 50)
        int fourth = stream.read();
        int fifth = stream.read();
        assertEquals(40, fourth);
        assertEquals(50, fifth);

        // End of stream should now be -1
        assertEquals(-1, stream.read());
    }
}
