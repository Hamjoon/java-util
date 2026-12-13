package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Field;

public class FastReader_pushback_1_SBTest {

    @Test
    public void testPushback() throws Exception {
        // FastReader requires a Reader plus buffer size and push‑back buffer size.
        // Use reasonable defaults (e.g., 1024 for the read buffer and 10 for push‑back).
        FastReader fr = new FastReader(new StringReader("A\nB"), 1024, 10);

        // Read the first character so that line/col are advanced.
        int read = fr.read();
        assertEquals('A', read);

        // Capture the internal line/col values after the read.
        Field lineField = FastReader.class.getDeclaredField("line");
        lineField.setAccessible(true);
        int lineBefore = (int) lineField.get(fr);

        Field colField = FastReader.class.getDeclaredField("col");
        colField.setAccessible(true);
        int colBefore = (int) colField.get(fr);

        // Push the character back.
        fr.pushback((char) read);

        // After pushback the line/col should have been decremented.
        int lineAfter = (int) lineField.get(fr);
        int colAfter = (int) colField.get(fr);
        assertEquals(lineBefore - 1, lineAfter);
        assertEquals(colBefore - 1, colAfter);

        // -----------------------------------------------------------------
        // Now verify that a pushback buffer overflow throws the expected IOException.
        // Force the internal pushback position to 0 (i.e., buffer is full).
        Field pbPosField = FastReader.class.getDeclaredField("pushbackPosition");
        pbPosField.setAccessible(true);
        pbPosField.setInt(fr, 0);

        try {
            fr.pushback('X');
            fail("Expected IOException due to pushback buffer overflow");
        } catch (IOException e) {
            assertEquals("Pushback buffer overflow", e.getMessage());
        }
    }
}
