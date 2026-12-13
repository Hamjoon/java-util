package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Field;

/**
 * Tests for {@link FastReader#pushback(char)}.
 */
public class FastReader_pushback_1_SBTest {

    @Test
    public void testPushback() throws Exception {
        // --------------------------------------------------------------------
        // Setup a FastReader on an empty source – we will manipulate its internal
        // state via reflection to test the pushback logic in isolation.
        // --------------------------------------------------------------------
        FastReader fr = new FastReader(new StringReader(""));

        // Access private fields
        Field lineField = FastReader.class.getDeclaredField("line");
        Field colField = FastReader.class.getDeclaredField("col");
        Field pushbackPosField = FastReader.class.getDeclaredField("pushbackPosition");
        Field pushbackBufField = FastReader.class.getDeclaredField("pushbackBuffer");

        lineField.setAccessible(true);
        colField.setAccessible(true);
        pushbackPosField.setAccessible(true);
        pushbackBufField.setAccessible(true);

        char[] pushbackBuffer = (char[]) pushbackBufField.get(fr);
        int bufferSize = pushbackBuffer.length;

        // --------------------------------------------------------------------
        // 1. Normal pushback of a non‑newline character – column should decrement.
        // --------------------------------------------------------------------
        lineField.setInt(fr, 3);
        colField.setInt(fr, 7);
        // reset pushback position to "empty" (i.e. at the end of the buffer)
        pushbackPosField.setInt(fr, bufferSize);

        fr.pushback('a'); // no exception expected

        // After pushback, column must be decremented, line unchanged.
        assertEquals("Line should stay the same after non‑newline pushback", 3, lineField.getInt(fr));
        assertEquals("Column should decrement after non‑newline pushback", 6, colField.getInt(fr));

        // Verify the character was stored at the correct slot.
        int expectedPos = bufferSize - 1;
        assertEquals("Pushback buffer should contain the pushed character",
                'a', pushbackBuffer[expectedPos]);

        // --------------------------------------------------------------------
        // 2. Pushback of a newline character – line should decrement, column unchanged.
        // --------------------------------------------------------------------
        // Reset state
        lineField.setInt(fr, 4);
        colField.setInt(fr, 1);
        pushbackPosField.setInt(fr, bufferSize);

        fr.pushback('\n'); // newline = 0x0a

        assertEquals("Line should decrement after newline pushback", 3, lineField.getInt(fr));
        assertEquals("Column should stay unchanged after newline pushback", 1, colField.getInt(fr));

        // Verify the newline was stored correctly.
        expectedPos = bufferSize - 1;
        assertEquals("Pushback buffer should contain the newline character",
                '\n', pushbackBuffer[expectedPos]);

        // --------------------------------------------------------------------
        // 3. Pushback buffer overflow – when pushbackPosition == 0 an IOException is thrown.
        // --------------------------------------------------------------------
        // Force overflow condition
        pushbackPosField.setInt(fr, 0);
        try {
            fr.pushback('b');
            fail("Expected IOException due to pushback buffer overflow");
        } catch (IOException ex) {
            assertEquals("Pushback buffer overflow", ex.getMessage());
        }
    }
}
