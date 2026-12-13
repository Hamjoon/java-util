package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class FastReader_getCol_Test {

    private static final int BUFFER_SIZE = 16;

    private static final int PUSHBACK_BUFFER_SIZE = 4;

    private Reader underlyingReader;

    private FastReader fastReader;

    @BeforeEach
    void setupBeforeEach() {
        // Default reader – individual tests may replace it with a different source.
        underlyingReader = new StringReader("Hello World!");
        fastReader = new FastReader(underlyingReader, BUFFER_SIZE, PUSHBACK_BUFFER_SIZE);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the FastReader (and thus the underlying StringReader) is closed after each test
        fastReader.close();
    }

    /**
     * Provides test data for {@link #getCol_behaviouralTests(String, int, String)}.
     *
     * <p>Each entry corresponds to a scenario described in the JSON test cases.</p>
     *
     * @return a stream of arguments: source string, expected column after the scenario,
     *         and a human‑readable description.
     */
    private static Stream<Arguments> colScenarioProvider() {
        return Stream.of(// 1. New instance – column must be 0
        Arguments.of("", 0, "A newly created FastReader should have column 0 before any characters are read."), // 2. Single non‑newline character
        Arguments.of("a", 1, "Read a single non‑newline character; column should advance to 1."), // 3. First character is a newline – column resets to 0
        Arguments.of("\n", 0, "Read a newline as the first character; column should be reset to 0."), // 4. Two chars then pushback the last one – column ends at 1
        //    The test logic reads two chars, pushes back the second, then checks column.
        Arguments.of("ab", 1, "Read two characters, push back the last; column should decrease to 1."), // 5. Sequence containing a newline: a\nbc – final column should be 2
        Arguments.of("a\nbc", 2, "Read 'a', newline, 'b', 'c'; final column should be 2."));
    }

    @Test
    void getCol_initiallyZero() {
        assertEquals(0, fastReader.getCol(), "Column counter should be 0 immediately after construction");
    }

    @Test
    void getCol_afterReadingSingleChar() throws IOException {
        // reads 'H'
        int ch = fastReader.read();
        assertNotEquals(-1, ch, "Reader should return a character");
        assertEquals(1, fastReader.getCol(), "Column counter should be 1 after reading a single character");
    }

    @Test
    void getCol_afterReadingMultipleChars() throws IOException {
        // Read five characters individually to ensure column tracking works.
        for (int i = 0; i < 5; i++) {
            int ch = fastReader.read();
            assertNotEquals(-1, ch, "Unexpected end of stream while reading character " + i);
        }
        assertEquals(5, fastReader.getCol(), "Column counter should reflect the number of characters read");
    }

    @Test
    void getCol_afterReadingThenPushback() throws IOException {
        // Read three characters: 'H', 'e', 'l'
        // H
        fastReader.read();
        // e
        fastReader.read();
        // l
        fastReader.read();
        assertEquals(3, fastReader.getCol(), "Column should be 3 after three reads");
        // Push back one character; column is expected to decrement.
        fastReader.pushback('x');
        assertEquals(2, fastReader.getCol(), "Column should decrement after a pushback operation");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("colScenarioProvider")
    void getCol_behaviouralTests(String source, int expectedCol, String description) throws IOException {
        // Replace the default underlying reader with one that contains the scenario's source text.
        // close the one created in @BeforeEach
        fastReader.close();
        underlyingReader = new StringReader(source);
        fastReader = new FastReader(underlyingReader, BUFFER_SIZE, PUSHBACK_BUFFER_SIZE);
        // Special handling for the push‑back scenario (case 4).
        if (source.equals("ab")) {
            // Read first character
            int ch1 = fastReader.read();
            assertEquals('a', ch1, "First character should be 'a'");
            // Read second character
            int ch2 = fastReader.read();
            assertEquals('b', ch2, "Second character should be 'b'");
            // Push back the second character; column is expected to decrement.
            fastReader.pushback((char) ch2);
        } else {
            // For all other cases simply read the whole source (or nothing if empty).
            while (fastReader.read() != -1) {
                // consume all characters
            }
        }
        // Verify the column counter matches the expectation.
        assertEquals(expectedCol, fastReader.getCol(), () -> "After scenario: " + description);
    }
}
