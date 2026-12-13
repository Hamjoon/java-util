package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

/**
 * Tests the {@code mark(int)} method of {@link FastByteArrayInputStream}.
 * The test verifies that:
 * <ul>
 *   <li>The mark is set to the current position regardless of the {@code readLimit} argument.</li>
 *   <li>After calling {@code reset()}, the stream returns to the marked position.</li>
 *   <li>Subsequent reads after a reset behave exactly as if the stream had never advanced past the mark.</li>
 * </ul>
 */
public class FastByteArrayInputStream_mark_5_STest {

    @Test
    public void testMark() throws IOException {
        // Arrange: a simple byte array with known values.
        byte[] data = new byte[] {10, 20, 30, 40, 50};

        // Act: create the stream and read a couple of bytes to move the cursor.
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        assertEquals(10, in.read()); // first byte
        assertEquals(20, in.read()); // second byte

        // Set a mark with a non‑zero read limit (the limit is ignored by the implementation).
        in.mark(5);

        // Read two more bytes; these should be the bytes after the mark.
        int afterMark1 = in.read(); // expected 30
        int afterMark2 = in.read(); // expected 40
        assertEquals(30, afterMark1);
        assertEquals(40, afterMark2);

        // Reset to the previously set mark.
        in.reset();

        // After reset, the next reads must return the same values as before the reset.
        int resetRead1 = in.read(); // should be 30 again
        int resetRead2 = in.read(); // should be 40 again
        assertEquals(30, resetRead1);
        assertEquals(40, resetRead2);

        // Continue reading to the end of the stream to ensure normal operation resumes.
        int finalByte = in.read(); // expected 50
        int eof = in.read();       // expected -1 (end of stream)
        assertEquals(50, finalByte);
        assertEquals(-1, eof);

        // Verify that calling mark with a read limit of zero still works.
        in = new FastByteArrayInputStream(data);
        in.read(); // advance one byte (now at position 1)
        in.mark(0); // mark at position 1
        assertEquals(20, in.read()); // read next byte (position 2)
        in.reset(); // back to position 1
        assertEquals(20, in.read()); // should read the same byte again
    }
}
