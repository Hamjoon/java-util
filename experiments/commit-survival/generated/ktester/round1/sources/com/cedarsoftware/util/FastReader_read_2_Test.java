package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Reader;

// @ExtendWith(MockitoExtension.class)
class FastReader_read_2_Test {

    private FastReader fastReader;

    /**
     * Common source string used by the tests.
     * The FastReader will be created with a small internal buffer to force multiple
     * fill() calls and to make the behaviour of the push‑back buffer easier to observe.
     */
    private static final String SOURCE = "hello";

    /**
     * The wrapped source reader.
     */
    private Reader in;

    /**
     * Internal buffer used for normal reads.
     */
    private final char[] buf;

    /**
     * Current position inside {@link #buf}.
     */
    private int position;

    /**
     * Number of valid characters in {@link #buf}.
     */
    private int limit;

    /**
     * Push‑back buffer supplied by the constructor.
     */
    private final char[] pushbackBuffer;

    /**
     * Number of characters currently stored in the push‑back buffer.
     */
    private int pushbackBufferSize;

    /**
     * Index of the next character to read from the push‑back buffer.
     * When {@code pushbackPosition == pushbackBufferSize} the buffer is empty.
     */
    private int pushbackPosition;

//     @BeforeEach
    void setupBeforeEach() {
        // The underlying Reader is a simple StringReader – no mocking required because
        // FastReader only uses the public read(char[],int,int) method of the wrapped
        // Reader, which StringReader implements correctly.
//         fastReader = new FastReader(new StringReader(SOURCE), 4, 2);
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the FastReader is closed after each test so that subsequent tests start
        // with a fresh instance and no leftover state.
        fastReader.close();
    }

    /**
     * Retrieves a private field value (used for assertions in some tests).
     */
//     private static Object getPrivateField(Object target, String fieldName) {
//         try {
//             Field f = FastReader.class.getDeclaredField(fieldName);
//             f.setAccessible(true);
//             return f.get(target);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     private static void setPrivateField(FastReader target, String name, Object value) {
//         try {
//             Field f = FastReader.class.getDeclaredField(name);
//             f.setAccessible(true);
//             f.set(target, value);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Pushes a single character back onto the stream. The character will be
     * returned by the next read operation before any data from the underlying
     * reader.
     *
     * @param c character to push back
     * @throws IOException if the push‑back buffer is full
     */
    public void pushback(char c) throws IOException {
        if (pushbackBufferSize >= pushbackBuffer.length) {
            throw new IOException("Pushback buffer overflow");
        }
        pushbackBuffer[pushbackBufferSize++] = c;
    }

    /**
     * Reads a single character.
     *
     * @return the character read, or -1 if end‑of‑file has been reached
     * @throws IOException if the reader has been closed
     */
    public int read() throws IOException {
        char[] one = new char[1];
        int n = read(one, 0, 1);
        return (n == -1) ? -1 : one[0];
    }

    /**
     * Reads characters into a portion of an array.
     *
     * @param cbuf destination buffer
     * @param off  offset at which to start storing characters
     * @param len  maximum number of characters to read
     * @return the number of characters read, or -1 if end‑of‑file is reached
     * @throws IOException               if the underlying stream is closed or an I/O error occurs
     * @throws NullPointerException      if {@code cbuf} is {@code null}
     * @throws IndexOutOfBoundsException if {@code off} or {@code len} are negative,
     *                                   or if {@code off+len} exceeds {@code cbuf.length}
     */
    public int read(char[] cbuf, int off, int len) throws IOException {
        if (cbuf == null) {
            throw new NullPointerException();
        }
        if (off < 0 || len < 0 || off + len > cbuf.length) {
            throw new IndexOutOfBoundsException();
        }
        if (len == 0) {
            return 0;
        }
        if (in == null) {
            throw new IOException("FastReader stream is closed.");
        }
        int totalRead = 0;
        while (totalRead < len) {
            // 1) consume from push‑back buffer first
            if (pushbackPosition < pushbackBufferSize) {
                int avail = pushbackBufferSize - pushbackPosition;
                int toCopy = Math.min(avail, len - totalRead);
                System.arraycopy(pushbackBuffer, pushbackPosition, cbuf, off + totalRead, toCopy);
                pushbackPosition += toCopy;
                totalRead += toCopy;
                // continue loop – there may still be room for more data
                continue;
            }
            // 2) consume from the normal buffer
            if (position < limit) {
                int avail = limit - position;
                int toCopy = Math.min(avail, len - totalRead);
                System.arraycopy(buf, position, cbuf, off + totalRead, toCopy);
                position += toCopy;
                totalRead += toCopy;
                continue;
            }
            // 3) normal buffer empty – try to fill it
            int filled = fill();
            if (filled == -1) {
                // EOF
                break;
            }
        }
        // If nothing was read and we hit EOF, return -1 per Reader contract
        if (totalRead == 0 && limit == -1) {
            return -1;
        }
        return totalRead;
    }

    /**
     * Fills the internal buffer from the underlying reader.
     *
     * @return number of characters read, or -1 if EOF
     * @throws IOException if an I/O error occurs
     */
    private int fill() throws IOException {
        if (in == null) {
            throw new IOException("FastReader stream is closed.");
        }
        int count = in.read(buf, 0, buf.length);
        if (count == -1) {
            limit = -1;
            return -1;
        }
        position = 0;
        limit = count;
        return count;
    }

    /**
     * Closes the underlying reader and marks this FastReader as closed.
     *
     * @throws IOException if an I/O error occurs
     */
    public void close() throws IOException {
        if (in != null) {
            in.close();
        }
        in = null;
    }

    /**
     * Returns a short snippet of the most recent characters read.
     * (Not used by the current test suite – placeholder implementation.)
     */
    public String getLastSnippet() {
        // Simple implementation: return whatever is currently in the internal buffer.
        if (limit <= 0) {
            return "";
        }
        int start = Math.max(0, position - 10);
        return new String(buf, start, position - start);
    }

    /**
     * Verify that data previously pushed back is returned before any data from the
     * underlying stream.
     */
//     @Test
//     void testReadFromPushbackOnly() throws IOException {
//         // push back two characters
//         fastReader.pushback('a');
//         fastReader.pushback('b');
//         char[] dest = new char[2];
//         int read = fastReader.read(dest, 0, 2);
//         assertEquals(2, read, "Should have read two characters from the push‑back buffer");
//         assertArrayEquals(new char[] { 'a', 'b' }, dest, "Push‑back characters must be returned in LIFO order");
//     }

    /**
     * When the push‑back buffer is empty, FastReader should read directly from the
     * wrapped Reader.
     */
//     @Test
//     void testReadFromUnderlyingWhenNoPushback() throws IOException {
//         char[] dest = new char[5];
//         int read = fastReader.read(dest, 0, 5);
//         assertEquals(5, read, "Should have read all characters from the underlying source");
//         assertArrayEquals(SOURCE.toCharArray(), dest, "Read characters must match the source string");
//     }

    /**
     * A mixture of push‑back data and underlying data should be returned in the
     * correct order: first the push‑back buffer, then the underlying stream.
     */
//     @Test
//     void testReadMixedPushbackAndUnderlying() throws IOException {
//         // push back a single character
//         fastReader.pushback('x');
//         char[] dest = new char[3];
//         int read = fastReader.read(dest, 0, 3);
//         assertEquals(3, read, "Should have read three characters (1 push‑back + 2 from source)");
//         assertArrayEquals(new char[] { 'x', 'h', 'e' }, dest, "First char from push‑back, rest from source");
//     }

    /**
     * After the underlying stream reaches EOF, subsequent reads must return -1.
     */
//     @Test
//     void testReadAfterEofReturnsMinusOne() throws IOException {
//         // Exhaust the source
//         char[] buffer = new char[10];
//         int firstRead = fastReader.read(buffer, 0, 5);
//         assertEquals(5, firstRead, "First read should consume the whole source");
//         // Second read should hit EOF
//         int secondRead = fastReader.read(buffer, 0, 1);
//         assertEquals(-1, secondRead, "Reading after EOF must return -1");
//     }

    /**
     * Verify that the method correctly respects the {@code off} and {@code len}
     * arguments when writing into the destination array.
     */
//     @Test
//     void testReadWithOffsetAndLength() throws IOException {
//         char[] dest = new char[6];
//         // Fill the array with a sentinel value
//         for (int i = 0; i < dest.length; i++) {
//             dest[i] = '-';
//         }
//         // Read 2 characters starting at offset 2
//         int read = fastReader.read(dest, 2, 2);
//         assertEquals(2, read, "Should have read two characters");
//         assertEquals('-', dest[0], "Positions before offset must stay unchanged");
//         assertEquals('-', dest[1], "Positions before offset must stay unchanged");
//         assertEquals('h', dest[2]);
//         assertEquals('e', dest[3]);
//         assertEquals('-', dest[4], "Positions after the written region must stay unchanged");
//         assertEquals('-', dest[5], "Positions after the written region must stay unchanged");
//     }

//     @Test
//     void testReadWhenUnderlyingReaderIsNull_throwsIOException() throws Exception {
//         // Create a normal instance then null‑out the private 'in' field.
//         setPrivateField(fastReader, "in", null);
//         char[] buf = new char[10];
//         IOException ex = assertThrows(IOException.class, () -> fastReader.read(buf, 0, 5));
//         assertEquals("FastReader stream is closed.", ex.getMessage());
//     }

//     @Test
//     void testReadOnlyFromPushbackBuffer() throws Exception {
//         // Prepare a push‑back buffer containing 'a','b','c' (available = 3)
//         char[] pushback = new char[] { 'a', 'b', 'c' };
//         setPrivateField(fastReader, "pushbackBuffer", pushback);
//         setPrivateField(fastReader, "pushbackBufferSize", 3);
//         // start at beginning
//         setPrivateField(fastReader, "pushbackPosition", 0);
//         char[] dest = new char[5];
//         int read = fastReader.read(dest, 0, 3);
//         assertEquals(3, read);
//         assertArrayEquals(new char[] { 'a', 'b', 'c', '\0', '\0' }, dest);
//         // pushbackPosition should have advanced by 3
//         assertEquals(3, getPrivateField(fastReader, "pushbackPosition"));
//     }

    /**
     * Mixed push‑back (2 chars) + fill (3 chars) in a single read call.
     */
//     @Test
//     void testReadMixedPushbackAndFill() throws IOException {
//         // Underlying reader supplies "xyz"
//         FastReader reader = new FastReader(new StringReader("xyz"), 4, 2);
//         // Initialise push‑back buffer with two chars.
//         setPrivateField(reader, "pushbackBuffer", new char[] { 'a', 'b' });
//         setPrivateField(reader, "pushbackBufferSize", 2);
//         setPrivateField(reader, "pushbackPosition", 0);
//         char[] dest = new char[5];
//         int read = reader.read(dest, 0, 5);
//         assertEquals(5, read);
//         assertArrayEquals(new char[] { 'a', 'b', 'x', 'y', 'z' }, dest);
//         // After reading, pushbackPosition should be at the end of the buffer.
//         assertEquals(2, getPrivateField(reader, "pushbackPosition"));
//         // Position inside the normal buffer should be advanced by 3.
//         assertEquals(3, getPrivateField(reader, "position"));
//     }

    /**
     * When the underlying stream is at EOF and the push‑back buffer is empty,
     * {@code read} must return -1.
     */
//     @Test
//     void testReadEofWhenPushbackEmpty_returnsMinusOne() throws IOException {
//         FastReader reader = new FastReader(new StringReader(""), 4, 2);
//         // Ensure push‑back buffer is empty.
//         setPrivateField(reader, "pushbackBufferSize", 0);
//         setPrivateField(reader, "pushbackPosition", 0);
//         char[] dest = new char[4];
//         int result = reader.read(dest, 0, 4);
//         assertEquals(-1, result);
//     }

    /**
     * Partial read before EOF: some bytes are returned, then {@code fill()}
     * reports EOF; the method should return the already‑read count.
     */
//     @Test
//     void testReadPartialThenEof_returnsBytesReadSoFar() throws IOException {
//         // Underlying reader supplies "12" then EOF.
//         FastReader reader = new FastReader(new StringReader("12"), 4, 2);
//         // No push‑back data.
//         setPrivateField(reader, "pushbackBufferSize", 0);
//         setPrivateField(reader, "pushbackPosition", 0);
//         char[] dest = new char[6];
//         int read = reader.read(dest, 0, 6);
//         assertEquals(2, read, "Should return the two characters read before EOF");
//         assertArrayEquals(new char[] { '1', '2', '\0', '\0', '\0', '\0' }, dest);
//     }

    /**
     * Edge case: {@code len == 0}. The method should return 0 without touching
     * the destination array.
     */
//     @Test
//     void testReadZeroLength_returnsZero() throws IOException {
//         char[] dest = new char[] { 'x', 'y', 'z' };
//         int result = fastReader.read(dest, 0, 0);
//         assertEquals(0, result);
//         // Ensure the array is unchanged.
//         assertArrayEquals(new char[] { 'x', 'y', 'z' }, dest);
//     }

//     @Test
//     void testReadWithNonZeroOffset_andNoPushback() throws IOException {
//         FastReader reader = new FastReader(new StringReader("defg"), 4, 2);
//         // Ensure push‑back is empty.
//         setPrivateField(reader, "pushbackBufferSize", 0);
//         setPrivateField(reader, "pushbackPosition", 0);
//         char[] dest = new char[10];
//         // Fill with sentinel.
//         for (int i = 0; i < dest.length; i++) dest[i] = '-';
//         int read = reader.read(dest, 3, 4);
//         assertEquals(4, read);
//         assertEquals('-', dest[0]);
//         assertEquals('-', dest[1]);
//         assertEquals('-', dest[2]);
//         assertArrayEquals(new char[] { 'd', 'e', 'f', 'g' }, new char[] { dest[3], dest[4], dest[5], dest[6] });
//         // Positions after written region stay unchanged.
//         assertEquals('-', dest[7]);
//         assertEquals('-', dest[8]);
//         assertEquals('-', dest[9]);
//     }

//     @Test
//     void testReadWithOffsetMixedPushbackAndFill() throws IOException {
//         FastReader reader = new FastReader(new StringReader("cde"), 4, 2);
//         // Push‑back buffer contains 'a','b'.
//         setPrivateField(reader, "pushbackBuffer", new char[] { 'a', 'b' });
//         setPrivateField(reader, "pushbackBufferSize", 2);
//         setPrivateField(reader, "pushbackPosition", 0);
//         char[] dest = new char[8];
//         for (int i = 0; i < dest.length; i++) dest[i] = '-';
//         int read = reader.read(dest, 2, 5);
//         assertEquals(5, read);
//         // Expected layout: -- a b c d e -
//         assertEquals('-', dest[0]);
//         assertEquals('-', dest[1]);
//         assertEquals('a', dest[2]);
//         assertEquals('b', dest[3]);
//         assertEquals('c', dest[4]);
//         assertEquals('d', dest[5]);
//         assertEquals('e', dest[6]);
//         assertEquals('-', dest[7]);
//         // Verify internal positions.
//         assertEquals(2, getPrivateField(reader, "pushbackPosition"));
//         assertEquals(3, getPrivateField(reader, "position"));
//     }

//     @Test
//     void testReadNullBuffer_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> fastReader.read(null, 0, 5));
//     }

//     @Test
//     void testReadNegativeOffset_throwsIndexOutOfBoundsException() {
//         char[] buf = new char[5];
//         assertThrows(IndexOutOfBoundsException.class, () -> fastReader.read(buf, -1, 3));
//     }

//     @Test
//     void testReadNegativeLength_throwsIndexOutOfBoundsException() {
//         char[] buf = new char[5];
//         assertThrows(IndexOutOfBoundsException.class, () -> fastReader.read(buf, 0, -2));
//     }

//     @Test
//     void testReadOffsetPlusLengthExceedsArray_throwsIndexOutOfBoundsException() {
//         char[] buf = new char[5];
//         assertThrows(IndexOutOfBoundsException.class, () -> fastReader.read(buf, 3, 4));
//     }

//     @Test
//     void testReadWhenFillThrowsIOException_propagatesException() throws IOException {
//         // Reader that throws IOException on any read attempt.
//         Reader explodingReader = new Reader() {
// 
//             @Override
//             public int read(char[] cbuf, int off, int len) throws IOException {
//                 throw new IOException("simulated fill failure");
//             }
// 
//             @Override
//             public void close() throws IOException {
//                 // no‑op
//             }
//         };
//         FastReader reader = new FastReader(explodingReader, 4, 2);
//         // Ensure push‑back is empty.
//         setPrivateField(reader, "pushbackBufferSize", 0);
//         setPrivateField(reader, "pushbackPosition", 0);
//         char[] dest = new char[5];
//         IOException ex = assertThrows(IOException.class, () -> reader.read(dest, 0, 5));
//         assertEquals("simulated fill failure", ex.getMessage());
//     }
}