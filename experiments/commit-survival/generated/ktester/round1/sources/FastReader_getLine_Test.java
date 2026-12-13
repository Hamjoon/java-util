package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.StringReader;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FastReader_getLine_Test {

    /**
     * Reader used in each test.
     */
    private FastReader fastReader;

    /**
     * Sample input containing a single newline.
     */
    private static final String SAMPLE_TEXT = "first line\nsecond line";

    /**
     * Default buffer size used when the test does not specify another value.
     */
    private static final int DEFAULT_BUFFER_SIZE = 64;

    /**
     * Default push‑back buffer size – large enough for all test scenarios.
     */
    private static final int DEFAULT_PUSHBACK_SIZE = 16;

    @BeforeEach
    void setupBeforeEach() {
        // FastReader requires an underlying Reader, a buffer size and a push‑back buffer size.
        // The values chosen are modest but sufficient for the test data.
        fastReader = new FastReader(new StringReader(SAMPLE_TEXT), 64, 16);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the underlying resources are released after each test.
        fastReader.close();
    }

    private static Stream<Arguments> newlineReadingProvider() {
        return Stream.of(// single newline
        Arguments.of("first line\nsecond line", 2), // three newlines → line count = 1 + 3 = 4
        Arguments.of("line1\nline2\nline3\n", 4));
    }

    private static Stream<Arguments> nonNewlineProvider() {
        return Stream.of(Arguments.of("abcde", 1), Arguments.of("Hello World", 1));
    }

    private static Stream<Arguments> mixedContentProvider() {
        return Stream.of(// two '\n' → line 3
        Arguments.of("line1\nline2\nline3", 3), // three '\n' → line 4
        Arguments.of("a\nb\nc\nd", 4));
    }

    private static Stream<Arguments> multiplePushbackProvider() {
        return Stream.of(// source "\n\n" → line becomes 3, push back both newlines → back to 1
        Arguments.of("\n\n", List.of('\n', '\n'), 1), // source "first\nsecond\n" → two newlines → line 3, push back one newline → line 2
        Arguments.of("first\nsecond\n", List.of('\n'), 2));
    }

    private static Stream<Arguments> bufferedReadProvider() {
        return Stream.of(// source contains two '\n', buffer size forces multiple reads
        Arguments.of("line1\nline2\nline3", 8, 3));
    }

    @Test
    @DisplayName("Initial line number should be 1")
    void testInitialLine() {
        fastReader = new FastReader(new StringReader("any"), DEFAULT_BUFFER_SIZE, DEFAULT_PUSHBACK_SIZE);
        assertEquals(1, fastReader.getLine(), "FastReader should start with line number 1 before any characters are read");
    }

    @Test
    @DisplayName("Line number increments after reading a newline character")
    void testLineIncrementAfterNewline() throws IOException {
        int ch;
        // Read characters one by one until we encounter the newline.
        while ((ch = fastReader.read()) != -1) {
            if (ch == '\n') {
                break;
            }
        }
        // After consuming the newline, the line counter should have advanced to 2.
        assertEquals(2, fastReader.getLine(), "FastReader should increment line number after a newline character is read");
    }

    @Test
    @DisplayName("Line number reflects total newlines after full consumption")
    void testLineAfterFullRead() throws IOException {
        // Consume the entire input.
        while (fastReader.read() != -1) {
            // loop until EOF
        }
        // The sample text contains exactly one newline, so the final line number should be 2.
        assertEquals(2, fastReader.getLine(), "After reading the whole input, line number should equal 1 + number of newlines");
    }

    @ParameterizedTest(name = "[{index}] source=\"{0}\" → expectedLine={1}")
    @MethodSource("newlineReadingProvider")
    @DisplayName("Line number after reading newline characters")
    void testLineAfterReadingNewlines(String source, int expectedLine) throws IOException {
        fastReader = new FastReader(new StringReader(source), DEFAULT_BUFFER_SIZE, DEFAULT_PUSHBACK_SIZE);
        // Consume the whole source using the single‑character read() method.
        while (fastReader.read() != -1) {
            // loop until EOF
        }
        assertEquals(expectedLine, fastReader.getLine(), () -> "After reading source \"" + source + "\" line number should be " + expectedLine);
    }

    @Test
    @DisplayName("Pushback of a previously read newline decrements the line counter")
    void testPushbackSingleNewline() throws IOException {
        String source = "first line\nsecond line";
        fastReader = new FastReader(new StringReader(source), DEFAULT_BUFFER_SIZE, DEFAULT_PUSHBACK_SIZE);
        // Read until the first newline is encountered.
        int ch;
        while ((ch = fastReader.read()) != -1) {
            if (ch == '\n') {
                break;
            }
        }
        // At this point line == 2
        assertEquals(2, fastReader.getLine(), "Line should be 2 after reading the first newline");
        // Push the newline back – line should go back to 1.
        fastReader.pushback('\n');
        assertEquals(1, fastReader.getLine(), "Line should revert to 1 after pushing back the newline");
    }

    @ParameterizedTest(name = "[{index}] source=\"{0}\" → expectedLine={1}")
    @MethodSource("nonNewlineProvider")
    @DisplayName("Reading non‑newline characters does not change line number")
    void testNonNewlineCharacters(String source, int expectedLine) throws IOException {
        fastReader = new FastReader(new StringReader(source), DEFAULT_BUFFER_SIZE, DEFAULT_PUSHBACK_SIZE);
        // Use the bulk read method to exercise the path that reads into a buffer.
        char[] buf = new char[32];
        while (fastReader.read(buf, 0, buf.length) != -1) {
            // continue reading
        }
        assertEquals(expectedLine, fastReader.getLine(), () -> "Reading source \"" + source + "\" containing no '\\n' should keep line at " + expectedLine);
    }

    @ParameterizedTest(name = "[{index}] source=\"{0}\" → expectedLine={1}")
    @MethodSource("mixedContentProvider")
    @DisplayName("Line number after reading mixed content")
    void testMixedContent(String source, int expectedLine) throws IOException {
        fastReader = new FastReader(new StringReader(source), DEFAULT_BUFFER_SIZE, DEFAULT_PUSHBACK_SIZE);
        while (fastReader.read() != -1) {
            // consume all characters
        }
        assertEquals(expectedLine, fastReader.getLine(), () -> "After fully consuming source \"" + source + "\" line should be " + expectedLine);
    }

    @ParameterizedTest(name = "[{index}] source=\"{0}\" pushbacks={1} → expectedLine={2}")
    @MethodSource("multiplePushbackProvider")
    @DisplayName("Multiple pushbacks of newline characters")
    void testMultiplePushbacks(String source, List<Character> pushbacks, int expectedLine) throws IOException {
        fastReader = new FastReader(new StringReader(source), DEFAULT_BUFFER_SIZE, DEFAULT_PUSHBACK_SIZE);
        // Read the whole source.
        while (fastReader.read() != -1) {
            // consume
        }
        // Apply pushbacks in the order supplied.
        for (char ch : pushbacks) {
            fastReader.pushback(ch);
        }
        assertEquals(expectedLine, fastReader.getLine(), () -> "After pushbacks " + pushbacks + " line should be " + expectedLine);
    }

    @Test
    @DisplayName("Pushback of a non‑newline character does not change line number")
    void testPushbackNonNewline() throws IOException {
        String source = "abc\n";
        fastReader = new FastReader(new StringReader(source), DEFAULT_BUFFER_SIZE, DEFAULT_PUSHBACK_SIZE);
        // Read everything – line should be 2 after the newline.
        while (fastReader.read() != -1) {
            // consume
        }
        assertEquals(2, fastReader.getLine(), "Line should be 2 after reading a newline");
        // Push back a regular character (e.g., 'c')
        fastReader.pushback('c');
        assertEquals(2, fastReader.getLine(), "Pushing back a non‑newline character must not modify the line counter");
    }

    @ParameterizedTest(name = "[{index}] source=\"{0}\" bufferSize={1} → expectedLine={2}")
    @MethodSource("bufferedReadProvider")
    @DisplayName("read(char[],off,len) spanning newlines updates line count")
    void testBufferedReadSpanningNewlines(String source, int bufferSize, int expectedLine) throws IOException {
        fastReader = new FastReader(new StringReader(source), bufferSize, DEFAULT_PUSHBACK_SIZE);
        char[] buf = new char[bufferSize];
        while (fastReader.read(buf, 0, buf.length) != -1) {
            // continue reading
        }
        assertEquals(expectedLine, fastReader.getLine(), () -> "After buffered read with size " + bufferSize + " line should be " + expectedLine);
    }

    @Test
    @DisplayName("Empty source does not modify line number")
    void testEmptySource() throws IOException {
        fastReader = new FastReader(new StringReader(""), DEFAULT_BUFFER_SIZE, DEFAULT_PUSHBACK_SIZE);
        // Attempt to read – should immediately return -1.
        assertEquals(-1, fastReader.read(), "Reading from an empty source must return EOF");
        assertEquals(1, fastReader.getLine(), "Line number must remain 1 when the underlying source is empty");
    }

    @Test
    @DisplayName("Carriage return '\\r' does not increment line number")
    void testCarriageReturnOnly() throws IOException {
        String source = "a\rb\rc";
        fastReader = new FastReader(new StringReader(source), DEFAULT_BUFFER_SIZE, DEFAULT_PUSHBACK_SIZE);
        while (fastReader.read() != -1) {
            // consume all characters
        }
        assertEquals(1, fastReader.getLine(), "Only '\\r' characters should not affect the line counter");
    }
}
