package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;
import java.lang.reflect.Field;

/**
 * Test for {@link FastReader#movePosition(char)}.
 * <p>
 * The original test assumed that {@code FastReader} had a no‑arg constructor
 * and that the {@code line} and {@code col} fields were protected. In the
 * current version those fields are private and the only constructors require
 * a {@link java.io.Reader}. This test uses reflection to read/write the
 * private fields and supplies a dummy {@code StringReader} to the superclass
 * constructor.
 */
public class FastReader_movePosition_2_SBTest {

    /**
     * Subclass that exposes the protected {@code movePosition} method and
     * provides reflective access to the private {@code line} and {@code col}
     * fields.
     */
    private static class TestFastReader extends FastReader {
        private static final Field lineField;
        private static final Field colField;

        static {
            try {
                lineField = FastReader.class.getDeclaredField("line");
                lineField.setAccessible(true);
                colField = FastReader.class.getDeclaredField("col");
                colField.setAccessible(true);
            } catch (NoSuchFieldException e) {
                throw new ExceptionInInitializerError(e);
            }
        }

        /** Calls the protected {@code movePosition} method. */
        public void callMovePosition(char ch) {
            movePosition(ch);
        }

        /** Reflectively reads the {@code line} field. */
        public int getLine() {
            try {
                return (int) lineField.get(this);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

        /** Reflectively reads the {@code col} field. */
        public int getCol() {
            try {
                return (int) colField.get(this);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

        /** Reflectively writes the {@code line} field. */
        public void setLine(int line) {
            try {
                lineField.set(this, line);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

        /** Reflectively writes the {@code col} field. */
        public void setCol(int col) {
            try {
                colField.set(this, col);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

        /** Constructs a {@code TestFastReader} with a dummy {@link StringReader}. */
        public TestFastReader() {
            super(new StringReader(""));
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
