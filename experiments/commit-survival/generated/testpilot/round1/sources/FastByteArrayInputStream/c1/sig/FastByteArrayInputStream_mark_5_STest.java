package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_mark_5_STest {

    @Test
    public void testMark() {
        // Arrange: a known byte sequence
        byte[] data = new byte[] {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // Act: read two bytes, then mark, read two more, reset, and read again
        int first = in.read();   // 0
        int second = in.read();  // 1
        assertEquals(0, first);
        assertEquals(1, second);

        // Mark the current position (which should be at index 2)
        in.mark(10); // readLimit larger than remaining bytes

        // Read the next two bytes after the mark
        int third = in.read();   // 2
        int fourth = in.read();  // 3
        assertEquals(2, third);
        assertEquals(3, fourth);

        // Reset back to the mark
        in.reset();

        // After reset we should read the same two bytes again
        int thirdAfterReset = in.read();   // should be 2 again
        int fourthAfterReset = in.read();  // should be 3 again
        assertEquals(2, thirdAfterReset);
        assertEquals(3, fourthAfterReset);

        // Continue reading to ensure stream proceeds correctly after reset
        int fifth = in.read();   // 4
        int sixth = in.read();   // 5
        assertEquals(4, fifth);
        assertEquals(5, sixth);
    }
}
