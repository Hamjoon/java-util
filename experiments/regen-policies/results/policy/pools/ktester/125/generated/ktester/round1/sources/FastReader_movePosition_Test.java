package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.Reader;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FastReader_movePosition_Test {

    // but the constructor requires a non‑null instance.
    @Mock
    private Reader mockReader;

    private TestableFastReader fastReader;

    /**
     * Concrete subclass exposing the protected {@code movePosition} method.
     */
    private static class TestableFastReader extends FastReader {

        TestableFastReader(Reader in, int bufferSize, int pushbackBufferSize) {
            super(in, bufferSize, pushbackBufferSize);
        }

        /**
         * Expose the protected method for testing.
         */
        void callMovePosition(char ch) {
            movePosition(ch);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // FastReader requires positive buffer sizes; values are arbitrary for the test.
        fastReader = new TestableFastReader(mockReader, 16, 4);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the FastReader is closed after each test to avoid resource leaks.
        try {
            fastReader.close();
        } catch (IOException ignored) {
            // Ignored – close is best‑effort in test teardown.
        }
    }

    /**
     * Supplies the characters for {@link #movePosition_nonNewlineCharacters_incrementColumn(char, int)}.
     */
    private static Stream<Arguments> nonNewlineCharactersProvider() {
        return Stream.of(Arguments.of('a', 1), Arguments.of('\r', 1), Arguments.of('\0', 1), Arguments.of('\u20AC', 1), Arguments.of('\u000B', 1));
    }

    @Test
    void movePosition_incrementsColumnForNonNewline() {
        // Given: initial line = 1, column = 0 (as per FastReader defaults)
        assertEquals(1, fastReader.getLine(), "Initial line should be 1");
        assertEquals(0, fastReader.getCol(), "Initial column should be 0");
        // When: a non‑newline character is processed
        fastReader.callMovePosition('a');
        // Then: line stays the same, column increments by 1
        assertEquals(1, fastReader.getLine(), "Line should remain unchanged for non‑newline");
        assertEquals(1, fastReader.getCol(), "Column should increment by 1 for non‑newline");
    }

    @Test
    void movePosition_resetsColumnAndIncrementsLineOnNewline() {
        // Given: advance a few columns first
        fastReader.callMovePosition('x');
        fastReader.callMovePosition('y');
        assertEquals(1, fastReader.getLine());
        assertEquals(2, fastReader.getCol());
        // When: a newline character (0x0a) is processed
        fastReader.callMovePosition('\n');
        // Then: line increments, column resets to 0
        assertEquals(2, fastReader.getLine(), "Line should increment after newline");
        assertEquals(0, fastReader.getCol(), "Column should reset to 0 after newline");
    }

    @Test
    void movePosition_multipleNewlinesAccumulateLineCount() {
        // When: processing three newline characters sequentially
        fastReader.callMovePosition('\n');
        fastReader.callMovePosition('\n');
        fastReader.callMovePosition('\n');
        // Then: line should be initial + 3, column should be 0
        assertEquals(4, fastReader.getLine(), "Line should be incremented three times");
        assertEquals(0, fastReader.getCol(), "Column should remain 0 after consecutive newlines");
    }

    @Test
    void movePosition_mixedCharactersTrackLineAndColumnCorrectly() {
        // Sequence: a, b, newline, c, d
        // col = 1
        fastReader.callMovePosition('a');
        // col = 2
        fastReader.callMovePosition('b');
        // line = 2, col = 0
        fastReader.callMovePosition('\n');
        // col = 1
        fastReader.callMovePosition('c');
        // col = 2
        fastReader.callMovePosition('d');
        assertEquals(2, fastReader.getLine(), "Line should be 2 after one newline");
        assertEquals(2, fastReader.getCol(), "Column should be 2 after processing c and d");
    }

    /**
     * Parameterised test for characters that are *not* line‑feeds.
     * Expected behaviour: line unchanged, column increments by 1.
     */
//     @ParameterizedTest(name = "char ''{0}'' should keep line=1 and increment column")
//     @CsvSource({ // regular ASCII
//     // carriage return (0x0d)
//     // null character (0x00)
//     "'a', 1", // Euro sign (Unicode)
//     "'\\r', 1", // vertical tab (0x0b)
//     "'\\0', 1", "'\\u20AC', 1", "'\\u000B', 1" })
//     void movePosition_nonNewlineCharacters_incrementColumn(char ch, int expectedCol) {
//         // When
//         fastReader.callMovePosition(ch);
//         // Then
//         assertEquals(1, fastReader.getLine(), "Line must stay at initial value 1");
//         assertEquals(expectedCol, fastReader.getCol(), () -> "Column should be " + expectedCol + " after processing char '" + ch + "'");
//     }

    /**
     * Additional test for a second non‑newline character to verify cumulative column.
     */
    @Test
    void movePosition_twoConsecutiveNonNewlineCharacters_incrementColumnTwice() {
        // When: two normal characters are processed sequentially
        fastReader.callMovePosition('a');
        fastReader.callMovePosition('b');
        // Then: line unchanged, column = 2
        assertEquals(1, fastReader.getLine(), "Line should remain 1 after two non‑newline chars");
        assertEquals(2, fastReader.getCol(), "Column should be 2 after two increments");
    }

    /**
     * Test handling of the form‑feed character (0x0c) after a previous non‑newline.
     */
    @Test
    void movePosition_formFeedIncrementsColumn() {
        // Given: one prior character to set column to 1
        fastReader.callMovePosition('x');
        // When: form feed is processed ('\f' == 0x0c)
        fastReader.callMovePosition('\f');
        // Then: line unchanged, column = 2
        assertEquals(1, fastReader.getLine(), "Line should stay 1 after form feed");
        assertEquals(2, fastReader.getCol(), "Column should be 2 after form feed following a prior char");
    }

    /**
     * Test a mixed sequence containing normal characters and newlines,
     * matching the "movePosition - multiple sequential characters" group.
     */
    @Test
    void movePosition_multipleSequentialCharacters_mixedSequence() {
        // Sequence: b, '\n', c, '\n', '\n'
        char[] seq = { 'b', '\n', 'c', '\n', '\n' };
        for (char ch : seq) {
            fastReader.callMovePosition(ch);
        }
        // Expected: start line 1 + 3 newlines = 4, column reset to 0 by final newline
        assertEquals(4, fastReader.getLine(), "Line should be 4 after three newlines");
        assertEquals(0, fastReader.getCol(), "Column should be 0 after the final newline");
    }

    /**
     * Test successive newlines after a normal character,
     * matching the "movePosition - successive newlines after content" group.
     */
    @Test
    void movePosition_successiveNewlinesAfterContent() {
        // Sequence: 'x', '\n', '\n'
        // col = 1
        fastReader.callMovePosition('x');
        // line = 2, col = 0
        fastReader.callMovePosition('\n');
        // line = 3, col = 0
        fastReader.callMovePosition('\n');
        assertEquals(3, fastReader.getLine(), "Line should be 3 after two newlines");
        assertEquals(0, fastReader.getCol(), "Column should stay 0 after each newline");
    }

    /**
     * Test handling of a Unicode character (Euro sign) when it is the first character.
     */
    @Test
    void movePosition_unicodeEuroFirstChar() {
        fastReader.callMovePosition('\u20AC');
        assertEquals(1, fastReader.getLine(), "Line should remain 1 for Unicode char");
        assertEquals(1, fastReader.getCol(), "Column should be 1 after first Unicode char");
    }

    /**
     * Test handling of a second Unicode character after a previous non‑newline.
     */
    @Test
    void movePosition_unicodeSecondCharAfterPrevious() {
        // col = 1
        fastReader.callMovePosition('a');
        // col = 2
        fastReader.callMovePosition('\u00A9');
        assertEquals(1, fastReader.getLine(), "Line should stay 1 after Unicode char");
        assertEquals(2, fastReader.getCol(), "Column should be 2 after two characters");
    }

    /**
     * Verify that the vertical tab (0x0b) behaves like any other non‑newline.
     */
    @Test
    void movePosition_verticalTabIncrementsColumn() {
        fastReader.callMovePosition('\u000B');
        assertEquals(1, fastReader.getLine(), "Line should stay 1 for vertical tab");
        assertEquals(1, fastReader.getCol(), "Column should be 1 after vertical tab");
    }

    /**
     * Verify that a carriage return (0x0d) does NOT reset column.
     */
    @Test
    void movePosition_carriageReturnIsNotNewline() {
        fastReader.callMovePosition('\r');
        assertEquals(1, fastReader.getLine(), "Line should stay 1 for carriage return");
        assertEquals(1, fastReader.getCol(), "Column should be incremented for carriage return");
    }

    /**
     * Verify that the null character (0x00) is treated as a regular character.
     */
    @Test
    void movePosition_nullCharacterIsRegular() {
        fastReader.callMovePosition('\0');
        assertEquals(1, fastReader.getLine(), "Line should stay 1 for null character");
        assertEquals(1, fastReader.getCol(), "Column should be incremented for null character");
    }
}