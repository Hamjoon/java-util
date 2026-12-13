package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastReader_movePosition_2_SBTest {

    /**
     * Subclass that exposes the protected movePosition method and the
     * protected line/col fields for testing purposes.
     */
    private static class TestFastReader extends FastReader {
        // Use the default constructor of FastReader (assumed to exist)
        public TestFastReader() {
            super();
        }

        /** Calls the protected movePosition method. */
        public void callMovePosition(char ch) {
            movePosition(ch);
        }

        /** Accessors for the protected line/col fields. */
        public int getLine() {
            return line;
        }

        public int getCol() {
            return col;
        }

        /** Mutators to set an initial state before each test. */
        public void setLine(int line) {
            this.line = line;
        }

        public void setCol(int col) {
            this.col = col;
        }
    }

    @Test
    public void testMovePosition() {
        TestFastReader reader = new TestFastReader();

        // Scenario 1: non‑newline character should increment column only.
        reader.setLine(5);
        reader.setCol(10);
        reader.callMovePosition('a'); // any character other than '\n'
        assertEquals("Line should remain unchanged for non‑newline", 5, reader.getLine());
        assertEquals("Column should be incremented by one for non‑newline", 11, reader.getCol());

        // Scenario 2: newline character (0x0a) should increment line and reset column.
        reader.setLine(5);
        reader.setCol(10);
        reader.callMovePosition('\n'); // newline character (0x0a)
        assertEquals("Line should be incremented for newline", 6, reader.getLine());
        assertEquals("Column should be reset to zero for newline", 0, reader.getCol());
    }
}
