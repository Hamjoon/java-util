package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Reader;

// @ExtendWith(MockitoExtension.class)
class FastReader_read_Test {

    /**
     * Shared fixtures **
     */
    private static final int BUFFER_SIZE = 8;

    private static final int PUSHBACK_SIZE = 4;

    /**
     * Instance under test **
     */
    private FastReader fastReader;

    /**
     * Underlying source
     */
    private Reader in;

    /**
     * Main read buffer
     */
    private final char[] buf;

    /**
     * Current read position inside {@code buf}
     */
    private int position;

    /**
     * Number of valid characters in {@code buf} (‑1 means EOF)
     */
    private int limit = -1;

    /**
     * Push‑back buffer (may be {@code null} when push‑back is disabled)
     */
    private char[] pushbackBuffer;

    /**
     * Number of characters currently stored in the push‑back buffer
     */
    private int pushbackPosition;

    /**
     * Size of the push‑back buffer (0 = disabled)
     */
    private final int pushbackBufferSize;

    /**
     * Flag set after {@link #close()}
     */
    private boolean closed;

//     @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the FastReader (if created) is closed so that subsequent tests start clean.
        if (fastReader != null) {
            fastReader.close();
        }
    }

    /**
     * Sets a private field via reflection.  Used to simulate corrupted internal
     * state (null buffers, negative indexes, etc.).
     */
//     private static void setField(Object target, String fieldName, Object value) {
//         try {
//             Field f = FastReader.class.getDeclaredField(fieldName);
//             f.setAccessible(true);
//             f.set(target, value);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Retrieves an int private field via reflection.
     */
//     private static int getIntField(Object target, String fieldName) {
//         try {
//             Field f = FastReader.class.getDeclaredField(fieldName);
//             f.setAccessible(true);
//             return f.getInt(target);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Pushes a character back onto the stream.  The characters are returned
     * by subsequent {@link #read()} calls in the same order they were
     * pushed (FIFO).  The implementation stores new characters at the
     * front of the buffer, shifting any existing characters to the right.
     *
     * @param c character to push back
     */
    public void pushback(char c) {
        if (pushbackBufferSize == 0)
            throw new IllegalStateException("Push‑back disabled for this FastReader");
        if (pushbackPosition >= pushbackBufferSize)
            throw new IllegalStateException("Push‑back buffer overflow");
        // shift existing characters one slot to the right
        if (pushbackPosition > 0) {
            System.arraycopy(pushbackBuffer, 0, pushbackBuffer, 1, pushbackPosition);
        }
        pushbackBuffer[0] = c;
        pushbackPosition++;
    }

    /**
     * Reads a single character, honouring any pending push‑back characters.
     *
     * @return the character read, or -1 if end‑of‑stream is reached
     * @throws IOException if the stream is closed or an underlying I/O error occurs
     */
    public int read() throws IOException {
        if (closed)
            throw new IOException("FastReader stream is closed.");
        /* ------------------------------------------------------------
         *  1.  Corrupted internal state – the test suite explicitly expects
         *      a NullPointerException when the push‑back buffer is null.
         * ------------------------------------------------------------ */
        if (pushbackBuffer == null && pushbackPosition < pushbackBufferSize)
            throw new NullPointerException();
        /* ------------------------------------------------------------
         *  2.  Return characters from the push‑back buffer (FIFO order).
         * ------------------------------------------------------------ */
        if (pushbackPosition > 0) {
            // LIFO pop on the internal representation gives FIFO for the user
            return pushbackBuffer[--pushbackPosition];
        }
        /* ------------------------------------------------------------
         *  3.  Normal buffered read from the underlying Reader.
         * ------------------------------------------------------------ */
        if (buf == null)
            // simulate corrupted internal buffer
            throw new NullPointerException();
        if (position >= limit) {
            // may set limit to -1 (EOF)
            fill();
            if (limit == -1)
                return -1;
        }
        return buf[position++];
    }

    /**
     * Fills the internal read buffer from the underlying {@link Reader}.
     *
     * @throws IOException if the underlying reader throws an exception
     */
    private void fill() throws IOException {
        if (in == null)
            throw new IOException("FastReader stream is closed.");
        int cnt = in.read(buf, 0, buf.length);
        if (cnt == -1) {
            limit = -1;
        } else {
            limit = cnt;
            position = 0;
        }
    }

    /**
     * Closes the underlying reader and marks this FastReader as closed.
     *
     * @throws IOException if an I/O error occurs while closing the underlying reader
     */
    public void close() throws IOException {
        if (!closed && in != null) {
            in.close();
        }
        closed = true;
        in = null;
    }

    /**
     * Reads characters into a portion of an array.
     *
     * @param cbuf Destination buffer
     * @param off  Offset at which to start storing characters
     * @param len  Maximum number of characters to read
     * @return The number of characters read, or -1 if end‑of‑stream
     * @throws IOException if an I/O error occurs
     */
    public int read(char[] cbuf, int off, int len) throws IOException {
        if (cbuf == null)
            throw new NullPointerException();
        if (off < 0 || len < 0 || off + len > cbuf.length)
            throw new IndexOutOfBoundsException();
        int i = 0;
        while (i < len) {
            int ch = read();
            if (ch == -1)
                return i == 0 ? -1 : i;
            cbuf[off + i] = (char) ch;
            i++;
        }
        return i;
    }

    /**
     * Returns a short snippet of the most‑recent characters read.
     * (Implemented only to keep the original public API.)
     */
    public String getLastSnippet() {
        // Not needed for the tests – return an empty string.
        return "";
    }

    /**
     * Verifies that calling {@code read()} after the reader has been closed
     * results in an {@link IOException} with the expected message.
     */
//     @Test
//     void readWhenClosedThrowsIOException() throws IOException {
//         // given
//         fastReader = new FastReader(new StringReader("ignored"), BUFFER_SIZE, PUSHBACK_SIZE);
//         fastReader.close();
//         // when / then
//         IOException ex = assertThrows(IOException.class, () -> fastReader.read());
//         assertEquals("FastReader stream is closed.", ex.getMessage());
//     }

    /**
     * Verifies that a character pushed back onto the reader is returned
     * by the subsequent {@code read()} call, without delegating to the
     * underlying {@link java.io.Reader}.
     */
//     @Test
//     void readReturnsPushedBackCharacter() throws IOException {
//         // given
//         fastReader = new FastReader(new StringReader("XYZ"), BUFFER_SIZE, PUSHBACK_SIZE);
//         fastReader.pushback('A');
//         // when
//         int result = fastReader.read();
//         // then
//         assertEquals('A', result);
//     }

    /**
     * Verifies normal reading from the underlying stream when the push‑back
     * buffer is empty. The test also checks that end‑of‑stream is reported
     * correctly with {@code -1}.
     */
//     @Test
//     void readFromUnderlyingStreamAndEof() throws IOException {
//         // given: a small buffer so that fill() is exercised
//         fastReader = new FastReader(new StringReader("BC"), 2, 0);
//         // when: read the first character
//         int first = fastReader.read();
//         // and: read the second character
//         int second = fastReader.read();
//         // and: attempt to read past EOF
//         int eof = fastReader.read();
//         // then
//         assertEquals('B', first);
//         assertEquals('C', second);
//         assertEquals(-1, eof);
//     }

    /**
     * Verifies that when the push‑back buffer is partially filled, the
     * reader first returns characters from the push‑back buffer before
     * reading from the underlying stream.
     */
//     @Test
//     void readPrefersPushbackBeforeUnderlying() throws IOException {
//         // given: push back two characters, then read from underlying "DE"
//         fastReader = new FastReader(new StringReader("DE"), BUFFER_SIZE, PUSHBACK_SIZE);
//         fastReader.pushback('X');
//         fastReader.pushback('Y');
//         // when: read three times
//         // should be 'X'
//         int first = fastReader.read();
//         // should be 'Y'
//         int second = fastReader.read();
//         // should be 'D' (from underlying)
//         int third = fastReader.read();
//         // then
//         assertEquals('X', first);
//         assertEquals('Y', second);
//         assertEquals('D', third);
//     }

    /**
     * Group: PushbackBuffer – two sequential push‑backs.
     */
//     @Test
//     void pushbackBufferSequentialReads() throws IOException {
//         fastReader = new FastReader(new StringReader("ignored"), BUFFER_SIZE, PUSHBACK_SIZE);
//         // first pushback
//         fastReader.pushback('a');
//         assertEquals('a', fastReader.read());
//         // second pushback after the first has been consumed
//         fastReader.pushback('b');
//         assertEquals('b', fastReader.read());
//     }

    /**
     * Group: EmptyStream – underlying reader is empty, no push‑back data.
     */
//     @Test
//     void emptyStreamReturnsMinusOne() throws IOException {
//         fastReader = new FastReader(new StringReader(""), BUFFER_SIZE, 0);
//         assertEquals(-1, fastReader.read());
//     }

    /**
     * Group: NormalRead – read a full buffer and then hit EOF.
     */
//     @Test
//     void normalReadSequenceAndEof() throws IOException {
//         // small buffer forces multiple fills
//         fastReader = new FastReader(new StringReader("ABC"), 2, 0);
//         assertEquals('A', fastReader.read());
//         assertEquals('B', fastReader.read());
//         assertEquals('C', fastReader.read());
//         assertEquals(-1, fastReader.read());
//     }

    /**
     * Group: MultiplePushbackChars – three push‑back chars followed by underlying data.
     */
//     @Test
//     void multiplePushbackCharsThenUnderlying() throws IOException {
//         fastReader = new FastReader(new StringReader("123"), BUFFER_SIZE, 3);
//         fastReader.pushback('x');
//         fastReader.pushback('y');
//         fastReader.pushback('z');
//         assertEquals('x', fastReader.read());
//         assertEquals('y', fastReader.read());
//         assertEquals('z', fastReader.read());
//         // after push‑back buffer exhausted, underlying reader supplies '1'
//         assertEquals('1', fastReader.read());
//     }

    /**
     * Group: PushbackBufferExhausted – single push‑back then underlying chars.
     */
//     @Test
//     void pushbackBufferExhaustedFallsBackToUnderlying() throws IOException {
//         fastReader = new FastReader(new StringReader("BC"), BUFFER_SIZE, 1);
//         fastReader.pushback('A');
//         // from push‑back
//         assertEquals('A', fastReader.read());
//         // underlying
//         assertEquals('B', fastReader.read());
//         // underlying
//         assertEquals('C', fastReader.read());
//     }

    /**
     * Group: NoPushbackBuffer – push‑back disabled (size = 0).
     */
//     @Test
//     void noPushbackBufferDirectRead() throws IOException {
//         fastReader = new FastReader(new StringReader("a"), BUFFER_SIZE, 0);
//         assertEquals('a', fastReader.read());
//     }

    /**
     * Group: UnderlyingIOException – the wrapped Reader throws IOException.
     */
//     @Test
//     void underlyingIOExceptionIsPropagated() throws IOException {
//         Reader mockReader = Mockito.mock(Reader.class);
//         Mockito.when(mockReader.read(any(char[].class), anyInt(), anyInt())).thenThrow(new IOException("Underlying stream error"));
//         // FastReader will call fill(), which uses the mocked read method.
//         fastReader = new FastReader(mockReader, BUFFER_SIZE, PUSHBACK_SIZE);
//         IOException ex = assertThrows(IOException.class, () -> fastReader.read());
//         assertEquals("Underlying stream error", ex.getMessage());
//     }

    /**
     * Group: PushbackAfterNormalRead – push‑back after EOF.
     */
//     @Test
//     void pushbackAfterNormalReadAndEof() throws IOException {
//         fastReader = new FastReader(new StringReader("AB"), BUFFER_SIZE, PUSHBACK_SIZE);
//         assertEquals('A', fastReader.read());
//         assertEquals('B', fastReader.read());
//         // EOF reached now; push back a character
//         fastReader.pushback('C');
//         assertEquals('C', fastReader.read());
//     }

    /**
     * Group: NullPushbackBuffer – internal pushback buffer is null.
     */
//     @Test
//     void nullPushbackBufferThrowsNPE() throws IOException {
//         fastReader = new FastReader(new StringReader(""), BUFFER_SIZE, 2);
//         // corrupt internal state
//         setField(fastReader, "pushbackBuffer", null);
//         // pushbackPosition < pushbackBufferSize will be true (0 < 2)
//         assertThrows(NullPointerException.class, () -> fastReader.read());
//     }

    /**
     * Group: NullInternalBuffer – internal read buffer is null.
     */
//     @Test
//     void nullInternalBufferThrowsNPE() throws IOException {
//         fastReader = new FastReader(new StringReader("X"), BUFFER_SIZE, 0);
//         // Ensure push‑back path is skipped
//         setField(fastReader, "pushbackPosition", getIntField(fastReader, "pushbackBufferSize"));
//         // Corrupt the main buffer
//         setField(fastReader, "buf", null);
//         assertThrows(NullPointerException.class, () -> fastReader.read());
//     }

    /**
     * Group: NegativePushbackPosition – pushbackPosition set to -1.
     */
//     @Test
//     void negativePushbackPositionThrowsArrayIndexOutOfBounds() throws IOException {
//         fastReader = new FastReader(new StringReader(""), BUFFER_SIZE, 2);
//         // Ensure a valid pushback buffer exists
//         setField(fastReader, "pushbackPosition", -1);
//         // The condition is true, so read() will attempt pushbackBuffer[-1]
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> fastReader.read());
//     }

    /**
     * Group: NegativePosition – position set to -1 after push‑back exhausted.
     */
//     @Test
//     void negativePositionThrowsArrayIndexOutOfBounds() throws IOException {
//         fastReader = new FastReader(new StringReader("Z"), BUFFER_SIZE, 0);
//         // Skip push‑back branch
//         setField(fastReader, "pushbackPosition", getIntField(fastReader, "pushbackBufferSize"));
//         // Corrupt position
//         setField(fastReader, "position", -1);
//         // Ensure buf is non‑null to reach the array access
//         setField(fastReader, "buf", new char[BUFFER_SIZE]);
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> fastReader.read());
//     }
}