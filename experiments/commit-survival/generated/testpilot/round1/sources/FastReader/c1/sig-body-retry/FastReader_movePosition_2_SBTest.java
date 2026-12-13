package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Field;

/**
 * Tests the protected FastReader#movePosition(char) method.
 * The test creates a concrete subclass that exposes the method and
 * verifies the line/column handling for newline and non‑newline characters.
 */
public class FastReader_movePosition_2_SBTest {

    /** Concrete subclass that makes the protected method public and provides reflective access to line/col. */
    private static class TestFastReader extends FastReader {

        /** Constructor matching FastReader's (Reader, int, int) signature. */
        public TestFastReader() {
            super(new StringReader(""), 1024, 0);   // buffer size 1024, initial line 0 (values are not important for this test)
        }

        /** Expose the protected movePosition method. */
        public void exposeMovePosition(char ch) {
            super.movePosition(ch);
        }

        /** Reflectively obtain the current line number. */
        public int getLine() {
            return (int) getField("line");
        }

        /** Reflectively obtain the current column number. */
        public int getCol() {
            return (int) getField("col");
        }

        /** Reflectively set the line number. */
        public void setLine(int line) {
            setField("line", line);
        }

        /** Reflectively set the column number. */
        public void setCol(int col) {
            setField("col", col);
        }

        /** Helper to read a private int field via reflection. */
        private Object getField(String name) {
            try {
                Field f = FastReader.class.getDeclaredField(name);
                f.setAccessible(true);
                return f.getInt(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** Helper to write a private int field via reflection. */
        private void setField(String name, int value) {
            try {
                Field f = FastReader.class.getDeclaredField(name);
                f.setAccessible(true);
                f.setInt(this, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testMovePosition() {
        TestFastReader fr = new TestFastReader();

        // ----- Scenario 1: non‑newline character increments column only -----
        fr.setLine(2);   // arbitrary starting line
        fr.setCol(3);    // arbitrary starting column
        fr.exposeMovePosition('x');   // not a newline
        assertEquals("Line should stay unchanged for non‑newline", 2, fr.getLine());
        assertEquals("Column should be incremented by one for non‑newline", 4, fr.getCol());

        // ----- Scenario 2: newline character increments line and resets column -----
        fr.setLine(5);   // reset to a different line number
        fr.setCol(10);   // reset column
        fr.exposeMovePosition('\n');  // newline (0x0a)
        assertEquals("Line should be incremented for newline", 6, fr.getLine());
        assertEquals("Column should be reset to zero for newline", 0, fr.getCol());
    }
}
