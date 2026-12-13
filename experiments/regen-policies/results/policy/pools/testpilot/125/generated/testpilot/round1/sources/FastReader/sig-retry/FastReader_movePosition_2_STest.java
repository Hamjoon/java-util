package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.io.StringReader;

/**
 * Tests the protected {@code movePosition(char)} method of {@link FastReader}.
 * The test creates a {@code FastReader} instance, invokes {@code movePosition}
 * with various characters and verifies that the internal line, column and
 * position counters are updated as expected.
 */
public class FastReader_movePosition_2_STest {

    @Test
    public void testMovePosition() throws Exception {
        // Arrange – create a FastReader for a known string.
        // FastReader's public constructor expects a Reader, an initial line number,
        // and an initial column number.
        FastReader reader = new FastReader(new StringReader("a\nb"), 1, 0);

        // Use reflection to obtain the internal state fields.
        Field lineField = FastReader.class.getDeclaredField("line");
        Field columnField = FastReader.class.getDeclaredField("column");
        Field positionField = FastReader.class.getDeclaredField("position");
        lineField.setAccessible(true);
        columnField.setAccessible(true);
        positionField.setAccessible(true);

        // Helper to read the current state.
        java.util.function.Supplier<String> state = () -> {
            try {
                return "line=" + lineField.getInt(reader) +
                       ", column=" + columnField.getInt(reader) +
                       ", position=" + positionField.getInt(reader);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        };

        // Initial state (before any move)
        assertEquals("line=1, column=0, position=0", state.get());

        // Act – move over a normal character 'a'
        reader.movePosition('a');

        // Assert – after a regular character the line stays the same,
        // column increments, and position increments.
        assertEquals("line=1, column=1, position=1", state.get());

        // Act – move over a newline character '\n'
        reader.movePosition('\n');

        // Assert – newline should increment the line counter,
        // reset column to 0, and increment position.
        assertEquals("line=2, column=0, position=2", state.get());

        // Act – move over another regular character 'b'
        reader.movePosition('b');

        // Assert – line stays at 2, column increments, position increments.
        assertEquals("line=2, column=1, position=3", state.get());
    }
}
