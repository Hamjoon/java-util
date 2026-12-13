package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FastReader_pushback_1_SBTest {

    @Test
    public void testPushback() throws Exception {
        // --------------------------------------------------------------------
        // Normal push‑back behaviour – line/column counters are restored
        // --------------------------------------------------------------------
        // FastReader now requires a Reader plus buffer size and push‑back size.
        // The values 1024 (read buffer) and 10 (push‑back buffer) are sufficient
        // for the test scenario.
        FastReader fr = new FastReader(new StringReader("a\nb"), 1024, 10);

        // read first character ('a')
        int first = fr.read();                     // should be 'a'
        assertEquals('a', first);

        int lineBefore = (int) getPrivateField(fr, "line");
        int colBefore  = (int) getPrivateField(fr, "col");

        // push the character back
        fr.pushback((char) first);

        // after pushback the column must have been decremented (line unchanged)
        int lineAfterPush = (int) getPrivateField(fr, "line");
        int colAfterPush  = (int) getPrivateField(fr, "col");
        assertEquals(lineBefore, lineAfterPush);
        assertEquals(colBefore - 1, colAfterPush);

        // reading again must give the same character and restore counters
        int second = fr.read();
        assertEquals(first, second);

        int lineAfterRead = (int) getPrivateField(fr, "line");
        int colAfterRead  = (int) getPrivateField(fr, "col");
        assertEquals(lineBefore, lineAfterRead);
        assertEquals(colBefore, colAfterRead);

        // --------------------------------------------------------------------
        // Push‑back buffer overflow – should throw IOException
        // --------------------------------------------------------------------
        // Force the internal push‑back position to 0 (buffer full) via reflection
        setPrivateField(fr, "pushbackPosition", 0);
        try {
            fr.pushback('x');
            fail("Expected IOException due to pushback buffer overflow");
        } catch (IOException expected) {
            // expected exception
            assertEquals("Pushback buffer overflow", expected.getMessage());
        }
    }

    // ------------------------------------------------------------------------
    // Helper methods for reflective access to private fields
    // ------------------------------------------------------------------------
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }
}
