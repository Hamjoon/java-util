package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.io.StringReader;

/**
 * Tests the protected {@code movePosition(char)} method of {@link FastReader}.
 * The test uses a small subclass that simply exposes the method, and then
 * inspects the internal state of the reader via reflection.
 */
public class FastReader_movePosition_2_STest {

    /** Simple subclass that makes the protected method visible to the test. */
    private static class TestFastReader extends FastReader {
        TestFastReader(String s) {
            // FastReader expects a Reader and the initial line/column numbers.
            super(new StringReader(s), 1, 1);
        }

        /** Expose the protected method for the test. */
        void exposeMovePosition(char ch) {
            super.movePosition(ch);
        }
    }

    @Test
    public void testMovePosition() throws Exception {
        // Prepare a reader with three characters: 'a', newline, 'b'
        TestFastReader reader = new TestFastReader("a\nb");

        // Helper to read private fields of FastReader
        Field posField    = FastReader.class.getDeclaredField("pos");
        Field lineField   = FastReader.class.getDeclaredField("line");
        Field columnField = FastReader.class.getDeclaredField("column");
        posField.setAccessible(true);
        lineField.setAccessible(true);
        columnField.setAccessible(true);

        // Initial state (before any move)
        assertEquals(0, posField.getInt(reader));
        assertEquals(1, lineField.getInt(reader));
        assertEquals(1, columnField.getInt(reader));

        // Move past 'a'
        reader.exposeMovePosition('a');
        assertEquals(1, posField.getInt(reader));      // one character consumed
        assertEquals(1, lineField.getInt(reader));     // still first line
        assertEquals(2, columnField.getInt(reader));   // column advanced

        // Move past newline '\n'
        reader.exposeMovePosition('\n');
        assertEquals(2, posField.getInt(reader));
        assertEquals(2, lineField.getInt(reader));    // line number increased
        assertEquals(1, columnField.getInt(reader));  // column reset to start of line

        // Move past 'b'
        reader.exposeMovePosition('b');
        assertEquals(3, posField.getInt(reader));
        assertEquals(2, lineField.getInt(reader));    // still second line
        assertEquals(2, columnField.getInt(reader)); // column advanced again
    }
}
