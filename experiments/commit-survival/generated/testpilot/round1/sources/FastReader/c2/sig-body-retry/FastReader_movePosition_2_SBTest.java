package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Field;

/**
 * Tests the protected FastReader#movePosition(char) method.
 */
public class FastReader_movePosition_2_SBTest {

    /**
     * Subclass that exposes the protected members of FastReader for testing.
     */
    private static class TestFastReader extends FastReader {
        // Use the constructor that matches FastReader's signature (Reader, int, int).
        TestFastReader() {
            super(new StringReader(""), 0, 0);
        }

        // Expose the protected movePosition method.
        void callMovePosition(char ch) {
            super.movePosition(ch);
        }

        // Mutators to set the private line/col fields via reflection.
        void setLine(int line) {
            try {
                Field f = FastReader.class.getDeclaredField("line");
                f.setAccessible(true);
                f.setInt(this, line);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        void setCol(int col) {
            try {
                Field f = FastReader.class.getDeclaredField("col");
                f.setAccessible(true);
                f.setInt(this, col);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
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
