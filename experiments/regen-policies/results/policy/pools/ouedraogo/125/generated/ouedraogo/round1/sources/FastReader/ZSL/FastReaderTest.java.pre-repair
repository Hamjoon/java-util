package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FastReaderTest {

    private static final int DEFAULT_BUFFER_SIZE = 4;
    private static final int DEFAULT_PUSHBACK_SIZE = 2;

    private FastReader createReader(String data) {
        return new FastReader(new StringReader(data), DEFAULT_BUFFER_SIZE, DEFAULT_PUSHBACK_SIZE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectNonPositiveBufferSize() {
        new FastReader(new StringReader("test"), 0, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectNegativePushbackSize() {
        new FastReader(new StringReader("test"), 4, -1);
    }

    @Test
    public void readSingleCharactersAndTrackLineCol() throws IOException {
        FastReader fr = createReader("abc");
        assertEquals(1, fr.getLine());
        assertEquals(0, fr.getCol());

        int ch1 = fr.read();
        assertEquals('a', ch1);
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        int ch2 = fr.read();
        assertEquals('b', ch2);
        assertEquals(1, fr.getLine());
        assertEquals(2, fr.getCol());

        int ch3 = fr.read();
        assertEquals('c', ch3);
        assertEquals(1, fr.getLine());
        assertEquals(3, fr.getCol());

        int eof = fr.read();
        assertEquals(-1, eof);
    }

    @Test
    public void readHandlesNewLineAndUpdatesLineCol() throws IOException {
        FastReader fr = createReader("x\ny");
        assertEquals('x', fr.read()); // col =1
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        assertEquals('\n', fr.read()); // line becomes 2, col reset to 0
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        assertEquals('y', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(1, fr.getCol());
    }

    @Test
    public void pushbackSingleCharacterRestoresState() throws IOException {
        FastReader fr = createReader("AB");
        assertEquals('A', fr.read()); // col=1
        assertEquals('B', fr.read()); // col=2

        // push back 'B'
        fr.pushback('B');
        // after pushback, line unchanged, col decremented
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());

        // read again should give 'B'
        assertEquals('B', fr.read());
        assertEquals(1, fr.getLine());
        assertEquals(2, fr.getCol());
    }

    @Test
    public void pushbackNewLineDecrementsLine() throws IOException {
        FastReader fr = createReader("a\nb");
        fr.read(); // 'a' col=1
        fr.read(); // '\n' line=2 col=0
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());

        // pushback newline
        fr.pushback('\n');
        // line should go back to 1, col becomes -1 (as per implementation)
        assertEquals(1, fr.getLine());
        assertEquals(-1, fr.getCol());

        // read again should give newline and restore proper line/col
        assertEquals('\n', fr.read());
        assertEquals(2, fr.getLine());
        assertEquals(0, fr.getCol());
    }

    @Test(expected = IOException.class)
    public void pushbackOverflowThrowsIOException() throws IOException {
        FastReader fr = new FastReader(new StringReader("x"), 2, 1); // pushback size =1
        fr.read(); // consume 'x'
        fr.pushback('x'); // ok, buffer now full
        // second pushback should overflow
        fr.pushback('y');
    }

    @Test
    public void readIntoCharArrayUsesPushbackFirst() throws IOException {
        FastReader fr = createReader("12345");
        // read first two chars normally
        assertEquals('1', fr.read());
        assertEquals('2', fr.read());

        // push back both chars
        fr.pushback('2');
        fr.pushback('1');

        char[] buf = new char[5];
        int read = fr.read(buf, 0, 5);
        assertEquals(5, read);
        // Expect pushback chars first, then the remaining three chars from underlying stream
        assertArrayEquals(new char[]{'1', '2', '3', '4', '5'}, buf);
        // After reading all, line/col should be 5
        assertEquals(1, fr.getLine());
        assertEquals(5, fr.getCol());
    }

    @Test
    public void readCharArrayHandlesMultipleFillsAndOffsets() throws IOException {
        // bufferSize = 3 forces at least two fills for a 7‑character string
        FastReader fr = new FastReader(new StringReader("ABCDEFG"), 3, 2);
        char[] target = new char[10];
        // leave first two slots unused to test offset handling
        int read = fr.read(target, 2, 7);
        assertEquals(7, read);
        assertArrayEquals(
                new char[]{0,0,'A','B','C','D','E','F','G',0},
                target);
        // Verify line/col after reading 7 chars
        assertEquals(1, fr.getLine());
        assertEquals(7, fr.getCol());
    }

    @Test
    public void readCharArrayReturnsMinusOneWhenStreamEmpty() throws IOException {
        FastReader fr = createReader("");
        char[] buf = new char[5];
        int result = fr.read(buf, 0, 5);
        assertEquals(-1, result);
    }

    @Test
    public void closePreventsFurtherReading() throws IOException {
        FastReader fr = createReader("data");
        fr.close();
        try {
            fr.read();
            fail("Expected IOException after close");
        } catch (IOException expected) {
            assertThat(expected.getMessage(), containsString("closed"));
        }
    }

    @Test
    public void getLastSnippetReflectsBufferContent() throws IOException {
        // Buffer large enough to hold whole string
        FastReader fr = new FastReader(new StringReader("hello"), 10, 2);
        // read three characters
        assertEquals('h', fr.read());
        assertEquals('e', fr.read());
        assertEquals('l', fr.read());
        // getLastSnippet should contain characters up to current position in internal buffer
        String snippet = fr.getLastSnippet();
        // Since we have not exhausted the internal buffer, snippet should be "hel"
        assertEquals("hel", snippet);
    }

    @Test
    public void getLineAndColInitiallyZeroAndOne() throws IOException {
        FastReader fr = createReader("z");
        assertEquals(1, fr.getLine()); // line starts at 1
        assertEquals(0, fr.getCol()); // column starts at 0 before any read
        fr.read();
        assertEquals(1, fr.getLine());
        assertEquals(1, fr.getCol());
    }

    @Test
    public void multiplePushbacksAndReadsMaintainCorrectState() throws IOException {
        FastReader fr = createReader("ab\ncd");
        assertEquals('a', fr.read()); // col=1
        assertEquals('b', fr.read()); // col=2
        assertEquals('\n', fr.read()); // line=2 col=0
        assertEquals('c', fr.read()); // col=1 line=2

        // push back 'c' and newline
        fr.pushback('c');
        fr.pushback('\n');

        // after pushback newline, line should be 1, col -1
        assertEquals(1, fr.getLine());
        assertEquals(-1, fr.getCol());

        // read again: newline first, then 'c', then 'd'
        assertEquals('\n', fr.read()); // restores line=2 col=0
        assertEquals('c', fr.read()); // col=1 line=2
        assertEquals('d', fr.read()); // col=2 line=2

        assertEquals(2, fr.getLine());
        assertEquals(2, fr.getCol());
    }
}
