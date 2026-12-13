package com.cedarsoftware.util;

import org.junit.Test;
import java.io.IOException;
import java.io.StringReader;
import static org.junit.Assert.*;

public class FastReaderTest {

    /** Helper to create a FastReader with small buffers for easier testing. */
    private FastReader newReader(String data) {
        return new FastReader(new StringReader(data), 4, 2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_invalidBufferSizes_throwsException() {
        new FastReader(new StringReader("abc"), 0, -1);
    }

    @Test
    public void read_singleCharacters_andLineColTracking() throws IOException {
        FastReader fr = newReader("a\nb");
        // read 'a'
        assertEquals('a', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // read newline
        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        // read 'b'
        assertEquals('b', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());

        // end of stream
        assertEquals(-1, fr.read());
    }

    @Test
    public void read_usingPushback_thenConsume() throws IOException {
        FastReader fr = newReader("xyz");
        // read first char
        assertEquals('x', fr.read());
        // push back 'x' and newline
        fr.pushback('x');
        fr.pushback('\n'); // this will decrement line and col

        // line should have been decremented by pushback of newline
        assertEquals(0, fr.getLine());
        // col decremented twice (once for newline, once for 'x')
        assertEquals(-2, fr.getCol());

        // now read again, should get newline first (LIFO)
        assertEquals('\n', fr.read());
        assertEquals(1, fr.getLine()); // newline moves line forward again
        assertEquals(0, fr.getCol());

        // then 'x'
        assertEquals('x', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // remaining 'y','z'
        assertEquals('y', fr.read());
        assertEquals('z', fr.read());
        assertEquals(-1, fr.read());
    }

    @Test(expected = IOException.class)
    public void pushback_overflow_throwsIOException() throws IOException {
        FastReader fr = newReader("ab");
        // pushback buffer size is 2, we can push back two chars
        fr.pushback('a');
        fr.pushback('b');
        // third push should overflow
        fr.pushback('c');
    }

    @Test
    public void readCharArray_readsFromPushbackAndUnderlying() throws IOException {
        FastReader fr = newReader("12345");
        // push back two chars
        fr.pushback('a');
        fr.pushback('b');

        char[] buf = new char[5];
        int read = fr.read(buf, 1, 4); // offset=1, len=4
        // should read 'b','a','1','2' into buf[1..4]
        assertEquals(4, read);
        assertEquals('\0', buf[0]); // untouched
        assertEquals('b', buf[1]);
        assertEquals('a', buf[2]);
        assertEquals('1', buf[3]);
        assertEquals('2', buf[4]);

        // next read should continue from underlying after '2'
        read = fr.read(buf, 0, 3);
        assertEquals(3, read);
        assertEquals('3', buf[0]);
        assertEquals('4', buf[1]);
        assertEquals('5', buf[2]);

        // end of stream
        assertEquals(-1, fr.read(buf, 0, 1));
    }

    @Test
    public void readCharArray_zeroLength_returnsZero() throws IOException {
        FastReader fr = newReader("abc");
        char[] buf = new char[10];
        int read = fr.read(buf, 0, 0);
        assertEquals(0, read);
    }

    @Test
    public void close_thenRead_throwsIOException() throws IOException {
        FastReader fr = newReader("data");
        fr.close();
        try {
            fr.read();
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertEquals("FastReader stream is closed.", e.getMessage());
        }
    }

    @Test
    public void getLastSnippet_reflectsBufferedContent() throws IOException {
        // buffer size 4; string longer than buffer to force multiple fills
        FastReader fr = newReader("abcdefgh");
        // read first three chars
        assertEquals('a', fr.read());
        assertEquals('b', fr.read());
        assertEquals('c', fr.read());

        // At this point position == 3, limit == 4 (first fill)
        String snippet = fr.getLastSnippet();
        assertEquals("abc", snippet);

        // read one more char to fill the buffer completely
        assertEquals('d', fr.read());
        snippet = fr.getLastSnippet();
        assertEquals("abcd", snippet);

        // read next char triggers new fill, position resets to 0
        assertEquals('e', fr.read());
        // getLastSnippet should now only contain chars up to current position in new buffer
        snippet = fr.getLastSnippet();
        assertEquals("e", snippet);
    }

    @Test
    public void lineAndColumn_afterMultipleNewlines_andPushback() throws IOException {
        FastReader fr = newReader("line1\nline2\nline3");
        // consume first line and newline
        for (int i = 0; i < 6; i++) { // "line1\n"
            fr.read();
        }
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        // push back newline and a character
        fr.pushback('\n');
        fr.pushback('X');

        // after pushback, line should be decremented
        assertEquals(1, fr.getLine());
        assertEquals(-2, fr.getCol()); // two pushes decrement col

        // read again: first the pushed back 'X'
        assertEquals('X', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(-1, fr.getCol());

        // then the pushed back newline
        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());
    }
}
