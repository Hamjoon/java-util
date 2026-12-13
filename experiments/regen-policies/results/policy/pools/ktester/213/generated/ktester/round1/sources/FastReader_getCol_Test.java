package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.StringReader;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FastReader_getCol_Test {

    private FastReader fastReader;

    @BeforeEach
    void setupBeforeEach() {
        // Each test creates its own FastReader instance, but we initialise the field here
        // to guarantee a clean state for the @AfterEach cleanup.
        fastReader = null;
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (fastReader != null) {
            fastReader.close();
        }
    }

    /**
     * Helper that uses reflection to set the private {@code col} field.
     */
    private void setColViaReflection(FastReader fr, int value) throws Exception {
        Field f = FastReader.class.getDeclaredField("col");
        f.setAccessible(true);
        f.setInt(fr, value);
    }

    private static Stream<Arguments> reflectionStateProvider() {
        return Stream.of(Arguments.of(5), Arguments.of(-1), Arguments.of(123456));
    }

    @Test
    void initialColumnIsZero() {
        fastReader = new FastReader(new StringReader(""));
        assertEquals(0, fastReader.getCol(), "Column should be 0 before any read operation");
    }

    @Test
    void columnIncrementsWithEachNonNewlineChar() throws IOException {
        fastReader = new FastReader(new StringReader("abc"));
        assertEquals(0, fastReader.getCol());
        // reads 'a'
        fastReader.read();
        assertEquals(1, fastReader.getCol(), "Column after reading 'a'");
        // reads 'b'
        fastReader.read();
        assertEquals(2, fastReader.getCol(), "Column after reading 'b'");
        // reads 'c'
        fastReader.read();
        assertEquals(3, fastReader.getCol(), "Column after reading 'c'");
    }

    @Test
    void columnResetsAfterNewline() throws IOException {
        fastReader = new FastReader(new StringReader("ab\nc"));
        // read 'a'
        fastReader.read();
        assertEquals(1, fastReader.getCol());
        // read 'b'
        fastReader.read();
        assertEquals(2, fastReader.getCol());
        // read newline
        fastReader.read();
        // After a newline the column should be reset to 0
        assertEquals(0, fastReader.getCol(), "Column should reset to 0 after reading a newline");
        // read 'c' (first character on the new line)
        fastReader.read();
        assertEquals(1, fastReader.getCol(), "Column should be 1 for the first character after a newline");
    }

    @Test
    void columnHandlesCarriageReturnAndLineFeedCombination() throws IOException {
        // Some files use "\r\n" as line separator. Both characters should reset the column.
        fastReader = new FastReader(new StringReader("x\r\ny"));
        // 'x'
        fastReader.read();
        assertEquals(1, fastReader.getCol());
        // '\r'
        fastReader.read();
        assertEquals(0, fastReader.getCol(), "Column should reset after carriage return");
        // '\n'
        fastReader.read();
        assertEquals(0, fastReader.getCol(), "Column should stay reset after line feed following carriage return");
        // 'y'
        fastReader.read();
        assertEquals(1, fastReader.getCol(), "Column should be 1 for first character after CRLF sequence");
    }

    @Test
    void columnAfterMultipleLines() throws IOException {
        fastReader = new FastReader(new StringReader("12\n34\n56"));
        // line 1
        // '1'
        fastReader.read();
        // '2'
        fastReader.read();
        // '\n'
        fastReader.read();
        assertEquals(0, fastReader.getCol());
        // line 2
        // '3'
        fastReader.read();
        // '4'
        fastReader.read();
        // '\n'
        fastReader.read();
        assertEquals(0, fastReader.getCol());
        // line 3
        // '5'
        fastReader.read();
        assertEquals(1, fastReader.getCol());
        // '6'
        fastReader.read();
        assertEquals(2, fastReader.getCol());
    }

    @Test
    void columnUnchangedWhenReadingEndOfStream() throws IOException {
        fastReader = new FastReader(new StringReader("z"));
        // 'z'
        fastReader.read();
        assertEquals(1, fastReader.getCol());
        // End of stream
        int eof = fastReader.read();
        assertEquals(-1, eof);
        // Column should stay at the value after the last successful read
        assertEquals(1, fastReader.getCol(), "Column should not change after reaching end of stream");
    }

    @ParameterizedTest(name = "{index}: set col to {0} → expect getCol() = {0}")
    @MethodSource("reflectionStateProvider")
    void reflectionBasedStateManipulation(int colValue) throws Exception {
        fastReader = new FastReader(new StringReader("ignored"));
        setColViaReflection(fastReader, colValue);
        assertEquals(colValue, fastReader.getCol(), "getCol() must return the exact value set via reflection");
    }

    @Test
    void columnAfterReadingSimpleString() throws IOException {
        fastReader = new FastReader(new StringReader("abc"));
        // read whole string using read(char[],off,len)
        char[] buf = new char[3];
        int read = fastReader.read(buf, 0, 3);
        assertEquals(3, read);
        assertEquals(3, fastReader.getCol(), "Column should equal number of characters read (3)");
    }

    @Test
    void columnAfterReadingStringWithNewline() throws IOException {
        fastReader = new FastReader(new StringReader("a\nbc"));
        // read all characters one‑by‑one
        // 'a' -> col 1
        fastReader.read();
        // '\n' -> col reset 0
        fastReader.read();
        // 'b' -> col 1
        fastReader.read();
        // 'c' -> col 2
        fastReader.read();
        assertEquals(2, fastReader.getCol(), "After a newline the column should reflect characters after it");
    }

    @Test
    void columnAfterEmptyInput() throws IOException {
        fastReader = new FastReader(new StringReader(""));
        // no read performed
        assertEquals(0, fastReader.getCol(), "Reading from an empty source must leave column at 0");
    }

    @Test
    void columnAfterOnlyNewline() throws IOException {
        fastReader = new FastReader(new StringReader("\n"));
        // '\n' resets column
        fastReader.read();
        assertEquals(0, fastReader.getCol(), "A solitary line‑feed should leave column at 0 after consumption");
    }

    @Test
    void columnAfterWindowsLineBreak() throws IOException {
        fastReader = new FastReader(new StringReader("\r\nabc"));
        // '\r' resets column
        fastReader.read();
        // '\n' keeps column at 0
        fastReader.read();
        // 'a' -> 1
        fastReader.read();
        // 'b' -> 2
        fastReader.read();
        // 'c' -> 3
        fastReader.read();
        assertEquals(3, fastReader.getCol(), "CR‑LF should be treated as a single line break; subsequent chars count normally");
    }

    @Test
    void columnAfterMultipleLinesComplex() throws IOException {
        fastReader = new FastReader(new StringReader("ab\nc\nde"));
        // line 1
        // a
        fastReader.read();
        // b
        fastReader.read();
        // \n -> reset
        fastReader.read();
        // line 2
        // c
        fastReader.read();
        // \n -> reset
        fastReader.read();
        // line 3
        // d
        fastReader.read();
        // e
        fastReader.read();
        assertEquals(2, fastReader.getCol(), "Final column should be length of last line ('de' → 2)");
    }

    @Test
    void columnAfterPushbackOperation() throws IOException {
        fastReader = new FastReader(new StringReader("xyz"));
        // reads 'x' → col 1
        fastReader.read();
        assertEquals(1, fastReader.getCol());
        // should decrement column
        fastReader.pushback('x');
        assertEquals(0, fastReader.getCol(), "After pushing back the previously read character column must decrement");
    }

    @Test
    void columnAfterBulkReadWithOffsetAndLength() throws IOException {
        fastReader = new FastReader(new StringReader("abcdef"));
        char[] buf = new char[10];
        // reads 'a','b','c'
        int read = fastReader.read(buf, 2, 3);
        assertEquals(3, read);
        assertEquals(3, fastReader.getCol(), "Column must increase by the number of characters actually read (len = 3)");
    }

    @Test
    void columnAfterZeroLengthRead() throws IOException {
        fastReader = new FastReader(new StringReader("xyz"));
        char[] buf = new char[5];
        int read = fastReader.read(buf, 0, 0);
        assertEquals(0, read);
        assertEquals(0, fastReader.getCol(), "Zero‑length read must not affect column counter");
    }

    @Test
    void columnAfterEofRead() throws IOException {
        fastReader = new FastReader(new StringReader("hi"));
        // h -> col 1
        fastReader.read();
        // i -> col 2
        fastReader.read();
        assertEquals(2, fastReader.getCol());
        // -1
        int eof = fastReader.read();
        assertEquals(-1, eof);
        assertEquals(2, fastReader.getCol(), "Column should stay unchanged after EOF");
    }

    @Test
    void columnAfterUnicodeSurrogatePair() throws IOException {
        // Emoji 😀 is two UTF‑16 code units (high surrogate + low surrogate)
        fastReader = new FastReader(new StringReader("😀"));
        // high surrogate
        fastReader.read();
        // low surrogate
        fastReader.read();
        assertEquals(2, fastReader.getCol(), "Surrogate pair should be counted as two column steps");
    }

    @Test
    void columnAfterTabCharacter() throws IOException {
        fastReader = new FastReader(new StringReader("\tabc"));
        // '\t' -> column 1
        fastReader.read();
        // 'a' -> 2
        fastReader.read();
        // 'b' -> 3
        fastReader.read();
        // 'c' -> 4
        fastReader.read();
        assertEquals(4, fastReader.getCol(), "Tab is treated as a single column step");
    }

    @Test
    void columnAfterCarriageReturnOnly() throws IOException {
        fastReader = new FastReader(new StringReader("\rabc"));
        // '\r' resets column to 0
        fastReader.read();
        assertEquals(0, fastReader.getCol());
        // 'a' -> 1
        fastReader.read();
        // 'b' -> 2
        fastReader.read();
        // 'c' -> 3
        fastReader.read();
        assertEquals(3, fastReader.getCol(), "After a solitary CR the following characters should count normally");
    }
}
