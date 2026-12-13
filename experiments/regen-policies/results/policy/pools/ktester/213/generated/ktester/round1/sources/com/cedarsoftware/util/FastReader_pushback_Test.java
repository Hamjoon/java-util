package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Closeable;
import java.io.Reader;
import java.io.StringReader;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class FastReader_pushback_Test implements Closeable {

    private FastReader fastReader;

    // They are not used by the actual tests, so they can remain uninitialized.
    private Reader in;

    private char[] pushbackBuffer;

    private int pushbackPosition;

    private int line = 1;

    private int col = 0;

    @BeforeEach
    void setupBeforeEach() {
        // Use a modest buffer size; the default push‑back size (16) is sufficient
        // for the normal push‑back tests.
        fastReader = new FastReader(new StringReader("a\nb"));
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (fastReader != null) {
            fastReader.close();
        }
    }

    /**
     * Sets a private field via reflection.
     */
    private static void setPrivateField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves a private field via reflection.
     */
    private static Object getPrivateField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(Arguments.of('x', 0, "overflow"), Arguments.of('\n', 3, "normal"), Arguments.of('a', 4, "normal"));
    }

    /**
     * Reads characters into a portion of an array.
     */
    public int read(char[] cbuf, int off, int len) throws IOException {
        int ch;
        if (pushbackPosition < (pushbackBuffer == null ? 0 : pushbackBuffer.length)) {
            // There is a character in the push‑back buffer.
            ch = pushbackBuffer[pushbackPosition];
            pushbackPosition++;
        } else {
            ch = in.read();
        }
        if (ch != -1) {
            movePosition((char) ch);
        }
        return ch;
    }

    /**
     * Updates line/column counters after a character has been read.
     */
    protected void movePosition(char c) {
        if (c == '\n') {
            line++;
            col = 0;
        } else {
            col++;
        }
    }

    /**
     * Pushes a character back onto the stream.
     *
     * @param ch the character to push back
     * @throws IOException if the push‑back buffer is full
     */
    public void pushback(char ch) throws IOException {
        if (pushbackPosition == 0) {
            throw new IOException("Pushback buffer overflow");
        }
        // Store the character.
        pushbackPosition--;
        pushbackBuffer[pushbackPosition] = ch;
        // Adjust line/column counters.
        if (ch == '\n') {
            line--;
            if (line > 0) {
                col--;
            }
        } else {
            col--;
            if (line == col + 1) {
                line--;
            }
        }
    }

    /**
     * Returns the current line number (starting at 1).
     */
    public int getLine() {
        return line;
    }

    /**
     * Returns the current column number (starting at 0).
     */
    public int getCol() {
        return col;
    }

    @Test
    void testPushbackSingleChar() throws IOException {
        // Read the first character.
        int first = fastReader.read();
        assertEquals('a', first, "First read should return 'a'");
        // Push it back.
        fastReader.pushback((char) first);
        // Reading again must yield the same character.
        int second = fastReader.read();
        assertEquals('a', second, "After pushback, read should return the same character");
    }

    @Test
    void testPushbackUpdatesLineAndColumn() throws IOException {
        // Read characters up to a newline.
        // reads 'a'
        fastReader.read();
        // reads '\n' – line should now be 2
        fastReader.read();
        int lineAfterNewline = fastReader.getLine();
        int colAfterNewline = fastReader.getCol();
        // Push back the newline.
        fastReader.pushback('\n');
        // After pushback the line must have been decremented by one
        // and the column must have moved back one position.
        assertEquals(lineAfterNewline - 1, fastReader.getLine(), "Line number should decrement after pushing back a newline");
        assertEquals(colAfterNewline - 1, fastReader.getCol(), "Column number should decrement after pushing back any character");
    }

    @Test
    void testPushbackBufferOverflow() throws IOException {
        // Create a reader with a push‑back buffer of size 1.
        FastReader smallPushbackReader = new FastReader(new StringReader("xy"), 16, 1);
        try {
            // Read a character and push it back – this uses the sole slot.
            int ch = smallPushbackReader.read();
            smallPushbackReader.pushback((char) ch);
            // Attempting a second pushback must overflow the buffer.
            IOException ex = assertThrows(IOException.class, () -> smallPushbackReader.pushback('z'), "Pushing back more characters than the buffer size should throw IOException");
            assertTrue(ex.getMessage().contains("Pushback buffer overflow"), "Exception message should indicate buffer overflow");
        } finally {
            smallPushbackReader.close();
        }
    }

    @ParameterizedTest(name = "{index}: pushback({0}) → {2}")
    @MethodSource("branchCoverageProvider")
    void testPushbackBranchCoverage(char ch, int initialPushbackPos, String expectedOutcome) throws Exception {
        // Create a FastReader with a push‑back buffer of size 5 (arbitrary > needed)
        FastReader reader = new FastReader(new StringReader("xyz"), 16, 5);
        // Force the internal pushbackPosition to the desired start value.
        setPrivateField(reader, "pushbackPosition", initialPushbackPos);
        // Capture current line/col for later verification.
        int lineBefore = (int) getPrivateField(reader, "line");
        int colBefore = (int) getPrivateField(reader, "col");
        if ("overflow".equals(expectedOutcome)) {
            IOException ex = assertThrows(IOException.class, () -> reader.pushback(ch), "Expected overflow when pushbackPosition == 0");
            assertTrue(ex.getMessage().contains("Pushback buffer overflow"));
            return;
        }
        // Normal push‑back – should not throw.
        assertDoesNotThrow(() -> reader.pushback(ch));
        // Verify pushbackPosition decreased by one.
        int newPos = (int) getPrivateField(reader, "pushbackPosition");
        assertEquals(initialPushbackPos - 1, newPos, "pushbackPosition should be decremented by 1");
        // Verify the character was stored at the new position.
        char[] buffer = (char[]) getPrivateField(reader, "pushbackBuffer");
        assertEquals(ch, buffer[newPos], "Character should be stored at the new pushback position");
        // Verify line/col adjustments.
        int lineAfter = (int) getPrivateField(reader, "line");
        int colAfter = (int) getPrivateField(reader, "col");
        if (ch == '\n') {
            assertEquals(lineBefore - 1, lineAfter, "Line should decrement on newline pushback");
            assertEquals(colBefore, colAfter, "Column should stay unchanged on newline pushback");
        } else {
            assertEquals(lineBefore, lineAfter, "Line should stay unchanged on non‑newline pushback");
            assertEquals(colBefore - 1, colAfter, "Column should decrement on non‑newline pushback");
        }
    }

    @Test
    void testSequentialPushes_NonNewlineThenNewline() throws Exception {
        FastReader reader = new FastReader(new StringReader("dummy"), 16, 5);
        // Start with pushbackPosition = 5 (full buffer)
        setPrivateField(reader, "pushbackPosition", 5);
        setPrivateField(reader, "line", 10);
        setPrivateField(reader, "col", 20);
        // First push – non‑newline 'b'
        reader.pushback('b');
        int posAfterFirst = (int) getPrivateField(reader, "pushbackPosition");
        assertEquals(4, posAfterFirst);
        char[] buf = (char[]) getPrivateField(reader, "pushbackBuffer");
        assertEquals('b', buf[4]);
        assertEquals(10, (int) getPrivateField(reader, "line"));
        assertEquals(19, (int) getPrivateField(reader, "col"));
        // Second push – newline '\n'
        reader.pushback('\n');
        int posAfterSecond = (int) getPrivateField(reader, "pushbackPosition");
        assertEquals(3, posAfterSecond);
        assertEquals('\n', buf[3]);
        assertEquals(9, (int) getPrivateField(reader, "line"));
        // column unchanged from after first push
        assertEquals(19, (int) getPrivateField(reader, "col"));
    }

    @Test
    void testSequentialPushes_NewlineThenChar() throws Exception {
        FastReader reader = new FastReader(new StringReader("dummy"), 16, 5);
        setPrivateField(reader, "pushbackPosition", 5);
        setPrivateField(reader, "line", 3);
        setPrivateField(reader, "col", 7);
        // First push – newline
        reader.pushback('\n');
        int pos1 = (int) getPrivateField(reader, "pushbackPosition");
        assertEquals(4, pos1);
        char[] buf = (char[]) getPrivateField(reader, "pushbackBuffer");
        assertEquals('\n', buf[4]);
        assertEquals(2, (int) getPrivateField(reader, "line"));
        assertEquals(7, (int) getPrivateField(reader, "col"));
        // Second push – regular character 'c'
        reader.pushback('c');
        int pos2 = (int) getPrivateField(reader, "pushbackPosition");
        assertEquals(3, pos2);
        assertEquals('c', buf[3]);
        // unchanged
        assertEquals(2, (int) getPrivateField(reader, "line"));
        assertEquals(6, (int) getPrivateField(reader, "col"));
    }

    @Test
    void testSingleSlotPushSucceeds() throws Exception {
        FastReader reader = new FastReader(new StringReader("xy"), 16, 1);
        // pushbackPosition starts at 1 (one free slot)
        setPrivateField(reader, "pushbackPosition", 1);
        setPrivateField(reader, "line", 5);
        setPrivateField(reader, "col", 5);
        // Successful push
        reader.pushback('x');
        assertEquals(0, (int) getPrivateField(reader, "pushbackPosition"));
        char[] buf = (char[]) getPrivateField(reader, "pushbackBuffer");
        assertEquals('x', buf[0]);
        // newline not involved
        assertEquals(4, (int) getPrivateField(reader, "line"));
        assertEquals(4, (int) getPrivateField(reader, "col"));
    }

    @Test
    void testOverflowAfterSingleSuccessfulPush() throws Exception {
        FastReader reader = new FastReader(new StringReader("xy"), 16, 1);
        setPrivateField(reader, "pushbackPosition", 1);
        // First push succeeds
        reader.pushback('y');
        assertEquals(0, (int) getPrivateField(reader, "pushbackPosition"));
        // Second push must overflow
        IOException ex = assertThrows(IOException.class, () -> reader.pushback('z'), "Second push should overflow the buffer");
        assertTrue(ex.getMessage().contains("Pushback buffer overflow"));
    }

    @Test
    void testPushbackCarriageReturnIsTreatedAsNonNewline() throws Exception {
        FastReader reader = new FastReader(new StringReader("abc"), 16, 5);
        setPrivateField(reader, "pushbackPosition", 5);
        setPrivateField(reader, "line", 2);
        setPrivateField(reader, "col", 3);
        // 0x0d
        reader.pushback('\r');
        int pos = (int) getPrivateField(reader, "pushbackPosition");
        assertEquals(4, pos);
        char[] buf = (char[]) getPrivateField(reader, "pushbackBuffer");
        assertEquals('\r', buf[4]);
        // unchanged
        assertEquals(2, (int) getPrivateField(reader, "line"));
        // decremented
        assertEquals(2, (int) getPrivateField(reader, "col"));
    }

    @Test
    void testPushbackNullCharacter() throws Exception {
        FastReader reader = new FastReader(new StringReader("abc"), 16, 5);
        setPrivateField(reader, "pushbackPosition", 5);
        setPrivateField(reader, "line", 4);
        setPrivateField(reader, "col", 1);
        reader.pushback('\0');
        int pos = (int) getPrivateField(reader, "pushbackPosition");
        assertEquals(4, pos);
        char[] buf = (char[]) getPrivateField(reader, "pushbackBuffer");
        assertEquals('\0', buf[4]);
        // unchanged
        assertEquals(4, (int) getPrivateField(reader, "line"));
        // decremented
        assertEquals(0, (int) getPrivateField(reader, "col"));
    }

    @Test
    void testPushbackNewlineWhenLineIsOne() throws Exception {
        FastReader reader = new FastReader(new StringReader("abc"), 16, 5);
        setPrivateField(reader, "pushbackPosition", 5);
        setPrivateField(reader, "line", 1);
        setPrivateField(reader, "col", 10);
        reader.pushback('\n');
        int pos = (int) getPrivateField(reader, "pushbackPosition");
        assertEquals(4, pos);
        char[] buf = (char[]) getPrivateField(reader, "pushbackBuffer");
        assertEquals('\n', buf[4]);
        // decremented to 0
        assertEquals(0, (int) getPrivateField(reader, "line"));
        // unchanged
        assertEquals(10, (int) getPrivateField(reader, "col"));
    }

    @Test
    void testColumnUnderflowWhenZero() throws Exception {
        FastReader reader = new FastReader(new StringReader("abc"), 16, 5);
        setPrivateField(reader, "pushbackPosition", 5);
        setPrivateField(reader, "col", 0);
        setPrivateField(reader, "line", 7);
        reader.pushback('d');
        int pos = (int) getPrivateField(reader, "pushbackPosition");
        assertEquals(4, pos);
        char[] buf = (char[]) getPrivateField(reader, "pushbackBuffer");
        assertEquals('d', buf[4]);
        // underflow allowed
        assertEquals(-1, (int) getPrivateField(reader, "col"));
        // unchanged
        assertEquals(7, (int) getPrivateField(reader, "line"));
    }

    /**
     * Reads a single character, honouring any previously pushed‑back characters.
     */
//     @Override
//     public int read() throws IOException {
//         int ch;
//         if (pushbackPosition < (pushbackBuffer == null ? 0 : pushbackBuffer.length)) {
//             // There is a character in the push‑back buffer.
//             ch = pushbackBuffer[pushbackPosition];
//             pushbackPosition++;
//         } else {
//             ch = in.read();
//         }
//         if (ch != -1) {
//             movePosition((char) ch);
//         }
//         return ch;
//     }

    /**
     * Closes the underlying reader.
     */
    @Override
    public void close() throws IOException {
        if (in != null) {
            in.close();
        }
    }
}