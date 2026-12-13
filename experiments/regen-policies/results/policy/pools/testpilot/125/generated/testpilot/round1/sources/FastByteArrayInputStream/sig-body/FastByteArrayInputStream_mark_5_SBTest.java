package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_mark_5_SBTest {

    @Test
    public void testMark() throws Exception {
        // Arrange: a known byte sequence
        byte[] data = new byte[] {0, 1, 2, 3, 4};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // Act: read two bytes, then mark the current position
        assertEquals(0, in.read());   // pos = 1
        assertEquals(1, in.read());   // pos = 2
        in.mark(10);                  // mark should be set to pos (2)

        // Read two more bytes after the mark
        int third = in.read();        // should be 2
        int fourth = in.read();       // should be 3
        assertEquals(2, third);
        assertEquals(3, fourth);

        // Reset to the previously marked position
        in.reset();                    // pos should return to 2

        // Verify that reading again yields the same bytes as before the reset
        int thirdAgain = in.read();    // should be 2 again
        int fourthAgain = in.read();   // should be 3 again
        assertEquals(third, thirdAgain);
        assertEquals(fourth, fourthAgain);

        // Continue reading to the end to ensure stream state is consistent
        int fifth = in.read();         // should be 4
        assertEquals(4, fifth);

        // After the end of the stream, read() must return -1
        assertEquals(-1, in.read());

        // Verify that calling mark with a different readLimit does not affect behaviour
        in.reset();                    // reset back to the last mark (still position 2)
        in.mark(0);                    // readLimit is ignored
        assertEquals(2, in.read());   // should read 2 again
    }
}
