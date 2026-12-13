package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.StringReader;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.Reader;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FastReader_read_2_Test {

    private FastReader fastReader;

    @BeforeEach
    void setupBeforeEach() {
        // Individual tests will create their own FastReader instances.
        fastReader = null;
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (fastReader != null) {
            fastReader.close();
        }
    }

    private static Stream<Arguments> normalReadProvider() {
        return Stream.of(// whole‑content read
        Arguments.of("HelloWorld", new char[10], 0, 5, "Read first 5 chars", 5, "Hello"), // offset read
        Arguments.of("HelloWorld", new char[10], 2, 3, "Read 3 chars starting at offset 2", 3, "Hel"));
    }

    @Test
    void testReadWholeContentIntoArray() throws IOException {
        fastReader = new FastReader(new StringReader("hello"));
        char[] buf = new char[5];
        int read = fastReader.read(buf, 0, 5);
        assertEquals(5, read, "Should read exactly 5 characters");
        assertArrayEquals(new char[] { 'h', 'e', 'l', 'l', 'o' }, buf);
    }

    @Test
    void testReadWithOffsetAndLength() throws IOException {
        fastReader = new FastReader(new StringReader("world"));
        char[] buf = new char[10];
        // pre‑fill with sentinel values
        for (int i = 0; i < buf.length; i++) {
            buf[i] = '*';
        }
        int read = fastReader.read(buf, 2, 5);
        assertEquals(5, read);
        assertEquals('*', buf[0]);
        assertEquals('*', buf[1]);
        assertEquals('w', buf[2]);
        assertEquals('o', buf[3]);
        assertEquals('r', buf[4]);
        assertEquals('l', buf[5]);
        assertEquals('d', buf[6]);
        assertEquals('*', buf[7]);
        assertEquals('*', buf[8]);
        assertEquals('*', buf[9]);
    }

    @Test
    void testReadUsesPushbackBufferFirst() throws IOException {
        fastReader = new FastReader(new StringReader("abc"));
        // push back a character; default pushback buffer size is 16
        fastReader.pushback('X');
        char[] buf = new char[3];
        int read = fastReader.read(buf, 0, 3);
        assertEquals(3, read);
        // The first character should be the one we pushed back
        assertEquals('X', buf[0]);
        // Followed by the first two characters from the underlying reader
        assertEquals('a', buf[1]);
        assertEquals('b', buf[2]);
    }

    @Test
    void testReadFromClosedReaderThrowsIOException() throws IOException {
        fastReader = new FastReader(new StringReader("test"));
        fastReader.close();
        char[] buf = new char[1];
        assertThrows(IOException.class, () -> fastReader.read(buf, 0, 1));
    }

    @Test
    void testReadReturnsMinusOneWhenAtEof() throws IOException {
        fastReader = new FastReader(new StringReader(""));
        char[] buf = new char[10];
        int read = fastReader.read(buf, 0, 10);
        assertEquals(-1, read, "Reading from an empty source should return -1");
    }

    @Test
    void testReadZeroLengthReturnsZero() throws IOException {
        fastReader = new FastReader(new StringReader("any"));
        char[] buf = new char[5];
        int read = fastReader.read(buf, 0, 0);
        assertEquals(0, read, "Reading zero characters should return 0");
        // Buffer must remain unchanged (default char value)
        for (char c : buf) {
            assertEquals('\u0000', c);
        }
    }

    @Test
    void testReadWithInvalidOffsetOrLengthThrowsException() throws IOException {
        fastReader = new FastReader(new StringReader("data"));
        char[] buf = new char[4];
        // offset < 0
        assertThrows(IndexOutOfBoundsException.class, () -> fastReader.read(buf, -1, 2));
        // length < 0
        assertThrows(IndexOutOfBoundsException.class, () -> fastReader.read(buf, 0, -2));
        // offset + length exceeds array size
        assertThrows(IndexOutOfBoundsException.class, () -> fastReader.read(buf, 2, 3));
    }

    /**
     * Parameterized normal‑read tests without any push‑back data.
     *
     * <p>Two scenarios are covered:
     * <ul>
     *   <li>reading the first 5 characters of "HelloWorld"</li>
     *   <li>reading 3 characters with a non‑zero offset</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("normalReadProvider")
    void testNormalReadWithoutPushback(String source, char[] dest, int off, int len, String description, int expectedRead, String expectedString) throws IOException {
        fastReader = new FastReader(new StringReader(source));
        int actualRead = fastReader.read(dest, off, len);
        assertEquals(expectedRead, actualRead, "Number of characters read");
        // Build a string from the relevant part of the destination buffer
        String actual = new String(dest, off, actualRead);
        assertEquals(expectedString, actual, description);
    }

    /**
     * Push‑back buffer contains more characters than the requested length.
     * The method must return only from the push‑back buffer.
     */
    @Test
    void testReadPushbackPartialConsume() throws IOException {
        fastReader = new FastReader(new StringReader("AB"));
        fastReader.pushback('x');
        fastReader.pushback('y');
        fastReader.pushback('z');
        char[] buf = new char[2];
        int read = fastReader.read(buf, 0, 2);
        assertEquals(2, read);
        assertArrayEquals(new char[] { 'x', 'y' }, buf);
        // Ensure the remaining push‑back character ('z') is still present
        char[] remainder = new char[1];
        int secondRead = fastReader.read(remainder, 0, 1);
        assertEquals(1, secondRead);
        assertEquals('z', remainder[0]);
    }

    /**
     * Push‑back buffer contains fewer characters than the requested length.
     * After draining the push‑back buffer the method must continue reading
     * from the underlying {@link Reader}.
     */
    @Test
    void testReadPushbackThenFillFromUnderlying() throws IOException {
        fastReader = new FastReader(new StringReader("HelloWorld"));
        fastReader.pushback('x');
        fastReader.pushback('y');
        fastReader.pushback('z');
        char[] buf = new char[8];
        int read = fastReader.read(buf, 0, 8);
        assertEquals(8, read);
        assertArrayEquals(new char[] { 'x', 'y', 'z', 'H', 'e', 'l', 'l', 'o' }, buf);
    }

    /**
     * Push‑back buffer fully satisfies the request; the underlying reader
     * is not touched.
     */
    @Test
    void testReadPushbackFullConsume() throws IOException {
        fastReader = new FastReader(new StringReader("AB"));
        fastReader.pushback('x');
        fastReader.pushback('y');
        fastReader.pushback('z');
        char[] buf = new char[5];
        int read = fastReader.read(buf, 0, 5);
        assertEquals(5, read);
        assertArrayEquals(new char[] { 'x', 'y', 'z', 'A', 'B' }, buf);
    }

    /**
     * EOF handling when there is no push‑back data.
     */
    @Test
    void testEofWithoutPushback() throws IOException {
        fastReader = new FastReader(new StringReader(""));
        char[] buf = new char[10];
        int read = fastReader.read(buf, 0, 10);
        assertEquals(-1, read, "EOF should be reported as -1");
    }

    /**
     * EOF handling when push‑back data remains after the underlying stream
     * has been exhausted.
     */
    @Test
    void testEofWithRemainingPushback() throws IOException {
        fastReader = new FastReader(new StringReader(""));
        fastReader.pushback('x');
        fastReader.pushback('y');
        fastReader.pushback('z');
        char[] buf = new char[4];
        int read = fastReader.read(buf, 0, 4);
        assertEquals(3, read, "Only the push‑back characters should be returned");
        assertArrayEquals(new char[] { 'x', 'y', 'z', '\u0000' }, buf);
    }

    /**
     * Passing a {@code null} destination buffer must result in a
     * {@link NullPointerException}.
     */
    @Test
    void testReadNullDestinationBuffer() throws IOException {
        fastReader = new FastReader(new StringReader("abc"));
        assertThrows(NullPointerException.class, () -> fastReader.read(null, 0, 1));
    }

    /**
     * Large read that forces the internal buffer to be filled multiple times.
     *
     * <p>The source string is 20 characters long; we request 15 characters.
     * The expected result is the first 15 characters.
     */
    @Test
    void testLargeReadSpanningMultipleFills() throws IOException {
        // 20 chars
        String source = "HelloWorldABCDEFGHIJ";
        fastReader = new FastReader(new StringReader(source));
        char[] buf = new char[15];
        int read = fastReader.read(buf, 0, 15);
        assertEquals(15, read);
        assertEquals("HelloWorldABCDE", new String(buf));
    }

    /**
     * The underlying {@link Reader} throws an {@link IOException} during a
     * {@code fill()} operation. The exception must be propagated unchanged.
     */
    @Test
    void testUnderlyingReaderIOExceptionIsPropagated() throws IOException {
        // Mock a Reader that throws on any read attempt
        Reader mockedReader = mock(Reader.class);
        when(mockedReader.read(any(char[].class), anyInt(), anyInt())).thenThrow(new IOException("underlying error"));
        fastReader = new FastReader(mockedReader);
        char[] buf = new char[5];
        IOException ex = assertThrows(IOException.class, () -> fastReader.read(buf, 0, 5));
        assertEquals("underlying error", ex.getMessage());
    }
}
