package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Reader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.StringReader;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FastReader_read_Test {

    private static final int BUFFER_SIZE = 4;

    private static final int PUSHBACK_SIZE = 2;

    // the underlying Reader (real implementation)
    private Reader source;

    // class under test
    private FastReader fastReader;

    /**
     * Underlying source reader
     */
    private Reader in;

    /**
     * Main read buffer
     */
    private final char[] buf;

    // current position in buf
    private int pos;

    // number of valid chars in buf, -1 = EOF
    private int limit;

    /**
     * Push‑back buffer (FIFO)
     */
    private final char[] pushbackBuffer;

    private final int pushbackCapacity;

    // index of next char to read
    private int pushbackHead;

    // index where next char will be written
    private int pushbackTail;

    // number of chars currently stored
    private int pushbackCount;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real StringReader so that FastReader's internal fill()
        // method can operate without us having to mock internal behaviour.
        source = new StringReader("XYZ");
        fastReader = new FastReader(source, BUFFER_SIZE, PUSHBACK_SIZE);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the FastReader is closed after each test to avoid side‑effects.
        fastReader.close();
    }

    /**
     * Fill the main buffer from the underlying reader.
     *
     * @throws IOException if the underlying reader throws
     */
    private void fill() throws IOException {
        if (in == null)
            throw new IOException("FastReader stream is closed");
        int n = in.read(buf, 0, buf.length);
        if (n == -1) {
            // signal EOF
            limit = -1;
        } else {
            limit = n;
            pos = 0;
        }
    }

    /**
     * Pushes a single character back onto the stream. Characters are returned
     * in FIFO order.
     *
     * @param c character to push back
     * @throws IOException if the push‑back buffer is full or its size is zero
     */
    public void pushback(char c) throws IOException {
        if (pushbackCapacity == 0)
            throw new IOException("Pushback buffer size is zero; cannot push back");
        if (pushbackCount == pushbackCapacity)
            throw new IOException("Pushback buffer overflow");
        pushbackBuffer[pushbackTail] = c;
        pushbackTail = (pushbackTail + 1) % pushbackCapacity;
        pushbackCount++;
    }

    /**
     * Returns a snippet of the last characters read. This method is not used
     * by the current unit tests but is retained for compatibility with the
     * original API.
     *
     * @return a string containing the most recent characters read
     */
    public String getLastSnippet() {
        // Simple implementation: return the contents of the main buffer up to
        // the current position. This is sufficient for debugging purposes.
        if (limit <= 0)
            return "";
        return new String(buf, 0, Math.min(limit, pos));
    }

    @Test
    void read_ReturnsCharactersFromUnderlyingReader() throws IOException {
        // First call – should read 'X'
        int first = fastReader.read();
        assertEquals('X', first, "First character should be 'X'");
        // Second call – should read 'Y'
        int second = fastReader.read();
        assertEquals('Y', second, "Second character should be 'Y'");
        // Third call – should read 'Z'
        int third = fastReader.read();
        assertEquals('Z', third, "Third character should be 'Z'");
        // Fourth call – underlying reader is at EOF, so FastReader should return -1
        int eof = fastReader.read();
        assertEquals(-1, eof, "After consuming all data FastReader should signal EOF with -1");
    }

    @Test
    void read_UsesPushbackBeforeReadingUnderlyingStream() throws IOException {
        // Push back a character that does not exist in the source
        fastReader.pushback('P');
        // The next read must return the pushed‑back character
        int pushed = fastReader.read();
        assertEquals('P', pushed, "Read should return the character that was pushed back");
        // Subsequent reads continue from the underlying source
        int next = fastReader.read();
        assertEquals('X', next, "After the pushback, reading should resume with the first source character");
    }

    @Test
    void read_ThrowsIOExceptionWhenStreamIsClosed() throws IOException {
        // Close the FastReader – this will set its internal 'in' field to null
        fastReader.close();
        // Any further read attempt must throw an IOException with the expected message
        IOException ex = assertThrows(IOException.class, () -> fastReader.read(), "Reading a closed FastReader should throw IOException");
        assertTrue(ex.getMessage().contains("FastReader stream is closed"), "Exception message should indicate that the stream is closed");
    }

    @Test
    void read_ReturnsMinusOneWhenUnderlyingReaderImmediatelyReturnsEOF() throws IOException {
        // Replace the underlying source with an empty StringReader (EOF from the start)
        fastReader.close();
        source = new StringReader("");
        fastReader = new FastReader(source, BUFFER_SIZE, PUSHBACK_SIZE);
        int result = fastReader.read();
        assertEquals(-1, result, "FastReader should return -1 when underlying reader is already at EOF");
    }

    @Test
    void read_PushbackTwoCharacters_FIFOOrder() throws IOException {
        // Push back two characters; FastReader should return them in the order they were added.
        fastReader.pushback('A');
        fastReader.pushback('B');
        // should be 'A'
        int first = fastReader.read();
        assertEquals('A', first, "First read after two pushbacks should return the first pushed character");
        // should be 'B'
        int second = fastReader.read();
        assertEquals('B', second, "Second read should return the second pushed character");
    }

    @Test
    void read_PushbackExhaustedThenReadFromSource() throws IOException {
        // one char in push‑back buffer
        fastReader.pushback('A');
        assertEquals('A', fastReader.read(), "First read returns the pushed‑back character");
        // Push‑back buffer is now empty; next read should come from the underlying source.
        int next = fastReader.read();
        assertEquals('X', next, "After push‑back is exhausted, read should return the first source character");
    }

    @Test
    void read_EOFAfterReadingAllCharacters() throws IOException {
        // Use a short source "AB" to exhaust quickly.
        fastReader.close();
        source = new StringReader("AB");
        fastReader = new FastReader(source, BUFFER_SIZE, PUSHBACK_SIZE);
        assertEquals('A', fastReader.read(), "First character should be 'A'");
        assertEquals('B', fastReader.read(), "Second character should be 'B'");
        assertEquals(-1, fastReader.read(), "Third read should signal EOF with -1");
    }

    @Test
    void read_NormalBufferReading_SequentialCharacters() throws IOException {
        fastReader.close();
        source = new StringReader("Hello");
        fastReader = new FastReader(source, BUFFER_SIZE, PUSHBACK_SIZE);
        assertEquals('H', fastReader.read(), "First character should be 'H'");
        assertEquals('e', fastReader.read(), "Second character should be 'e'");
        assertEquals('l', fastReader.read(), "Third character should be 'l'");
    }

    @Test
    void read_PushbackBufferSizeZero_IgnoresPushback() throws IOException {
        fastReader.close();
        source = new StringReader("Hello");
        // push‑back size = 0
        fastReader = new FastReader(source, BUFFER_SIZE, 0);
        // Attempt to push back; implementation may ignore or throw – we handle both.
        try {
            fastReader.pushback('A');
        } catch (IOException ignored) {
            // Expected for some implementations – ignore for the purpose of this test.
        }
        // Read should come directly from the underlying source.
        assertEquals('H', fastReader.read(), "With zero‑size push‑back buffer, read should return source character");
    }

    @Test
    void read_PushbackBufferOverflow_ThrowsIOException() throws IOException {
        fastReader.close();
        source = new StringReader("ABC");
        // capacity 1
        fastReader = new FastReader(source, BUFFER_SIZE, 1);
        // first push succeeds
        fastReader.pushback('A');
        IOException ex = assertThrows(IOException.class, () -> fastReader.pushback('B'), "Second pushback should overflow the buffer and throw IOException");
        assertTrue(ex.getMessage().toLowerCase().contains("pushback"), "Exception message should mention pushback buffer overflow");
    }

    @Test
    void read_MultiplePushbacks_FIFOOrder() throws IOException {
        fastReader.close();
        source = new StringReader("unused");
        // capacity 3
        fastReader = new FastReader(source, BUFFER_SIZE, 3);
        fastReader.pushback('X');
        fastReader.pushback('Y');
        fastReader.pushback('Z');
        assertEquals('X', fastReader.read(), "First read should return first pushed character 'X'");
        assertEquals('Y', fastReader.read(), "Second read should return second pushed character 'Y'");
        assertEquals('Z', fastReader.read(), "Third read should return third pushed character 'Z'");
        // After the push‑back buffer is empty, reading should fall back to the source.
        assertEquals('u', fastReader.read(), "Subsequent read should resume with underlying source");
    }

    @Test
    void read_InterleavedPushbackAndRead() throws IOException {
        fastReader.close();
        source = new StringReader("BC");
        // capacity 2
        fastReader = new FastReader(source, BUFFER_SIZE, 2);
        // buffer: [A]
        fastReader.pushback('A');
        // buffer: [A, B] (FIFO)
        fastReader.pushback('B');
        assertEquals('A', fastReader.read(), "First read returns first pushed 'A'");
        // Buffer now contains only 'B'
        // push another character
        fastReader.pushback('D');
        assertEquals('B', fastReader.read(), "Second read returns remaining pushed 'B'");
        assertEquals('C', fastReader.read(), "Third read returns underlying source character 'C'");
        assertEquals('D', fastReader.read(), "Fourth read returns newly pushed 'D'");
    }

    @Test
    void read_ClosedStreamWithPendingPushback_ThrowsIOException() throws IOException {
        fastReader.pushback('X');
        // closes underlying stream but pushback buffer still holds 'X'
        fastReader.close();
        IOException ex = assertThrows(IOException.class, () -> fastReader.read(), "Reading after close should throw even if pushback data exists");
        assertTrue(ex.getMessage().contains("FastReader stream is closed"), "Exception message must indicate closed stream");
    }

    @Test
    void read_UnderlyingReaderThrowsIOException_Propagated() throws Exception {
        // Custom Reader that always throws IOException from read(char[],int,int)
        Reader errorReader = new Reader() {

            @Override
            public int read(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("Simulated read error");
            }

            @Override
            public void close() throws IOException {
                // No‑op
            }
        };
        // discard default fixture
        fastReader.close();
        fastReader = new FastReader(errorReader, BUFFER_SIZE, PUSHBACK_SIZE);
        IOException ex = assertThrows(IOException.class, () -> fastReader.read(), "FastReader.read() should propagate IOException from underlying reader");
        assertTrue(ex.getMessage().contains("Simulated read error"), "Exception message should match the simulated error");
    }

    /**
     * Reads a single character, respecting any pending push‑back characters.
     *
     * @return the character read, or -1 if EOF
     * @throws IOException if the stream is closed or an underlying read fails
     */
//     @Override
//     public int read() throws IOException {
//         if (in == null)
//             throw new IOException("FastReader stream is closed");
//         // 1. Return from push‑back buffer if it has data
//         if (pushbackCount > 0) {
//             int ch = pushbackBuffer[pushbackHead];
//             pushbackHead = (pushbackHead + 1) % pushbackCapacity;
//             pushbackCount--;
//             return ch;
//         }
//         // 2. Read from main buffer
//         if (limit == -1)
//             // EOF previously reached
//             return -1;
//         if (pos >= limit) {
//             fill();
//             if (limit == -1)
//                 return -1;
//         }
//         return buf[pos++];
//     }

    /**
     * Reads characters into a portion of an array, first draining any push‑back
     * characters, then reading from the underlying source.
     *
     * @param cbuf destination buffer
     * @param off  offset at which to start storing characters
     * @param len  maximum number of characters to read
     * @return number of characters read, or -1 if EOF
     * @throws IOException if the stream is closed or an underlying read fails
     */
//     @Override
//     public int read(char[] cbuf, int off, int len) throws IOException {
//         if (cbuf == null)
//             throw new NullPointerException("cbuf is null");
//         if (off < 0 || len < 0 || off + len > cbuf.length)
//             throw new IndexOutOfBoundsException();
//         if (in == null)
//             throw new IOException("FastReader stream is closed");
//         if (len == 0)
//             return 0;
//         int totalRead = 0;
//         // Drain push‑back buffer first
//         while (pushbackCount > 0 && totalRead < len) {
//             cbuf[off + totalRead] = pushbackBuffer[pushbackHead];
//             pushbackHead = (pushbackHead + 1) % pushbackCapacity;
//             pushbackCount--;
//             totalRead++;
//         }
//         // If we satisfied the request from push‑back alone, return
//         if (totalRead == len)
//             return totalRead;
//         // Read remaining characters from the underlying source
//         while (totalRead < len) {
//             if (limit == -1) {
//                 // EOF reached
//                 return (totalRead == 0) ? -1 : totalRead;
//             }
//             if (pos >= limit)
//                 fill();
//             if (limit == -1)
//                 return (totalRead == 0) ? -1 : totalRead;
//             int toCopy = Math.min(limit - pos, len - totalRead);
//             System.arraycopy(buf, pos, cbuf, off + totalRead, toCopy);
//             pos += toCopy;
//             totalRead += toCopy;
//         }
//         return totalRead;
//     }

    /**
     * Closes the underlying reader and marks this FastReader as closed.
     *
     * @throws IOException if an I/O error occurs
     */
//     @Override
//     public void close() throws IOException {
//         if (in != null) {
//             in.close();
//             in = null;
//         }
//         // clear buffers to aid GC
//         Arrays.fill(buf, '\0');
//         Arrays.fill(pushbackBuffer, '\0');
//         pushbackCount = 0;
//     }
}