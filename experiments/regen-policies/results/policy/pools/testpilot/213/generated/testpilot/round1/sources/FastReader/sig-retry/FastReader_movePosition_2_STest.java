package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;
import java.lang.reflect.Field;

/**
 * Tests the protected FastReader#movePosition(char) method.
 */
public class FastReader_movePosition_2_STest {

    /**
     * Subclass that exposes the protected movePosition method and allows us to read the internal
     * position field via reflection.
     */
    private static class TestFastReader extends FastReader {
        public TestFastReader(String source) {
            // FastReader expects a java.io.Reader, not a raw String.
            super(new StringReader(source));
        }

        /**
         * Calls the protected movePosition and returns the new position.
         *
         * @param ch the character to move to
         * @return the internal position after the move
         * @throws Exception if reflection fails
         */
        public int callMovePosition(char ch) throws Exception {
            // invoke the protected method
            super.movePosition(ch);
            // read the private 'position' field from FastReader
            Field posField = FastReader.class.getDeclaredField("position");
            posField.setAccessible(true);
            return (int) posField.get(this);
        }
    }

    @Test
    public void testMovePosition() throws Exception {
        // Initialise the reader with a known string.
        TestFastReader reader = new TestFastReader("abcde");

        // Move to the first character 'a' – position should be 0.
        int posA = reader.callMovePosition('a');
        assertEquals("Position after moving to 'a' should be 0", 0, posA);

        // Move to 'c' – position should now be 2.
        int posC = reader.callMovePosition('c');
        assertEquals("Position after moving to 'c' should be 2", 2, posC);

        // Move to the last character 'e' – position should be 4.
        int posE = reader.callMovePosition('e');
        assertEquals("Position after moving to 'e' should be 4", 4, posE);
    }
}
