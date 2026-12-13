package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code movePosition(char)} method of {@link FastReader}.
 * The test verifies that a line‑feed character increments the line counter and
 * resets the column counter, while any other character only increments the column.
 */
public class FastReader_movePosition_2_SBTest {

    @Test
    public void testMovePosition() throws Exception {
        // FastReader requires a Reader plus initial line and column numbers.
        // Use 0 for both – they will be overwritten by the test setup anyway.
        FastReader reader = new FastReader(new StringReader(""), 0, 0);

        // Access the internal line/col fields (they are package‑protected or protected).
        Field lineField = FastReader.class.getDeclaredField("line");
        Field colField  = FastReader.class.getDeclaredField("col");
        lineField.setAccessible(true);
        colField.setAccessible(true);

        // Access the protected movePosition method.
        Method moveMethod = FastReader.class.getDeclaredMethod("movePosition", char.class);
        moveMethod.setAccessible(true);

        // --------------------------------------------------------------------
        // Scenario 1: newline character (0x0a) – line should increase, col reset.
        // --------------------------------------------------------------------
        lineField.setInt(reader, 5);   // start on line 5
        colField.setInt(reader, 10);   // start at column 10
        moveMethod.invoke(reader, '\n'); // invoke with newline

        assertEquals("Line should be incremented after newline", 6, lineField.getInt(reader));
        assertEquals("Column should be reset to 0 after newline", 0, colField.getInt(reader));

        // --------------------------------------------------------------------
        // Scenario 2: ordinary character – line unchanged, col incremented.
        // --------------------------------------------------------------------
        lineField.setInt(reader, 2);   // start on line 2
        colField.setInt(reader, 3);    // start at column 3
        moveMethod.invoke(reader, 'a'); // invoke with a non‑newline character

        assertEquals("Line should stay the same for non‑newline", 2, lineField.getInt(reader));
        assertEquals("Column should be incremented for non‑newline", 4, colField.getInt(reader));
    }
}
