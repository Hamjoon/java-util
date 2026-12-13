package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;

public class FastByteArrayInputStream_mark_5_SBTest {

    @Test
    public void testMark() throws IOException {
        // Arrange: a simple byte array with known content
        byte[] source = new byte[] {0, 1, 2, 3, 4, 5};

        FastByteArrayInputStream stream = new FastByteArrayInputStream(source);

        // Act: read the first two bytes
        int first = stream.read();   // 0
        int second = stream.read();  // 1
        assertEquals(0, first);
        assertEquals(1, second);

        // Mark the current position (which should be at index 2)
        stream.mark(10);   // readLimit is ignored by the implementation

        // Read the next two bytes after the mark
        int third = stream.read();   // 2
        int fourth = stream.read();  // 3
        assertEquals(2, third);
        assertEquals(3, fourth);

        // Reset back to the marked position
        stream.reset();

        // After reset, the next reads must return the same bytes we read after the mark
        int thirdAfterReset = stream.read();   // should be 2 again
        int fourthAfterReset = stream.read();  // should be 3 again
        assertEquals(2, thirdAfterReset);
        assertEquals(3, fourthAfterReset);

        // Verify that the stream continues correctly after the reset point
        int fifth = stream.read();   // 4
        int sixth = stream.read();   // 5
        assertEquals(4, fifth);
        assertEquals(5, sixth);

        // End of stream should now return -1
        assertEquals(-1, stream.read());

        // Finally, ensure that markSupported() reports true (required for mark/reset contract)
        assertTrue(stream.markSupported());
    }
}
