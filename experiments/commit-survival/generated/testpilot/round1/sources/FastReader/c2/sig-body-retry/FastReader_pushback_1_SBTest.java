package com.cedarsoftware.util;

import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FastReader_pushback_1_SBTest {

    @Test
    public void testPushback() throws Exception {
        // FastReader does not have a String‑based constructor; use a StringReader
        // and supply reasonable buffer sizes (the actual values are not important
        // for the behaviour under test).
        FastReader fr = new FastReader(new StringReader("a\nb"), 1024, 1024);

        // Read the first character ('a') and the newline.
        int first = fr.read();
        assertEquals('a', first);
        int nl = fr.read();
        assertEquals('\n', nl);

        // Obtain the private 'line' field via reflection.
        Field lineField = FastReader.class.getDeclaredField("line");
        lineField.setAccessible(true);
        int lineAfterNewline = (int) lineField.get(fr);

        // Push the newline back. According to the implementation, this should
        // decrement the line counter.
        fr.pushback((char) nl);
        int lineAfterPushback = (int) lineField.get(fr);
        assertEquals(lineAfterNewline - 1, lineAfterPushback);

        // Reading again should return the same newline character.
        int nlAgain = fr.read();
        assertEquals('\n', nlAgain);

        // --------------------------------------------------------------------
        // Test the overflow condition: when the push‑back buffer is full
        // (pushbackPosition == 0) the method must throw an IOException.
        // --------------------------------------------------------------------
        Field pbPosField = FastReader.class.getDeclaredField("pushbackPosition");
        pbPosField.setAccessible(true);
        // Force the internal position to 0 to simulate a full buffer.
        pbPosField.setInt(fr, 0);

        try {
            fr.pushback('x');
            fail("Expected IOException due to pushback buffer overflow");
        } catch (IOException e) {
            assertEquals("Pushback buffer overflow", e.getMessage());
        }
    }
}
