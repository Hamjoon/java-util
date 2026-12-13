package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FastReader_getCol_Test {

    private static final int BUFFER_SIZE = 16;

    private static final int PUSHBACK_BUFFER_SIZE = 8;

    private Reader underlyingReader;

    private FastReader fastReader;

    @BeforeEach
    void setupBeforeEach() {
        // Simple source text – we can reuse it for each test
        underlyingReader = new StringReader("Hello World!");
        fastReader = new FastReader(underlyingReader, BUFFER_SIZE, PUSHBACK_BUFFER_SIZE);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the FastReader (and its underlying Reader) are closed after each test
        fastReader.close();
    }

    @Test
    void getCol_initiallyZero() {
        // Given a freshly created FastReader
        // When we query the column
        int col = fastReader.getCol();
        // Then it should be 0
        assertEquals(0, col, "Initial column should be 0");
    }

    @Test
    void getCol_afterReadingSingleChar() throws IOException {
        // Given a FastReader positioned at the start of the stream
        // When we read a single character
        int ch = fastReader.read();
        assertNotEquals(-1, ch, "Should read a character");
        // Then the column should be incremented to 1
        assertEquals(1, fastReader.getCol(), "Column should be 1 after reading one character");
    }

    @Test
    void getCol_afterReadingMultipleChars() throws IOException {
        // Given a FastReader
        // When we read several characters
        int charsToRead = 5;
        for (int i = 0; i < charsToRead; i++) {
            int ch = fastReader.read();
            assertNotEquals(-1, ch, "Unexpected end of stream while reading");
        }
        // Then the column should reflect the number of characters read
        assertEquals(charsToRead, fastReader.getCol(), "Column should match number of characters read");
    }

    @Test
    void getCol_afterReadingWholeBufferAndBeyond() throws IOException {
        // Given a FastReader with a known buffer size
        // When we read more characters than the internal buffer size
        // 12 characters
        int totalChars = "Hello World!".length();
        for (int i = 0; i < totalChars; i++) {
            int ch = fastReader.read();
            assertNotEquals(-1, ch, "Unexpected end of stream while reading");
        }
        // Then the column should equal the total characters read
        assertEquals(totalChars, fastReader.getCol(), "Column should equal total characters read even across buffer refills");
    }

    @Test
    void getCol_afterReadReturnsEndOfStream() throws IOException {
        // Given a FastReader that will reach end of stream
        // When we consume the entire stream
        while (fastReader.read() != -1) {
            // consume
        }
        // Then getCol should equal the length of the source string
        assertEquals("Hello World!".length(), fastReader.getCol(), "Column should equal length of source after reaching end of stream");
    }

    /**
     * Group: Reading characters – parameterized to cover 1 and 3 reads.
     */
    @ParameterizedTest(name = "Reading {0} character(s) should set column to {0}")
    @ValueSource(ints = { 1, 3 })
    void getCol_readingMultipleCharacters_parameterized(int charsToRead) throws IOException {
        // Use a deterministic source containing at least 3 characters
        fastReader = new FastReader(new StringReader("abcde"), BUFFER_SIZE, PUSHBACK_BUFFER_SIZE);
        for (int i = 0; i < charsToRead; i++) {
            int ch = fastReader.read();
            assertNotEquals(-1, ch, "Unexpected EOF while reading");
        }
        assertEquals(charsToRead, fastReader.getCol(), "Column should equal number of characters read");
    }

    /**
     * Group: Newline handling.
     * The FastReader is expected to reset the column counter after a newline.
     */
    @Test
    void getCol_newlineResetsColumn_thenContinues() throws IOException {
        // Input contains a newline between 'b' and 'c'
        fastReader = new FastReader(new StringReader("ab\nc"), BUFFER_SIZE, PUSHBACK_BUFFER_SIZE);
        // read 'a' → col = 1
        assertEquals('a', fastReader.read());
        assertEquals(1, fastReader.getCol(), "After 'a' column should be 1");
        // read 'b' → col = 2
        assertEquals('b', fastReader.read());
        assertEquals(2, fastReader.getCol(), "After 'b' column should be 2");
        // read newline → column should reset to 0
        assertEquals('\n', fastReader.read());
        assertEquals(0, fastReader.getCol(), "After newline column should reset to 0");
        // read 'c' → column should become 1
        assertEquals('c', fastReader.read());
        assertEquals(1, fastReader.getCol(), "After 'c' column should be 1");
    }

    /**
     * Group: Pushback behavior – decrement column when pushing back a character.
     */
    @Test
    void getCol_pushbackDecrementsColumn() throws IOException {
        fastReader = new FastReader(new StringReader("ab"), BUFFER_SIZE, PUSHBACK_BUFFER_SIZE);
        // read 'a' → col = 1
        assertEquals('a', fastReader.read());
        // read 'b' → col = 2
        assertEquals('b', fastReader.read());
        assertEquals(2, fastReader.getCol(), "Column should be 2 after reading 'a' and 'b'");
        // pushback 'b' → column should decrement to 1
        fastReader.pushback('b');
        assertEquals(1, fastReader.getCol(), "Column should decrement to 1 after pushback");
    }

    /**
     * Group: Pushback behavior – column must stay at 0 after newline reset.
     */
    @Test
    void getCol_pushbackAfterNewlineDoesNotGoNegative() throws IOException {
        fastReader = new FastReader(new StringReader("a\n"), BUFFER_SIZE, PUSHBACK_BUFFER_SIZE);
        // read 'a' → col = 1
        assertEquals('a', fastReader.read());
        // read newline → col resets to 0
        assertEquals('\n', fastReader.read());
        assertEquals(0, fastReader.getCol(), "Column should be 0 after newline");
        // pushback any character (e.g., 'x') – column must remain 0
        fastReader.pushback('x');
        assertEquals(0, fastReader.getCol(), "Column should remain 0 after pushback following a newline reset");
    }

    /**
     * Group: EOF handling – column retains its value after EOF is returned.
     */
    @Test
    void getCol_retainsValueAfterEOF() throws IOException {
        fastReader = new FastReader(new StringReader("abc"), BUFFER_SIZE, PUSHBACK_BUFFER_SIZE);
        // read three characters
        assertEquals('a', fastReader.read());
        assertEquals('b', fastReader.read());
        assertEquals('c', fastReader.read());
        assertEquals(3, fastReader.getCol(), "Column should be 3 after reading 'abc'");
        // next read returns -1 (EOF)
        assertEquals(-1, fastReader.read(), "EOF should be indicated by -1");
        // column must stay at 3
        assertEquals(3, fastReader.getCol(), "Column should retain its value after EOF is encountered");
    }

    /**
     * Group: Close operation – closing does not reset column.
     */
    @Test
    void getCol_afterCloseKeepsLastValue() throws IOException {
        fastReader = new FastReader(new StringReader("ab"), BUFFER_SIZE, PUSHBACK_BUFFER_SIZE);
        // read two characters → column = 2
        assertEquals('a', fastReader.read());
        assertEquals('b', fastReader.read());
        assertEquals(2, fastReader.getCol(), "Column should be 2 after reading two chars");
        // close the reader
        fastReader.close();
        // getCol should still report 2
        assertEquals(2, fastReader.getCol(), "Column value should remain unchanged after close");
    }
}