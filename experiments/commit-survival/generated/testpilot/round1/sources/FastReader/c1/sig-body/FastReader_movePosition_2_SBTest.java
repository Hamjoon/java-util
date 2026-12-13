package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

/**
 * Tests the protected FastReader#movePosition(char) method.
 * The test creates a concrete subclass that exposes the method and
 * verifies the line/column handling for newline and non‑newline characters.
 */
public class FastReader_movePosition_2_SBTest {

    /** Simple concrete subclass that makes the protected method public for testing. */
    private static class TestFastReader extends FastReader {
        public TestFastReader() {
            super(new StringReader(""));   // FastReader expects a Reader; content is irrelevant.
        }

        /** Expose the protected movePosition method. */
        public void exposeMovePosition(char ch) {
            super.movePosition(ch);
        }

        /** Accessors for the protected line/col fields (visible because we are in the same package). */
        public int getLine() {
            return line;
        }

        public int getCol() {
            return col;
        }
    }

    @Test
    public void testMovePosition() {
        TestFastReader fr = new TestFastReader();

        // ----- Scenario 1: non‑newline character increments column only -----
        fr.line = 2;   // set an arbitrary starting line
        fr.col  = 3;   // set an arbitrary starting column
        fr.exposeMovePosition('x');   // not a newline
        assertEquals("Line should stay unchanged for non‑newline", 2, fr.getLine());
        assertEquals("Column should be incremented by one for non‑newline", 4, fr.getCol());

        // ----- Scenario 2: newline character increments line and resets column -----
        fr.line = 5;   // reset to a different line number
        fr.col  = 10;  // reset column
        fr.exposeMovePosition('\n');  // newline (0x0a)
        assertEquals("Line should be incremented for newline", 6, fr.getLine());
        assertEquals("Column should be reset to zero for newline", 0, fr.getCol());
    }
}
