package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;
import java.io.IOException;

/**
 * Tests the {@code pushback(char)} method of {@link FastReader}.
 * The test reads a character, pushes it back, and then verifies that the
 * next read returns the same character followed by the subsequent characters
 * in the original order.
 */
public class FastReader_pushback_1_STest {

    @Test
    public void testPushback() throws IOException {
        // Arrange: create a FastReader over a known string.
        // FastReader's constructor requires a Reader plus buffer and push‑back sizes.
        String data = "ABC";
        FastReader reader = new FastReader(new StringReader(data), 1024, 10);

        // Act: read the first character, push it back, then read again.
        int firstRead = reader.read();               // should be 'A'
        assertEquals('A', firstRead);                // sanity check initial read

        // Push the character back onto the stream.
        reader.pushback((char) firstRead);

        // Read again – should get the same character we just pushed back.
        int afterPushback = reader.read();
        assertEquals('A', afterPushback);

        // The next read should now return the second character of the original data.
        int secondChar = reader.read();
        assertEquals('B', secondChar);

        // Clean up.
        reader.close();
    }
}
