package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Reader;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import java.io.StringReader;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FastReader_read_2_Test {

    /**
     * Common buffer size for the tests – small enough to force multiple fills.
     */
    private static final int BUFFER_SIZE = 4;

    /**
     * Small push‑back buffer – enough for the push‑back test.
     */
    private static final int PUSHBACK_SIZE = 2;

    /**
     * Underlying source reader
     */
    private Reader in;

    /**
     * Main read buffer
     */
    private final char[] buf;

    /**
     * Number of valid characters in {@code buf}
     */
    private int limit;

    /**
     * Current position within {@code buf}
     */
    private int position;

    /**
     * Push‑back buffer (LIFO). May be zero‑length.
     */
    private final char[] pushbackBuffer;

    /**
     * Size of the push‑back buffer (capacity).
     */
    private final int pushbackBufferSize;

    /**
     * Number of characters currently stored in {@code pushbackBuffer}.
     */
    private int pushbackPosition;

    /**
     * Retrieves the value of a private field via reflection.
     *
     * @param target the object containing the field
     * @param name   field name
     * @return the field value as an {@link Object}
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Pushes a character back onto the stream.  The character will be returned on the
     * next read before any characters from the underlying reader.
     *
     * @param c character to push back
     * @throws IOException if the push‑back buffer is full
     */
    public void pushback(char c) throws IOException {
        if (pushbackBufferSize == 0)
            throw new IOException("FastReader was constructed with a zero‑size push‑back buffer");
        if (pushbackPosition >= pushbackBufferSize)
            throw new IOException("Push‑back buffer overflow");
        pushbackBuffer[pushbackPosition++] = c;
    }

    /**
     * Fills the internal buffer from the underlying {@link Reader}.
     *
     * @throws IOException if an I/O error occurs
     */
    private void fill() throws IOException {
        int n = in.read(buf, 0, buf.length);
        if (// -1 means EOF, 0 should be treated as EOF for a Reader
        n <= 0) {
            limit = -1;
        } else {
            limit = n;
            position = 0;
        }
    }

    /**
     * @return the current position inside the main buffer
     */
    public int getPosition() {
        return position;
    }

    /**
     * @return the number of characters currently stored in the push‑back buffer
     */
    public int getPushbackPosition() {
        return pushbackPosition;
    }

    /**
     * @return the internal buffer
     */
    public char[] getBuf() {
        return buf;
    }

    /**
     * @return the push‑back buffer
     */
    public char[] getPushbackBuffer() {
        return pushbackBuffer;
    }

    /**
     * Reads a single character.
     *
     * @return the character read, or -1 if the end of the stream has been reached
     * @throws IOException if the stream is closed or an I/O error occurs
     */
    public int readSingle() throws IOException {
        char[] one = new char[1];
        int n = read(one, 0, 1);
        return n == -1 ? -1 : one[0];
    }

    /**
     * Closes the underlying reader and marks this {@code FastReader} as closed.
     *
     * @throws IOException if an I/O error occurs
     */
    public void closeReader() throws IOException {
        if (in != null) {
            in.close();
            in = null;
        }
    }

    /**
     * Simple read without any push‑back data. The underlying {@link Reader}
     * supplies the characters and the FastReader should return them unchanged.
     */
    @Test
    void readWithoutPushback_returnsUnderlyingData() throws IOException {
        Reader source = new StringReader("hello");
        FastReader fastReader = new FastReader(source, BUFFER_SIZE, PUSHBACK_SIZE);
        char[] buffer = new char[5];
        int read = fastReader.read(buffer, 0, 5);
        assertEquals(5, read, "Should read all 5 characters");
        assertArrayEquals("hello".toCharArray(), buffer, "Buffer should contain the original text");
    }

    /**
     * Verify that data placed in the push‑back buffer is returned before the
     * underlying stream is consulted. The push‑back buffer works LIFO, so the
     * last character pushed back is the first one read.
     */
    @Test
    void readWithPushback_returnsPushbackFirst() throws IOException {
        Reader source = new StringReader("ab");
        FastReader fastReader = new FastReader(source, BUFFER_SIZE, PUSHBACK_SIZE);
        fastReader.pushback('x');
        fastReader.pushback('y');
        char[] buffer = new char[2];
        int read = fastReader.read(buffer, 0, 2);
        assertEquals(2, read, "Should read two characters from the push‑back buffer");
        assertArrayEquals(new char[] { 'y', 'x' }, buffer, "Push‑back characters should be returned in reverse order");
    }

    /**
     * After the FastReader is closed, any subsequent read operation must throw
     * an {@link IOException}.
     */
    @Test
    void readAfterClose_throwsIOException() throws IOException {
        Reader source = new StringReader("data");
        FastReader fastReader = new FastReader(source, BUFFER_SIZE, PUSHBACK_SIZE);
        // closes underlying stream
        fastReader.close();
        char[] buffer = new char[1];
        IOException ex = assertThrows(IOException.class, () -> fastReader.read(buffer, 0, 1), "Reading after close should throw IOException");
        assertTrue(ex.getMessage().contains("FastReader stream is closed"));
    }

    /**
     * When the underlying stream is already at EOF, FastReader.read should
     * return {@code -1} to indicate end‑of‑stream.
     */
    @Test
    void readWhenUnderlyingEof_returnsMinusOne() throws IOException {
        Reader source = new StringReader("");
        FastReader fastReader = new FastReader(source, BUFFER_SIZE, PUSHBACK_SIZE);
        char[] buffer = new char[1];
        int read = fastReader.read(buffer, 0, 1);
        assertEquals(-1, read, "Reading from an empty source should return -1");
    }

    /**
     * Closed stream – internal {@code in} is {@code null}. Expect an
     * {@link IOException} with the prescribed message.
     */
    @Test
    void closedStream_throwsIOException() throws IOException {
        Reader source = new StringReader("abc");
        FastReader fastReader = new FastReader(source, BUFFER_SIZE, PUSHBACK_SIZE);
        fastReader.close();
        char[] cbuf = new char[10];
        IOException ex = assertThrows(IOException.class, () -> fastReader.read(cbuf, 0, 5), "Calling read() on a closed FastReader must throw IOException");
        assertTrue(ex.getMessage().contains("FastReader stream is closed"));
    }

    /**
     * Read from push‑back buffer only – enough characters are present so that
     * {@code fill()} is never invoked.
     */
    @Test
    void readFromPushbackOnly_copiesDirectly() throws Exception {
        FastReader fastReader = new FastReader(new StringReader(""), BUFFER_SIZE, 5);
        fastReader.pushback('a');
        fastReader.pushback('b');
        fastReader.pushback('c');
        char[] cbuf = new char[5];
        int read = fastReader.read(cbuf, 0, 3);
        assertEquals(3, read);
        assertArrayEquals(new char[] { 'c', 'b', 'a', '\0', '\0' }, cbuf);
        int pushPos = (int) getPrivateField(fastReader, "pushbackPosition");
        assertEquals(3, pushPos);
    }

    /**
     * Read first from push‑back buffer, then from the underlying buffer.
     */
    @Test
    void readFromPushbackThenUnderlying() throws Exception {
        FastReader fastReader = new FastReader(new StringReader("xyz"), BUFFER_SIZE, 5);
        fastReader.pushback('p');
        fastReader.pushback('q');
        char[] cbuf = new char[6];
        int read = fastReader.read(cbuf, 0, 5);
        assertEquals(5, read);
        assertArrayEquals(new char[] { 'q', 'p', 'x', 'y', 'z', '\0' }, cbuf);
        assertEquals(2, getPrivateField(fastReader, "pushbackPosition"));
        assertEquals(3, getPrivateField(fastReader, "position"));
    }

    /**
     * EOF after a fill when no bytes have been transferred yet → return -1.
     */
    @Test
    void eofAfterFill_noBytesRead_returnsMinusOne() throws IOException {
        FastReader fastReader = new FastReader(new StringReader(""), BUFFER_SIZE, PUSHBACK_SIZE);
        char[] cbuf = new char[4];
        int read = fastReader.read(cbuf, 0, 4);
        assertEquals(-1, read);
    }

    /**
     * EOF after a fill when some bytes have already been transferred → return
     * the number of bytes already read.
     */
    @Test
    void eofAfterFill_someBytesRead_returnsBytesRead() throws IOException {
        FastReader fastReader = new FastReader(new StringReader("ab"), BUFFER_SIZE, PUSHBACK_SIZE);
        char[] cbuf = new char[5];
        int read = fastReader.read(cbuf, 0, 5);
        assertEquals(2, read);
        assertArrayEquals(new char[] { 'a', 'b', '\0', '\0', '\0' }, cbuf);
    }

    /**
     * Passing a {@code null} destination array must throw {@link NullPointerException}
     * as mandated by {@link Reader#read(char[], int, int)} contract.
     */
    @Test
    void nullDestinationArray_throwsNPE() throws IOException {
        FastReader fastReader = new FastReader(new StringReader("data"), BUFFER_SIZE, PUSHBACK_SIZE);
        assertThrows(NullPointerException.class, () -> fastReader.read(null, 0, 5));
    }

    /**
     * Negative offset should result in {@link IndexOutOfBoundsException}.
     */
    @Test
    void negativeOffset_throwsIOOBE() throws IOException {
        FastReader fastReader = new FastReader(new StringReader("data"), BUFFER_SIZE, PUSHBACK_SIZE);
        char[] cbuf = new char[10];
        assertThrows(IndexOutOfBoundsException.class, () -> fastReader.read(cbuf, -1, 3));
    }

    /**
     * Negative length should result in {@link IndexOutOfBoundsException}.
     */
    @Test
    void negativeLength_throwsIOOBE() throws IOException {
        FastReader fastReader = new FastReader(new StringReader("data"), BUFFER_SIZE, PUSHBACK_SIZE);
        char[] cbuf = new char[10];
        assertThrows(IndexOutOfBoundsException.class, () -> fastReader.read(cbuf, 2, -4));
    }

    /**
     * Offset + length exceeding the destination array length must throw
     * {@link IndexOutOfBoundsException}.
     */
    @Test
    void offsetPlusLengthExceedsArray_throwsIOOBE() throws IOException {
        FastReader fastReader = new FastReader(new StringReader("data"), BUFFER_SIZE, PUSHBACK_SIZE);
        char[] cbuf = new char[5];
        assertThrows(IndexOutOfBoundsException.class, () -> fastReader.read(cbuf, 3, 3));
    }

    /**
     * Zero‑length read should return 0 and leave the buffer untouched.
     */
    @Test
    void zeroLengthRead_returnsZeroAndNoChange() throws IOException {
        FastReader fastReader = new FastReader(new StringReader("ignored"), BUFFER_SIZE, PUSHBACK_SIZE);
        char[] cbuf = "unchanged".toCharArray();
        char[] original = cbuf.clone();
        int read = fastReader.read(cbuf, 0, 0);
        assertEquals(0, read);
        assertArrayEquals(original, cbuf, "Buffer must remain unchanged for zero‑length read");
    }

    /**
     * Read exactly the size of the internal buffer (single fill, no push‑back).
     */
    @Test
    void readExactInternalBufferSize_singleFill() throws Exception {
        FastReader fastReader = new FastReader(new StringReader("defg"), BUFFER_SIZE, PUSHBACK_SIZE);
        char[] cbuf = new char[4];
        int read = fastReader.read(cbuf, 0, 4);
        assertEquals(4, read);
        assertArrayEquals("defg".toCharArray(), cbuf);
        assertEquals(4, getPrivateField(fastReader, "position"));
        assertEquals(0, getPrivateField(fastReader, "pushbackPosition"));
    }

    /**
     * Underlying buffer provides fewer characters than requested – partial fill
     * followed by EOF.  The method should return the number of characters actually read.
     */
    @Test
    void partialFillThenEof_returnsBytesRead() throws Exception {
        FastReader fastReader = new FastReader(new StringReader("hijk"), BUFFER_SIZE, PUSHBACK_SIZE);
        char[] cbuf = new char[6];
        int read = fastReader.read(cbuf, 0, 6);
        assertEquals(4, read);
        assertArrayEquals(new char[] { 'h', 'i', 'j', 'k', '\0', '\0' }, cbuf);
    }

    /**
     * Request larger than internal buffer, requiring multiple fills.
     */
    @Test
    void readLargerThanInternalBuffer_multipleFills() throws Exception {
        String sourceData = "lmnopqrstuvw";
        FastReader fastReader = new FastReader(new StringReader(sourceData), 5, PUSHBACK_SIZE);
        char[] cbuf = new char[12];
        int read = fastReader.read(cbuf, 0, 12);
        assertEquals(12, read);
        assertArrayEquals("lmnopqrstuvw".toCharArray(), cbuf);
        assertEquals(2, getPrivateField(fastReader, "position"));
    }

    /**
     * Simulate an {@link IOException} thrown from the private {@code fill()} method.
     * This is achieved by providing an underlying {@link Reader} that throws on read.
     */
    @Test
    void fillThrowsIOException_propagates() {
        Reader badReader = new Reader() {

            @Override
            public int read(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("Simulated underlying failure");
            }

            @Override
            public void close() throws IOException {
            }
        };
        FastReader fastReader = new FastReader(badReader, BUFFER_SIZE, PUSHBACK_SIZE);
        char[] cbuf = new char[5];
        IOException ex = assertThrows(IOException.class, () -> fastReader.read(cbuf, 0, 5));
        assertTrue(ex.getMessage().contains("Simulated underlying failure"));
    }

    /**
     * FastReader constructed with a zero‑size push‑back buffer.  The code path
     * that checks {@code available > 0} is never taken; data must be read
     * directly from the underlying buffer.
     */
    @Test
    void zeroSizePushbackBuffer_readsDirectlyFromUnderlying() throws Exception {
        FastReader fastReader = new FastReader(new StringReader("xyz"), BUFFER_SIZE, 0);
        char[] cbuf = new char[3];
        int read = fastReader.read(cbuf, 0, 3);
        assertEquals(3, read);
        assertArrayEquals("xyz".toCharArray(), cbuf);
        assertEquals(0, getPrivateField(fastReader, "pushbackPosition"));
    }

    /**
     * Reads a single character.
     *
     * @return the character read, or -1 if the end of the stream has been reached
     * @throws IOException if the stream is closed or an I/O error occurs
     */
//     @Override
//     public int read() throws IOException {
//         // ---- argument validation -------------------------------------------------
//         if (cbuf == null)
//             throw new NullPointerException("Destination buffer is null");
//         if (off < 0 || len < 0 || off + len > cbuf.length)
//             throw new IndexOutOfBoundsException("Offset/length out of bounds");
//         if (len == 0)
//             return 0;
//         // ---- stream‑closed check -------------------------------------------------
//         if (in == null)
//             throw new IOException("FastReader stream is closed");
//         int totalRead = 0;
//         // ---- 1) consume from push‑back buffer ------------------------------------
//         while (pushbackPosition > 0 && totalRead < len) {
//             cbuf[off + totalRead] = pushbackBuffer[--pushbackPosition];
//             totalRead++;
//         }
//         // ---- 2) read from the underlying buffered data ---------------------------
//         while (totalRead < len) {
//             // refill if buffer exhausted
//             if (position >= limit) {
//                 fill();
//                 // EOF handling
//                 if (limit == -1) {
//                     return totalRead == 0 ? -1 : totalRead;
//                 }
//             }
//             int toCopy = Math.min(limit - position, len - totalRead);
//             System.arraycopy(buf, position, cbuf, off + totalRead, toCopy);
//             position += toCopy;
//             totalRead += toCopy;
//         }
//         return totalRead;
//     }

    /**
     * Reads characters into a portion of an array.
     *
     * @param cbuf destination buffer
     * @param off  offset at which to start storing characters
     * @param len  maximum number of characters to read
     * @return the number of characters read, or -1 if the end of the stream has been reached
     * @throws IOException               if the stream is closed or an I/O error occurs
     * @throws NullPointerException    if {@code cbuf} is {@code null}
     * @throws IndexOutOfBoundsException if {@code off} or {@code len} are invalid
     */
//     @Override
//     public int read(char[] cbuf, int off, int len) throws IOException {
//         // ---- argument validation -------------------------------------------------
//         if (cbuf == null)
//             throw new NullPointerException("Destination buffer is null");
//         if (off < 0 || len < 0 || off + len > cbuf.length)
//             throw new IndexOutOfBoundsException("Offset/length out of bounds");
//         if (len == 0)
//             return 0;
//         // ---- stream‑closed check -------------------------------------------------
//         if (in == null)
//             throw new IOException("FastReader stream is closed");
//         int totalRead = 0;
//         // ---- 1) consume from push‑back buffer ------------------------------------
//         while (pushbackPosition > 0 && totalRead < len) {
//             cbuf[off + totalRead] = pushbackBuffer[--pushbackPosition];
//             totalRead++;
//         }
//         // ---- 2) read from the underlying buffered data ---------------------------
//         while (totalRead < len) {
//             // refill if buffer exhausted
//             if (position >= limit) {
//                 fill();
//                 // EOF handling
//                 if (// nothing more to read
//                 limit == -1) {
//                     return totalRead == 0 ? -1 : totalRead;
//                 }
//             }
//             int toCopy = Math.min(limit - position, len - totalRead);
//             System.arraycopy(buf, position, cbuf, off + totalRead, toCopy);
//             position += toCopy;
//             totalRead += toCopy;
//         }
//         return totalRead;
//     }

    /**
     * Closes the underlying reader and marks this {@code FastReader} as closed.
     *
     * @throws IOException if an I/O error occurs
     */
//     @Override
//     public void close() throws IOException {
//         if (in != null) {
//             in.close();
//             in = null;
//         }
//     }
}