package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FastReader_pushback_Test {

    private static final int BUFFER_SIZE = 16;

    private static final int PUSHBACK_BUFFER_SIZE = 4;

    private Reader sourceReader;

    private FastReader fastReader;

    private static class ArgumentsHolder {

        final char ch;

        final boolean isNewline;

        final String description;

        ArgumentsHolder(char ch, boolean isNewline, String description) {
            this.ch = ch;
            this.isNewline = isNewline;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Simple source containing a newline and a regular character
        sourceReader = new StringReader("\na");
        fastReader = new FastReader(sourceReader, BUFFER_SIZE, PUSHBACK_BUFFER_SIZE);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (fastReader != null) {
            fastReader.close();
        }
    }

    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static int getIntField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getInt(target);
    }

    private static char[] getCharArrayField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (char[]) f.get(target);
    }

    private static Stream<ArgumentsHolder> normalCasesProvider() {
        return Stream.of(new ArgumentsHolder('\n', true, "newline"), new ArgumentsHolder('a', false, "regular character"));
    }

    @Test
    void pushbackDecrementsLineWhenNewlineIsPushedBack() throws IOException {
        // Read the newline character – this should advance the line counter
        int ch = fastReader.read();
        assertEquals('\n', ch);
        assertEquals(2, fastReader.getLine(), "Line should have been incremented after reading '\\n'");
        // Push the newline back – line should be decremented
        fastReader.pushback((char) ch);
        assertEquals(1, fastReader.getLine(), "Line should be decremented after pushback of '\\n'");
    }

    @Test
    void pushbackDecrementsColumnWhenRegularCharIsPushedBack() throws IOException {
        // Read the first character (newline) to move to line 2, column 0
        // consumes '\n'
        fastReader.read();
        // Read the next character 'a' – this should increase column
        int ch = fastReader.read();
        assertEquals('a', ch);
        assertEquals(1, fastReader.getCol(), "Column should be 1 after reading a non‑newline character");
        // Push the character back – column should be decremented
        fastReader.pushback((char) ch);
        assertEquals(0, fastReader.getCol(), "Column should be decremented after pushback of a regular char");
    }

    @Test
    void pushbackOverflowThrowsIOException() throws IOException {
        // Create a FastReader with a tiny pushback buffer (size 1)
        FastReader tinyPushbackReader = new FastReader(new StringReader("x"), BUFFER_SIZE, 1);
        try {
            // First pushback succeeds (buffer has one slot)
            tinyPushbackReader.pushback('x');
            // Second pushback should overflow and throw IOException
            IOException ex = assertThrows(IOException.class, () -> tinyPushbackReader.pushback('y'), "Expected IOException due to pushback buffer overflow");
            assertTrue(ex.getMessage().contains("Pushback buffer overflow"));
        } finally {
            tinyPushbackReader.close();
        }
    }

    @ParameterizedTest(name = "pushbackNormal_{2}")
    @MethodSource("normalCasesProvider")
    void pushbackNormalCases(ArgumentsHolder args) throws Exception {
        // Ensure buffer has space (default pushbackPosition == PUSHBACK_BUFFER_SIZE)
        // Perform pushback
        fastReader.pushback(args.ch);
        // Verify internal state via reflection
        int pos = getIntField(fastReader, "pushbackPosition");
        assertEquals(PUSHBACK_BUFFER_SIZE - 1, pos, "pushbackPosition should be decreased by 1 after pushback");
        char[] buf = getCharArrayField(fastReader, "pushbackBuffer");
        assertEquals(args.ch, buf[pos], "Buffer should contain the pushed back character at new position");
        if (args.isNewline) {
            assertEquals(0, fastReader.getLine(), "Line should be decremented when a newline is pushed back");
        } else {
            assertEquals(-1, fastReader.getCol(), "Column should be decremented when a non‑newline is pushed back");
        }
    }

    @Test
    void pushbackEdgePositionNewline() throws Exception {
        // Set pushbackPosition to 1 (one free slot)
        setField(fastReader, "pushbackPosition", 1);
        // Ensure line starts at 1
        setField(fastReader, "line", 1);
        setField(fastReader, "col", 0);
        fastReader.pushback('\n');
        assertEquals(0, getIntField(fastReader, "pushbackPosition"));
        assertEquals('\n', getCharArrayField(fastReader, "pushbackBuffer")[0]);
        assertEquals(0, fastReader.getLine(), "Line should decrement from 1 to 0");
        assertEquals(0, fastReader.getCol(), "Column should remain unchanged");
    }

    @Test
    void pushbackEdgePositionRegularChar() throws Exception {
        setField(fastReader, "pushbackPosition", 1);
        setField(fastReader, "line", 5);
        setField(fastReader, "col", 0);
        fastReader.pushback('b');
        assertEquals(0, getIntField(fastReader, "pushbackPosition"));
        assertEquals('b', getCharArrayField(fastReader, "pushbackBuffer")[0]);
        assertEquals(5, fastReader.getLine(), "Line should remain unchanged");
        assertEquals(-1, fastReader.getCol(), "Column should decrement from 0 to -1");
    }

    @Test
    void pushbackMultipleCharactersUntilFull() throws Exception {
        // Buffer size 3 for this test
        FastReader fr = new FastReader(new StringReader("xyz"), BUFFER_SIZE, 3);
        try {
            // First pushback
            fr.pushback('1');
            assertEquals(2, getIntField(fr, "pushbackPosition"));
            assertEquals('1', getCharArrayField(fr, "pushbackBuffer")[2]);
            // Second pushback
            fr.pushback('2');
            assertEquals(1, getIntField(fr, "pushbackPosition"));
            assertEquals('2', getCharArrayField(fr, "pushbackBuffer")[1]);
            // Third pushback (newline)
            fr.pushback('\n');
            assertEquals(0, getIntField(fr, "pushbackPosition"));
            assertEquals('\n', getCharArrayField(fr, "pushbackBuffer")[0]);
            assertEquals(0, fr.getLine(), "Line should be decremented after newline pushback");
            // Fourth pushback should overflow
            IOException ex = assertThrows(IOException.class, () -> fr.pushback('X'), "Expected overflow IOException after buffer is full");
            assertTrue(ex.getMessage().contains("Pushback buffer overflow"));
        } finally {
            fr.close();
        }
    }

    @Test
    void pushbackWithHighInitialLine() throws Exception {
        setField(fastReader, "line", 10);
        setField(fastReader, "col", 3);
        setField(fastReader, "pushbackPosition", PUSHBACK_BUFFER_SIZE);
        fastReader.pushback('\n');
        assertEquals(9, fastReader.getLine(), "Line should decrement from 10 to 9");
        assertEquals(3, fastReader.getCol(), "Column should remain unchanged");
        assertEquals(PUSHBACK_BUFFER_SIZE - 1, getIntField(fastReader, "pushbackPosition"));
    }

    @Test
    void pushbackWithPositiveColumn() throws Exception {
        setField(fastReader, "line", 2);
        setField(fastReader, "col", 5);
        setField(fastReader, "pushbackPosition", PUSHBACK_BUFFER_SIZE);
        fastReader.pushback('c');
        assertEquals(2, fastReader.getLine(), "Line should remain unchanged");
        assertEquals(4, fastReader.getCol(), "Column should decrement from 5 to 4");
        assertEquals(PUSHBACK_BUFFER_SIZE - 1, getIntField(fastReader, "pushbackPosition"));
    }

    @Test
    void pushbackWhenBufferIsNullThrowsNPE() throws Exception {
        setField(fastReader, "pushbackBuffer", null);
        // any non‑zero value
        setField(fastReader, "pushbackPosition", 2);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> fastReader.pushback('a'), "Expected NPE when pushbackBuffer is null");
        assertNotNull(npe);
    }

    @Test
    void pushbackNewlineWhenBufferIsNullThrowsNPE() throws Exception {
        setField(fastReader, "pushbackBuffer", null);
        setField(fastReader, "pushbackPosition", 2);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> fastReader.pushback('\n'), "Expected NPE when pushbackBuffer is null");
        assertNotNull(npe);
    }

    @Test
    void pushbackWithNegativePositionThrowsAIOOBE() throws Exception {
        setField(fastReader, "pushbackPosition", -1);
        // Ensure buffer is non‑null to avoid NPE first
        setField(fastReader, "pushbackBuffer", new char[PUSHBACK_BUFFER_SIZE]);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> fastReader.pushback('b'), "Negative pushbackPosition should cause AIOOBE");
    }

    @Test
    void pushbackBeyondCapacityThrowsAIOOBE() throws Exception {
        // Set position to length+1 (i.e., 5 for buffer size 4)
        setField(fastReader, "pushbackPosition", PUSHBACK_BUFFER_SIZE + 1);
        // Ensure buffer exists
        setField(fastReader, "pushbackBuffer", new char[PUSHBACK_BUFFER_SIZE]);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> fastReader.pushback('x'), "pushbackPosition beyond buffer length should cause AIOOBE");
    }
}
