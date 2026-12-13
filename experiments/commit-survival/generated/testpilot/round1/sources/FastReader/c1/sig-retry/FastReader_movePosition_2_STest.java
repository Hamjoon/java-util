package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;

public class FastReader_movePosition_2_STest {

    @Test
    public void testMovePosition() throws Exception {
        // Create a FastReader instance (via a test‑specific subclass) with an empty source.
        TestableFastReader reader = new TestableFastReader("");

        // Capture the initial internal state.
        int initLine   = (int) getField(reader, "line");
        int initColumn = (int) getField(reader, "column");
        int initPos    = (int) getField(reader, "position");

        // 1) Normal character – position and column should advance, line unchanged.
        reader.callMovePosition('a');
        assertEquals(initPos + 1,   getField(reader, "position"));
        assertEquals(initLine,      getField(reader, "line"));
        assertEquals(initColumn + 1, getField(reader, "column"));

        // Capture state just before feeding a newline.
        int lineBefore   = (int) getField(reader, "line");
        int columnBefore = (int) getField(reader, "column");
        int posBefore    = (int) getField(reader, "position");

        // 2) New‑line character – position advances, line increments, column resets to 0.
        reader.callMovePosition('\n');
        assertEquals(posBefore + 1, getField(reader, "position"));
        assertEquals(lineBefore + 1, getField(reader, "line"));
        assertEquals(0,               getField(reader, "column"));
    }

    // Helper to read private/protected fields of FastReader via reflection.
    private static Object getField(Object instance, String fieldName) throws Exception {
        java.lang.reflect.Field f = FastReader.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(instance);
    }

    // Subclass that makes the protected movePosition method visible for testing.
    static class TestableFastReader extends FastReader {
        public TestableFastReader(String source) {
            super(new StringReader(source), 0, 0);
        }

        public void callMovePosition(char ch) {
            super.movePosition(ch);
        }
    }
}
