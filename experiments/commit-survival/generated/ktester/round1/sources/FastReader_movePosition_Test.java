package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.Reader;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FastReader_movePosition_Test {

    /**
     * A mock {@link Reader} used only to satisfy the {@link FastReader} constructor.
     */
    @Mock
    private Reader mockReader;

    /**
     * Concrete test subclass exposing the protected method.
     */
    private TestFastReader fastReader;

    /**
     * Size values used for the FastReader buffers – they are irrelevant for the movePosition tests.
     */
    private static final int BUFFER_SIZE = 16;

    private static final int PUSHBACK_BUFFER_SIZE = 4;

    /**
     * Minimal concrete subclass exposing the protected {@code movePosition} method.
     */
    private static class TestFastReader extends FastReader {

        TestFastReader(Reader in, int bufferSize, int pushbackBufferSize) {
            super(in, bufferSize, pushbackBufferSize);
        }

        /**
         * Public wrapper used by the test cases.
         */
        void callMovePosition(char ch) {
            movePosition(ch);
        }

        // The abstract methods from Reader must be implemented, but they are not used in these tests.
        @Override
        public int read(char[] cbuf, int off, int len) {
            return -1;
        }

        @Override
        public void close() throws IOException {
            // No real resources to close in the test scenario.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        fastReader = new TestFastReader(mockReader, BUFFER_SIZE, PUSHBACK_BUFFER_SIZE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the FastReader is closed after each test to release any underlying resources.
        try {
            fastReader.close();
        } catch (IOException ignored) {
            // Ignored – the mock does not actually hold resources.
        }
    }

    private static Stream<Arguments> singleCharProvider() {
        return Stream.of(// regular character
        Arguments.of('a', 1, 1), // newline (0x0A)
        Arguments.of('\n', 2, 0), // null character (0x00) – treated like any non‑newline
        Arguments.of('\0', 1, 1), // carriage return (0x0D) – not the newline used by movePosition
        Arguments.of('\r', 1, 1));
    }

    private static Stream<Arguments> sequenceProvider() {
        return Stream.of(// two regular characters
        Arguments.of("ab", 1, 2), // regular char followed by newline
        Arguments.of("x\n", 2, 0), // two newlines in a row
        Arguments.of("\n\n", 3, 0), // three chars, newline, two chars
        Arguments.of("abc\nde", 2, 2), // mixed CR + LF
        Arguments.of("\r\n", 2, 0), // LF + CR
        Arguments.of("\n\r", 2, 1), // CR CR LF
        Arguments.of("\r\r\n", 2, 0));
    }

    /**
     * Returns a printable representation of a character for error messages.
     */
    private static String printable(char ch) {
        switch(ch) {
            case '\n':
                return "\\n";
            case '\r':
                return "\\r";
            case '\0':
                return "\\0";
            default:
                return Character.toString(ch);
        }
    }

    /**
     * Escapes control characters in a string for readable messages.
     */
    private static String escape(String s) {
        return s.replace("\n", "\\n").replace("\r", "\\r").replace("\0", "\\0");
    }

    @Test
    void movePosition_withNewlineIncrementsLineAndResetsColumn() {
        // Arrange: start at line 1, column 0 (default state)
        assertEquals(1, fastReader.getLine(), "Initial line should be 1");
        assertEquals(0, fastReader.getCol(), "Initial column should be 0");
        // Act: feed a newline character (0x0a)
        fastReader.callMovePosition('\n');
        // Assert: line should be incremented, column reset to 0
        assertEquals(2, fastReader.getLine(), "Line should be incremented after newline");
        assertEquals(0, fastReader.getCol(), "Column should be reset to 0 after newline");
    }

    @Test
    void movePosition_withRegularCharacterIncrementsColumnOnly() {
        // Arrange: start at line 1, column 0
        assertEquals(1, fastReader.getLine());
        assertEquals(0, fastReader.getCol());
        // Act: feed a regular character, e.g., 'a'
        fastReader.callMovePosition('a');
        // Assert: line unchanged, column incremented
        assertEquals(1, fastReader.getLine(), "Line should remain unchanged for non‑newline characters");
        assertEquals(1, fastReader.getCol(), "Column should be incremented for non‑newline characters");
    }

    @Test
    void movePosition_multipleCallsMaintainCorrectState() {
        // Arrange: start fresh
        assertEquals(1, fastReader.getLine());
        assertEquals(0, fastReader.getCol());
        // Act: sequence "a b \\n c"
        // col = 1
        fastReader.callMovePosition('a');
        // col = 2
        fastReader.callMovePosition('b');
        // line = 2, col = 0
        fastReader.callMovePosition('\n');
        // col = 1
        fastReader.callMovePosition('c');
        // Assert: final state should be line 2, column 1
        assertEquals(2, fastReader.getLine(), "After one newline the line should be 2");
        assertEquals(1, fastReader.getCol(), "Column should reflect characters after the newline");
    }

    /**
     * Tests single‑character inputs against the expected line/column state.
     *
     * @param ch            the character fed to {@code movePosition}
     * @param expectedLine  line number expected after processing {@code ch}
     * @param expectedCol   column number expected after processing {@code ch}
     */
    @ParameterizedTest(name = "[{index}] char=''{0}'' → line={1}, col={2}")
    @MethodSource("singleCharProvider")
    void movePosition_singleCharacter(char ch, int expectedLine, int expectedCol) {
        // Act
        fastReader.callMovePosition(ch);
        // Assert
        assertEquals(expectedLine, fastReader.getLine(), () -> "After character '" + printable(ch) + "' line should be " + expectedLine);
        assertEquals(expectedCol, fastReader.getCol(), () -> "After character '" + printable(ch) + "' column should be " + expectedCol);
    }

    /**
     * Feeds an entire {@code String} sequence to {@code movePosition},
     * character by character, and then verifies the final line/column.
     *
     * @param sequence      the character sequence to process
     * @param expectedLine  line number expected after processing the whole sequence
     * @param expectedCol   column number expected after processing the whole sequence
     */
    @ParameterizedTest(name = "[{index}] sequence=\"{0}\" → line={1}, col={2}")
    @MethodSource("sequenceProvider")
    void movePosition_sequence(String sequence, int expectedLine, int expectedCol) {
        // Act – feed each character in order
        for (char ch : sequence.toCharArray()) {
            fastReader.callMovePosition(ch);
        }
        // Assert
        assertEquals(expectedLine, fastReader.getLine(), () -> "After sequence \"" + escape(sequence) + "\" line should be " + expectedLine);
        assertEquals(expectedCol, fastReader.getCol(), () -> "After sequence \"" + escape(sequence) + "\" column should be " + expectedCol);
    }
}
