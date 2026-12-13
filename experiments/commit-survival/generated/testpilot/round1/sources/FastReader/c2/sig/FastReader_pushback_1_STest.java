package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;
import java.io.IOException;

/**
 * Tests for {@link FastReader#pushback(char)}.
 */
public class FastReader_pushback_1_STest {

    @Test
    public void testPushback() throws IOException {
        // Arrange: a simple source string
        String source = "abc";
        FastReader reader = new FastReader(new StringReader(source));

        // Act: read the first character, push back a different character,
        // then read again to verify the push‑back took effect.
        int first = reader.read();               // should be 'a'
        assertEquals('a', first);

        // Push back a custom character
        reader.pushback('z');

        // The next read must return the pushed‑back character
        int afterPushback = reader.read();
        assertEquals('z', afterPushback);

        // Subsequent reads should continue with the original stream
        int second = reader.read();              // should be 'b'
        int third  = reader.read();              // should be 'c'
        assertEquals('b', second);
        assertEquals('c', third);

        // Finally, the stream should be exhausted (read returns -1)
        int eof = reader.read();
        assertEquals(-1, eof);
    }
}
