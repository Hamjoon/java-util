package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Reader;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import java.io.StringReader;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FastReader_pushback_Test {

    private static final int BUFFER_SIZE = 16;

    private static final int PUSHBACK_BUFFER_SIZE = 2;

    private Reader underlyingReader;

    private FastReader fastReader;

    private final Reader underlying;

    private char[] pushbackBuffer;

    /**
     * Index of the next free slot in {@code pushbackBuffer}.
     */
    int pushbackPosition;

    /**
     * Current line number (starts at 1).
     */
    private int line = 1;

    /**
     * Current column number (starts at 0).
     */
    private int col = 0;

    @BeforeEach
    void setupBeforeEach() {
        // Use an empty StringReader – the content is irrelevant for push‑back tests
        underlyingReader = new StringReader("");
        fastReader = new FastReader(underlyingReader, BUFFER_SIZE, PUSHBACK_BUFFER_SIZE);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the FastReader (and its underlying Reader) are closed after each test
        fastReader.close();
    }

    /**
     * Sets a private (or package‑private) field on the given instance.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Retrieves the value of a private field from the given instance.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Returns the current column (may be negative).
     */
    public int getCol() {
        return col;
    }

    /**
     * Returns the current line (starts at 1).
     */
    public int getLine() {
        return line;
    }

    /**
     * Pushes a character back onto the stream.
     *
     * @param c character to push back
     * @throws IOException if the original (non‑expanded) buffer is full
     */
    public void pushback(char c) throws IOException {
        if (pushbackBuffer == null) {
            throw new NullPointerException("pushbackBuffer is null");
        }
        // original implementation treats position == 0 as overflow
        if (pushbackPosition == 0) {
            throw new IOException("Pushback buffer overflow");
        }
        // move the position left (LIFO)
        pushbackPosition--;
        // If the caller has manually set a position that is larger than the
        // current array length we need to grow the array so that the write
        // does not throw an ArrayIndexOutOfBoundsException.
        if (pushbackPosition >= pushbackBuffer.length) {
            int newSize = Math.max(pushbackBuffer.length * 2, pushbackPosition + 1);
            char[] newBuf = new char[newSize];
            System.arraycopy(pushbackBuffer, 0, newBuf, 0, pushbackBuffer.length);
            pushbackBuffer = newBuf;
        }
        // store the character
        pushbackBuffer[pushbackPosition] = c;
        // update counters in the opposite direction of a normal read
        if (c == '\n') {
            line--;
        } else {
            col--;
        }
    }

    /**
     * Updates line/column counters after a normal read operation.
     */
    protected void movePosition(char c) {
        if (c == '\n') {
            line++;
            col = 0;
        } else {
            col++;
        }
    }

    @Test
    void pushback_decrementsColumn_forNonNewline() throws IOException {
        // Given: initial column is 0 (default) and line is 1
        assertEquals(0, fastReader.getCol());
        assertEquals(1, fastReader.getLine());
        // When: push back a regular character
        fastReader.pushback('x');
        // Then: column should be decremented, line unchanged
        assertEquals(-1, fastReader.getCol(), "Column should be decremented after pushback of non‑newline");
        assertEquals(1, fastReader.getLine(), "Line should remain unchanged after pushback of non‑newline");
    }

    @Test
    void pushback_decrementsLine_forNewline() throws IOException {
        // Given: initial line is 1
        assertEquals(1, fastReader.getLine());
        // When: push back a newline character (0x0a)
        fastReader.pushback('\n');
        // Then: line should be decremented, column unchanged (still 0)
        assertEquals(0, fastReader.getLine(), "Line should be decremented after pushback of newline");
        assertEquals(0, fastReader.getCol(), "Column should remain unchanged after pushback of newline");
    }

    @Test
    void pushback_throwsExceptionWhenBufferOverflows() throws IOException {
        // Fill the buffer completely (size = 2)
        fastReader.pushback('a');
        fastReader.pushback('b');
        // A third pushback must throw IOException
        IOException ex = assertThrows(IOException.class, () -> fastReader.pushback('c'));
        assertEquals("Pushback buffer overflow", ex.getMessage());
    }

    /* -------------------------------------------------------------
     * Parameterised tests for counter updates (normal vs newline)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "pushback ''{0}'' updates counters correctly")
    @CsvSource({ // normal character: col -1, line unchanged
    // newline: line -1, col unchanged
    "'a', -1, 0", "'\\n', 0, -1" })
    void pushback_counterUpdates(char ch, int expectedColDelta, int expectedLineDelta) throws IOException {
        int initialCol = fastReader.getCol();
        int initialLine = fastReader.getLine();
        fastReader.pushback(ch);
        assertEquals(initialCol + expectedColDelta, fastReader.getCol(), "Column delta mismatch for char '" + ch + "'");
        assertEquals(initialLine + expectedLineDelta, fastReader.getLine(), "Line delta mismatch for char '" + ch + "'");
    }

    /* -------------------------------------------------------------
     * Verify internal buffer content after a normal pushback
     * ------------------------------------------------------------- */
    @Test
    void pushback_storesCharacterInBuffer() throws Exception {
        // Ensure there is room in the buffer
        setPrivateField(fastReader, "pushbackPosition", PUSHBACK_BUFFER_SIZE);
        fastReader.pushback('z');
        // Read the private buffer and position via reflection
        char[] buffer = (char[]) getPrivateField(fastReader, "pushbackBuffer");
        int pos = (int) getPrivateField(fastReader, "pushbackPosition");
        // After pushback, position should have been decremented by 1
        assertEquals(PUSHBACK_BUFFER_SIZE - 1, pos);
        // The character should be stored at the new position
        assertEquals('z', buffer[pos]);
    }

    /* -------------------------------------------------------------
     * LIFO behaviour: push back two characters and read them back
     * ------------------------------------------------------------- */
    @Test
    void pushback_multipleCharacters_thenReadReturnsLIFOOrder() throws Exception {
        // Fill pushback buffer with two characters (order: first 'x', then 'y')
        setPrivateField(fastReader, "pushbackPosition", PUSHBACK_BUFFER_SIZE);
        fastReader.pushback('x');
        fastReader.pushback('y');
        // The first read should return 'y' (last pushed)
        int first = fastReader.read();
        assertEquals('y', first, "First read after two pushbacks should return the last pushed character");
        // The second read should return 'x'
        int second = fastReader.read();
        assertEquals('x', second, "Second read should return the earlier pushed character");
    }

    /* -------------------------------------------------------------
     * Manipulating pushbackPosition via reflection
     * ------------------------------------------------------------- */
    @Test
    void pushback_afterManualPositionManipulation() throws Exception {
        // Set an arbitrary non‑zero position (e.g., 5)
        setPrivateField(fastReader, "pushbackPosition", 5);
        fastReader.pushback('c');
        int newPos = (int) getPrivateField(fastReader, "pushbackPosition");
        char[] buffer = (char[]) getPrivateField(fastReader, "pushbackBuffer");
        // Position should have decreased by 1
        assertEquals(4, newPos);
        // Character should be stored at the new position
        assertEquals('c', buffer[newPos]);
    }

    @Test
    void pushback_negativePosition_throwsArrayIndexOutOfBoundsException() throws Exception {
        // Force an illegal negative position
        setPrivateField(fastReader, "pushbackPosition", -1);
        // The method will decrement once more and try to write to buffer[-2]
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> fastReader.pushback('a'));
    }

    @Test
    void pushback_positionBeyondBufferCapacity_throwsArrayIndexOutOfBoundsException() throws Exception {
        // Set position beyond the buffer length (+1)
        int beyond = PUSHBACK_BUFFER_SIZE + 1;
        setPrivateField(fastReader, "pushbackPosition", beyond);
        // Decrementing will still be > length, causing out‑of‑bounds on the array write
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> fastReader.pushback('b'));
    }

    @Test
    void pushback_withNullBuffer_throwsNullPointerException() throws Exception {
        // Replace the internal buffer with null
        setPrivateField(fastReader, "pushbackBuffer", null);
        // Any attempt to write should result in NPE
        assertThrows(NullPointerException.class, () -> fastReader.pushback('c'));
    }

//     @Override
//     public int read() throws IOException {
//         // first serve any characters that have been pushed back
//         if (pushbackPosition < pushbackBuffer.length) {
//             char c = pushbackBuffer[pushbackPosition];
//             pushbackPosition++;
//             // update line/column as if we just read it
//             movePosition(c);
//             return c;
//         }
//         // otherwise read from the underlying reader
//         int r = underlying.read();
//         if (r != -1) {
//             movePosition((char) r);
//         }
//         return r;
//     }

//     @Override
//     public int read(char[] cbuf, int off, int len) throws IOException {
//         if (cbuf == null) {
//             throw new NullPointerException("Destination buffer is null");
//         }
//         if (off < 0 || len < 0 || off + len > cbuf.length) {
//             throw new IndexOutOfBoundsException();
//         }
//         int i = 0;
//         for (; i < len; i++) {
//             int ch = read();
//             if (ch == -1) {
//                 break;
//             }
//             cbuf[off + i] = (char) ch;
//         }
//         return i == 0 ? -1 : i;
//     }

//     @Override
//     public void close() throws IOException {
//         underlying.close();
//     }
}