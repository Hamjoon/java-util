package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_mark_5_SBTest {

    @Test
    public void testMark() {
        // Prepare a known byte sequence
        byte[] data = new byte[] {10, 20, 30, 40, 50};

        // Create the stream
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // Read first two bytes – position should now be 2
        assertEquals(10, in.read());
        assertEquals(20, in.read());

        // Mark the current position (pos == 2) with an arbitrary readLimit
        in.mark(5);

        // Read next two bytes
        assertEquals(30, in.read());
        assertEquals(40, in.read());

        // Reset should bring us back to the marked position (pos == 2)
        in.reset();

        // After reset, the next byte must be the same as the one read after the mark
        assertEquals(30, in.read());
        // And the following byte must also match
        assertEquals(40, in.read());

        // Mark again, this time with a different readLimit (including zero)
        in.mark(0);

        // Read the final byte
        assertEquals(50, in.read());

        // Reset should return to the position just after the second mark (pos == 4)
        in.reset();

        // The final byte should be readable again
        assertEquals(50, in.read());

        // Ensure the stream is now at EOF
        assertEquals(-1, in.read());
    }
}
