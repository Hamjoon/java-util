package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

/**
 * Tests the protected FastReader#movePosition(char) method.
 */
public class FastReader_movePosition_2_SBTest {

    /**
     * Subclass that exposes the protected members of FastReader for testing.
     */
    private static class TestFastReader extends FastReader {
        // Use a constructor that accepts a Reader; the content is irrelevant for movePosition tests.
        TestFastReader() {
            super(new StringReader(""));
        }

        // Expose the protected movePosition method.
        void callMovePosition(char ch) {
            super.movePosition(ch);
        }

        // Accessors for the protected line and col fields.
        int getLine() {
            return super.line;
        }

        int getCol() {
            return super.col;
        }

        // Mutators to set initial state.
        void setLine(int line) {
            super.line = line;
        }

        void setCol(int col) {
            super.col = col;
        }
    }

    @Test
    public void testMovePosition() {
        TestFastReader reader = new TestFastReader();

        // Scenario 1: non‑newline character should increment column only.
        reader.setLine(5);
        reader.setCol(10);
        reader.callMovePosition('a');               // any character other than '\n'
        assertEquals("Line should remain unchanged for non‑newline", 5, reader.getLine());
        assertEquals("Column should be incremented by one for non‑newline", 11, reader.getCol());

        // Scenario 2: newline character should increment line and reset column.
        reader.setLine(3);
        reader.setCol(7);
        reader.callMovePosition('\n');              // 0x0a newline
        assertEquals("Line should be incremented for newline", 4, reader.getLine());
        assertEquals("Column should be reset to zero for newline", 0, reader.getCol());
    }
}
