package com.cedarsoftware.util;

import java.io.IOException;
import java.io.StringReader;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FastReaderTest {

    /* --------------------------------------------------------------
     * Constructor validation
     * -------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectNonPositiveBufferSize() {
        new FastReader(new StringReader(""), 0, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectNegativePushbackSize() {
        new FastReader(new StringReader(""), 10, -1);
    }

    /* --------------------------------------------------------------
     * Simple single‑character reads and line/column tracking
     * -------------------------------------------------------------- */
    @Test
    public void readSingleCharactersUpdatesLineAndColumn() throws IOException {
        FastReader fr = new FastReader(new StringReader("abc"), 4, 2);

        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());

        int a = fr.read();
        assertEquals('a', a);
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        int b = fr.read();
        assertEquals('b', b);
        assertEquals(1, fr.getLine());
        assertEquals(2, fr.getCol());

        int c = fr.read();
        assertEquals('c', c);
        assertEquals(1, fr.getLine());
        assertEquals(3, fr.getCol());

        assertEquals(-1, fr.read()); // EOF
    }

    @Test
    public void readHandlesNewLineAndUpdatesLineAndColumn() throws IOException {
        FastReader fr = new FastReader(new StringReader("a\nb"), 2, 2);

        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());

        assertEquals('a', fr.read());          // col = 1
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        assertEquals('\n', fr.read());         // line = 2, col = 0
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        assertEquals('b', fr.read());           // col = 1 on line 2
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());
    }

    /* --------------------------------------------------------------
     * Pushback behaviour
     * -------------------------------------------------------------- */
    @Test
    public void pushbackCharIsReturnedOnNextReadAndAdjustsLineCol() throws IOException {
        FastReader fr = new FastReader(new StringReader("x\n"), 2, 2);

        // read 'x'
        assertEquals('x', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // pushback 'x'
        fr.pushback('x');
        // line/col should move back
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());

        // read again, should get the same 'x'
        assertEquals('x', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // read newline
        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        // pushback newline, line should decrement
        fr.pushback('\n');
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());

        // read newline again
        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());
    }

    @Test(expected = IOException.class)
    public void pushbackOverflowThrowsIOException() throws IOException {
        // pushback buffer size = 1, attempt to push back two chars
        FastReader fr = new FastReader(new StringReader(""), 2, 1);
        fr.pushback('a'); // ok
        fr.pushback('b'); // should overflow
    }

    /* --------------------------------------------------------------
     * Bulk read (char[] version) – normal flow
     * -------------------------------------------------------------- */
    @Test
    public void readIntoCharArrayReturnsCorrectDataAndCounts() throws IOException {
        String data = "HelloWorld";
        FastReader fr = new FastReader(new StringReader(data), 5, 3);
        char[] buf = new char[20];
        int read = fr.read(buf, 2, 8); // read 8 chars into buf starting at offset 2

        assertEquals(8, read);
        assertEquals('H', buf[2]);
        assertEquals('e', buf[3]);
        assertEquals('l', buf[4]);
        assertEquals('l', buf[5]);
        assertEquals('o', buf[6]);
        assertEquals('W', buf[7]);
        assertEquals('o', buf[8]);
        assertEquals('r', buf[9]);

        // after reading 8 chars, line should still be 1, col should be 8
        assertEquals(1, fr.getLine());
        assertEquals(8, fr.getCol());

        // read remaining 2 chars
        int read2 = fr.read(buf, 0, 2);
        assertEquals(2, read2);
        assertEquals('l', buf[0]);
        assertEquals('d', buf[1]);
        assertEquals(1, fr.getLine());
        assertEquals(10, fr.getCol());

        // EOF
        assertEquals(-1, fr.read(buf, 0, 1));
    }

    @Test
    public void readIntoCharArrayPrefersPushbackDataFirst() throws IOException {
        FastReader fr = new FastReader(new StringReader("XYZ"), 2, 3);
        // push back three characters in reverse order (as pushback works LIFO)
        fr.pushback('C');
        fr.pushback('B');
        fr.pushback('A'); // now pushback buffer holds "A B C" (A will be read first)

        char[] out = new char[5];
        int count = fr.read(out, 0, 5);
        // Expect 3 pushback chars then first two chars from underlying stream ("X","Y")
        assertEquals(5, count);
        assertArrayEquals(new char[]{'A', 'B', 'C', 'X', 'Y'}, out);
        // line/col after reading 5 chars (no newlines) -> col = 5
        assertEquals(1, fr.getLine());
        assertEquals(5, fr.getCol());
    }

    /* --------------------------------------------------------------
     * Close behaviour
     * -------------------------------------------------------------- */
    @Test
    public void closeMakesReaderUnavailableAndIsIdempotent() throws IOException {
        FastReader fr = new FastReader(new StringReader("data"), 4, 2);
        fr.close(); // first close – should succeed
        // second close should be a no‑op, not throw
        fr.close();

        try {
            fr.read();
            fail("Expected IOException after close");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("FastReader stream is closed"));
        }
    }

    /* --------------------------------------------------------------
     * getLastSnippet – reflects characters currently in internal buffer
     * -------------------------------------------------------------- */
    @Test
    public void getLastSnippetReflectsBufferContentBeforeRefill() throws IOException {
        // buffer size 4, source longer than 4 to force a refill
        FastReader fr = new FastReader(new StringReader("ABCDEFGHIJ"), 4, 2);

        // read first three chars – they stay in the first buffer
        assertEquals('A', fr.read());
        assertEquals('B', fr.read());
        assertEquals('C', fr.read());

        // At this point position == 3, limit == 4 (still same buffer)
        String snippet = fr.getLastSnippet();
        assertEquals("ABC", snippet);

        // read fourth char – buffer now full, position will become 4
        assertEquals('D', fr.read());

        // Next read triggers refill; after refill position resets to 0
        assertEquals('E', fr.read()); // refill happened here

        // After refill, getLastSnippet should contain the characters that are
        // currently in the *new* buffer up to the current position (just 'E')
        String snippetAfterRefill = fr.getLastSnippet();
        assertEquals("E", snippetAfterRefill);
    }

    /* --------------------------------------------------------------
     * Edge case: read(char[], off, len) returns -1 when stream is empty
     * -------------------------------------------------------------- */
    @Test
    public void readCharArrayReturnsMinusOneWhenAtEofAndNoDataRead() throws IOException {
        FastReader fr = new FastReader(new StringReader(""), 4, 2);
        char[] buf = new char[10];
        int result = fr.read(buf, 0, 5);
        assertEquals(-1, result);
    }

    /* --------------------------------------------------------------
     * Verify that line/col are correctly maintained across mixed operations
     * -------------------------------------------------------------- */
    @Test
    public void mixedReadPushbackAndArrayReadMaintainLineAndColumn() throws IOException {
        String data = "12\n34\n5";
        FastReader fr = new FastReader(new StringReader(data), 3, 3);

        // read "1","2","\n"
        assertEquals('1', fr.read());
        assertEquals('2', fr.read());
        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        // push back 'X' (non‑newline) and then newline
        fr.pushback('X');
        fr.pushback('\n'); // line should decrement back to 1
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());

        // now read into array of size 4 – should get '\n','X','3','4'
        char[] out = new char[4];
        int cnt = fr.read(out, 0, 4);
        assertEquals(4, cnt);
        assertArrayEquals(new char[]{'\n', 'X', '3', '4'}, out);

        // after reading newline again line becomes 2
        assertEquals(2, fr.getLine());
        // col after reading X,3,4 -> 3
        assertEquals(3, fr.getCol());

        // read remaining chars normally
        assertEquals('\n', fr.read()); // line 3, col 0
        assertEquals('5', fr.read());   // line 3, col 1
        assertEquals(3, fr.getLine());
        assertEquals(1, fr.getCol());
    }
}
