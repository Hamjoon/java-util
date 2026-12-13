package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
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
        return Stream.of(
                Arguments.of("HelloWorld", new char[10], 0, 5,
                        "Read first 5 chars", 5, "Hello"),
                Arguments.of("HelloWorld", new char[10], 2, 3,
                        "Read 3 chars starting at offset 2", 3, "Hel")
        );
    }

    @Test
    void testReadWholeContentIntoArray() throws IOException {
        fastReader = new FastReader(new StringReader("hello"));
        char[] buf = new char[5];
        int read = fastReader.read(buf, 0, 5);
        assertEquals(5, read, "Should read exactly 5 characters");
        assertArrayEquals(new char[]{'h', 'e', 'l', 'l', 'o'}, buf);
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
    void testNormalReadWithoutPushback(String source, char[] dest, int off, int len,
                                      String description, int expectedRead, String expectedString) throws IOException {
        fastReader = new FastReader(new StringReader(source));
        int actualRead = fastReader.read(dest, off, len);
        assertEquals(expectedRead, actualRead, "Number of characters read");
        // Build a string from the relevant part of the destination buffer
        String actual = new String(dest, off, actualRead);
        assertEquals(expectedString, actual, description);
    }

    @Test
    void testReadPushbackPartialConsume() throws IOException {
        fastReader = new FastReader(new StringReader("AB"));
        fastReader.pushback('x');
        fastReader.pushback('y');
        fastReader.pushback('z');
        char[] buf = new char[2];
        int read = fastReader.read(buf, 0, 2);
        assertEquals(2, read);
        assertArrayEquals(new char[]{'x', 'y'}, buf);
        // Ensure the remaining push‑back character ('z') is still present
        char[] remainder = new char[1];
        int secondRead = fastReader.read(remainder, 0, 1);
        assertEquals(1, secondRead);
        assertEquals('z', remainder[0]);
    }

    @Test
    void testReadPushbackThenFillFromUnderlying() throws IOException {
        fastReader = new FastReader(new StringReader("HelloWorld"));
        fastReader.pushback('x');
        fastReader.pushback('y');
        fastReader.pushback('z');
        char[] buf = new char[8];
        int read = fastReader.read(buf, 0, 8);
        assertEquals(8, read);
        assertArrayEquals(new char[]{'x', 'y', 'z', 'H', 'e', 'l', 'l', 'o'}, buf);
    }

    @Test
    void testReadPushbackFullConsume() throws IOException {
        fastReader = new FastReader(new StringReader("AB"));
        fastReader.pushback('x');
        fastReader.pushback('y');
        fastReader.pushback('z');
        char[] buf = new char[5];
        int read = fastReader.read(buf, 0, 5);
        assertEquals(5, read);
        assertArrayEquals(new char[]{'x', 'y', 'z', 'A', 'B'}, buf);
    }

    @Test
    void testEofWithoutPushback() throws IOException {
        fastReader = new FastReader(new StringReader(""));
        char[] buf = new char[10];
        int read = fastReader.read(buf, 0, 10);
        assertEquals(-1, read, "EOF should be reported as -1");
    }

    @Test
    void testEofWithRemainingPushback() throws IOException {
        fastReader = new FastReader(new StringReader(""));
        fastReader.pushback('x');
        fastReader.pushback('y');
        fastReader.pushback('z');
        char[] buf = new char[4];
        int read = fastReader.read(buf, 0, 4);
        assertEquals(3, read, "Only the push‑back characters should be returned");
        assertArrayEquals(new char[]{'x', 'y', 'z', '\u0000'}, buf);
    }

    @Test
    void testReadNullDestinationBuffer() throws IOException {
        fastReader = new FastReader(new StringReader("abc"));
        assertThrows(NullPointerException.class, () -> fastReader.read(null, 0, 1));
    }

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

    @Test
    void testUnderlyingReaderIOExceptionIsPropagated() throws IOException {
        // Mock a Reader that throws on any read attempt
        Reader mockedReader = mock(Reader.class);
        when(mockedReader.read(any(char[].class), anyInt(), anyInt()))
                .thenThrow(new IOException("underlying error"));
        fastReader = new FastReader(mockedReader);
        char[] buf = new char[5];
        IOException ex = assertThrows(IOException.class, () -> fastReader.read(buf, 0, 5));
        assertEquals("underlying error", ex.getMessage());
    }
}