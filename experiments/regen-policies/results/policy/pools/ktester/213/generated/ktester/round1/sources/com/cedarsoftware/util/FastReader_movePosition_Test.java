package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.io.IOException;
import java.io.StringReader;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// kept to match the provided template; not used here
@ExtendWith(MockitoExtension.class)
class FastReader_movePosition_Test {

    private TestableFastReader fastReader;

    /**
     * Simple subclass that makes {@code movePosition} accessible for testing.
     */
    private static class TestableFastReader extends FastReader {

        TestableFastReader() {
            super(new java.io.StringReader(""));
        }

        /**
         * Delegates to the protected method in the superclass.
         */
        void callMovePosition(char ch) {
            movePosition(ch);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        fastReader = new TestableFastReader();
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (fastReader != null) {
            fastReader.close();
        }
    }

    private static Stream<Arguments> lineAndColumnTrackingCases() {
        return Stream.of(// {'input': [{'parameter': 'ch', 'value': "'a'"}], 'expected': 'line = 1, col = 1'}
        Arguments.of("a", 1, 1, "single regular character"), // {'input': [{'parameter': 'ch', 'value': "'\\n'"}], 'expected': 'line = 2, col = 0'}
        Arguments.of("\n", 2, 0, "single newline character"), // {'input': [{'parameter': 'ch', 'value': "'x'"}, {'parameter': 'ch', 'value': "'y'"}, {'parameter': 'ch', 'value': "'\\n'"}, {'parameter': 'ch', 'value': "'z'"}], 'expected': 'line = 2, col = 1'}
        Arguments.of("xy\nz", 2, 1, "two chars, newline, then another char"), // {'input': [{'parameter': 'ch', 'value': "'\\r'"}], 'expected': 'line = 1, col = 1'}
        Arguments.of("\r", 1, 1, "single carriage return"));
    }

    private static Stream<Arguments> multipleConsecutiveNewlinesCases() {
        return Stream.of(// two newlines in a row
        Arguments.of("\n\n", 3, 0, "two consecutive newlines"));
    }

    private static Stream<Arguments> severalNormalCharactersCases() {
        return Stream.of(// three normal characters
        Arguments.of("abc", 1, 3, "three consecutive regular characters"));
    }

    private static Stream<Arguments> nullCharacterCases() {
        return Stream.of(Arguments.of("\0", 1, 1, "null character (U+0000)"));
    }

    private static Stream<Arguments> unicodeNonAsciiCases() {
        return Stream.of(// é (U+00E9)
        Arguments.of("\u00E9", 1, 1, "Unicode character é"));
    }

    private static Stream<Arguments> mixedNewlinesAndCharsCases() {
        return Stream.of(// newline, 'x', newline, 'y', 'z' -> line 3, col 2
        Arguments.of("\nx\nyz", 3, 2, "newline, x, newline, y, z"));
    }

    private static Stream<Arguments> crThenLfCases() {
        return Stream.of(// '\r' then '\n'
        Arguments.of("\r\n", 2, 0, "carriage return followed by newline"));
    }

    private static Stream<Arguments> lfThenCrCases() {
        return Stream.of(// '\n' then '\r'
        Arguments.of("\n\r", 2, 1, "newline followed by carriage return"));
    }

    private static Stream<Arguments> maximumCharValueCases() {
        return Stream.of(// char value 0xFFFF
        Arguments.of("\uFFFF", 1, 1, "maximum char value (U+FFFF)"));
    }

    @Test
    void movePosition_incrementsColumnOnRegularChar() {
        // initial state
        assertEquals(1, fastReader.getLine(), "Initial line should be 1");
        assertEquals(0, fastReader.getCol(), "Initial column should be 0");
        // not a newline
        fastReader.callMovePosition('a');
        assertEquals(1, fastReader.getLine(), "Line should stay the same after a regular char");
        assertEquals(1, fastReader.getCol(), "Column should be incremented to 1");
        fastReader.callMovePosition('b');
        assertEquals(1, fastReader.getLine(), "Line should still be 1");
        assertEquals(2, fastReader.getCol(), "Column should be incremented to 2");
    }

    @Test
    void movePosition_resetsColumnAndIncrementsLineOnNewline() {
        // Simulate having read a few characters first
        fastReader.callMovePosition('x');
        fastReader.callMovePosition('y');
        assertEquals(1, fastReader.getLine());
        assertEquals(2, fastReader.getCol());
        // Now feed a line‑feed character (0x0A)
        // '\n' is 0x0A
        fastReader.callMovePosition('\n');
        assertEquals(2, fastReader.getLine(), "Line should be incremented after newline");
        assertEquals(0, fastReader.getCol(), "Column should be reset to 0 after newline");
    }

    @Test
    void movePosition_multipleLinesAndColumns() {
        // Sequence: a, b, newline, c, d, newline, e
        // col=1
        fastReader.callMovePosition('a');
        // col=2
        fastReader.callMovePosition('b');
        // line=2, col=0
        fastReader.callMovePosition('\n');
        // col=1
        fastReader.callMovePosition('c');
        // col=2
        fastReader.callMovePosition('d');
        // line=3, col=0
        fastReader.callMovePosition('\n');
        // col=1
        fastReader.callMovePosition('e');
        assertEquals(3, fastReader.getLine(), "After three lines the line count should be 3");
        assertEquals(1, fastReader.getCol(), "Column after final 'e' should be 1");
    }

    @Test
    void movePosition_handlesCarriageReturnSeparately() {
        // Carriage return (0x0D) is NOT treated as a line break by movePosition.
        // should just increment column
        fastReader.callMovePosition('\r');
        assertEquals(1, fastReader.getLine(), "Line should stay 1 for carriage return");
        assertEquals(1, fastReader.getCol(), "Column should be incremented for carriage return");
    }

    @Test
    void movePosition_doesNotThrowWhenCalledWithNullChar() {
        // The method accepts a primitive char; passing 0 (NUL) should be treated like any other char.
        fastReader.callMovePosition('\0');
        assertEquals(1, fastReader.getLine(), "Line stays unchanged for NUL");
        assertEquals(1, fastReader.getCol(), "Column increments for NUL");
    }

    /**
     * Group: FastReader.movePosition - line and column tracking
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("lineAndColumnTrackingCases")
    void movePosition_lineAndColumnTracking(String sequence, int expectedLine, int expectedCol, String description) {
        for (char ch : sequence.toCharArray()) {
            fastReader.callMovePosition(ch);
        }
        assertEquals(expectedLine, fastReader.getLine(), () -> "Line mismatch for case: " + description);
        assertEquals(expectedCol, fastReader.getCol(), () -> "Column mismatch for case: " + description);
    }

    /**
     * Group: FastReader.movePosition - multiple consecutive newlines
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("multipleConsecutiveNewlinesCases")
    void movePosition_multipleConsecutiveNewlines(String sequence, int expectedLine, int expectedCol, String description) {
        for (char ch : sequence.toCharArray()) {
            fastReader.callMovePosition(ch);
        }
        assertEquals(expectedLine, fastReader.getLine(), () -> "Line mismatch for case: " + description);
        assertEquals(expectedCol, fastReader.getCol(), () -> "Column mismatch for case: " + description);
    }

    /**
     * Group: FastReader.movePosition - several normal characters
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("severalNormalCharactersCases")
    void movePosition_severalNormalCharacters(String sequence, int expectedLine, int expectedCol, String description) {
        for (char ch : sequence.toCharArray()) {
            fastReader.callMovePosition(ch);
        }
        assertEquals(expectedLine, fastReader.getLine(), () -> "Line mismatch for case: " + description);
        assertEquals(expectedCol, fastReader.getCol(), () -> "Column mismatch for case: " + description);
    }

    /**
     * Group: FastReader.movePosition - null character handling
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("nullCharacterCases")
    void movePosition_nullCharacter(String sequence, int expectedLine, int expectedCol, String description) {
        for (char ch : sequence.toCharArray()) {
            fastReader.callMovePosition(ch);
        }
        assertEquals(expectedLine, fastReader.getLine(), () -> "Line mismatch for case: " + description);
        assertEquals(expectedCol, fastReader.getCol(), () -> "Column mismatch for case: " + description);
    }

    /**
     * Group: FastReader.movePosition - Unicode non‑ASCII character
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("unicodeNonAsciiCases")
    void movePosition_unicodeNonAscii(String sequence, int expectedLine, int expectedCol, String description) {
        for (char ch : sequence.toCharArray()) {
            fastReader.callMovePosition(ch);
        }
        assertEquals(expectedLine, fastReader.getLine(), () -> "Line mismatch for case: " + description);
        assertEquals(expectedCol, fastReader.getCol(), () -> "Column mismatch for case: " + description);
    }

    /**
     * Group: FastReader.movePosition - mixed newlines and characters
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("mixedNewlinesAndCharsCases")
    void movePosition_mixedNewlinesAndCharacters(String sequence, int expectedLine, int expectedCol, String description) {
        for (char ch : sequence.toCharArray()) {
            fastReader.callMovePosition(ch);
        }
        assertEquals(expectedLine, fastReader.getLine(), () -> "Line mismatch for case: " + description);
        assertEquals(expectedCol, fastReader.getCol(), () -> "Column mismatch for case: " + description);
    }

    /**
     * Group: FastReader.movePosition - carriage return followed by newline
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("crThenLfCases")
    void movePosition_carriageReturnThenNewline(String sequence, int expectedLine, int expectedCol, String description) {
        for (char ch : sequence.toCharArray()) {
            fastReader.callMovePosition(ch);
        }
        assertEquals(expectedLine, fastReader.getLine(), () -> "Line mismatch for case: " + description);
        assertEquals(expectedCol, fastReader.getCol(), () -> "Column mismatch for case: " + description);
    }

    /**
     * Group: FastReader.movePosition - newline followed by carriage return
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("lfThenCrCases")
    void movePosition_newlineThenCarriageReturn(String sequence, int expectedLine, int expectedCol, String description) {
        for (char ch : sequence.toCharArray()) {
            fastReader.callMovePosition(ch);
        }
        assertEquals(expectedLine, fastReader.getLine(), () -> "Line mismatch for case: " + description);
        assertEquals(expectedCol, fastReader.getCol(), () -> "Column mismatch for case: " + description);
    }

    /**
     * Group: FastReader.movePosition - maximum char value
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("maximumCharValueCases")
    void movePosition_maximumCharValue(String sequence, int expectedLine, int expectedCol, String description) {
        for (char ch : sequence.toCharArray()) {
            fastReader.callMovePosition(ch);
        }
        assertEquals(expectedLine, fastReader.getLine(), () -> "Line mismatch for case: " + description);
        assertEquals(expectedCol, fastReader.getCol(), () -> "Column mismatch for case: " + description);
    }

    /**
     * Group: FastReader.movePosition - initial state without any characters
     */
    @Test
    void movePosition_initialState() {
        // No calls to movePosition at all.
        assertEquals(1, fastReader.getLine(), "Initial line must be 1");
        assertEquals(0, fastReader.getCol(), "Initial column must be 0");
    }
}