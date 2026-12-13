package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.io.IOException;
import java.io.StringReader;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class FastReader_getLastSnippet_Test {

    private FastReader fastReader;

    private StringReader source;

    @BeforeEach
    void setupBeforeEach() {
        // The underlying string contains a known sequence of characters.
        source = new StringReader("HelloWorld");
        // Buffer sizes are chosen larger than the test strings to avoid overflow.
        fastReader = new FastReader(source, 20, 5);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the reader is closed after each test.
        fastReader.close();
    }

    /**
     * Sets the private {@code buf} field of the {@link FastReader} instance.
     *
     * @param reader the FastReader instance
     * @param buffer the char array to assign (may be {@code null})
     */
    private static void setBuffer(FastReader reader, char[] buffer) throws Exception {
        Field bufField = FastReader.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        bufField.set(reader, buffer);
    }

    /**
     * Sets the private {@code position} field of the {@link FastReader} instance.
     *
     * @param reader   the FastReader instance
     * @param position the internal position to set
     */
    private static void setPosition(FastReader reader, int position) throws Exception {
        Field posField = FastReader.class.getDeclaredField("position");
        posField.setAccessible(true);
        posField.setInt(reader, position);
    }

    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// position = 0 → empty string
        Arguments.of("When the internal position is 0, getLastSnippet should return an empty string regardless of buffer contents.", new char[] { 'x', 'y', 'z' }, 0, ""), // single character
        Arguments.of("With position set to 1 and buf[0] = 'a', the method should return the single‑character string \"a\".", new char[] { 'a', 'b', 'c' }, 1, "a"), // first three characters
        Arguments.of("With position 3 and buf = {'a','b','c','d'}, only the first three characters are concatenated, yielding \"abc\".", new char[] { 'a', 'b', 'c', 'd' }, 3, "abc"), // whole buffer
        Arguments.of("When position equals the buffer length, the whole buffer is returned. Buffer contains \"hello\".", "hello".toCharArray(), 5, "hello"));
    }

    private static Stream<Arguments> boundaryCasesProvider() {
        return Stream.of(// Empty buffer, position 0
        Arguments.of("Empty buffer (length 0) with position 0 should produce an empty string.", new char[0], 0, ""), // Buffer filled with null characters
        Arguments.of("Buffer filled with null characters (\"\\u0000\") and position 2 should return a string containing those two null characters.", new char[] { '\0', '\0', 'x' }, 2, "\0\0"), // Negative position – loop does not execute
        Arguments.of("Negative internal position (e.g., -5) is treated as no iteration; the method returns an empty string.", new char[] { 'a', 'b' }, -5, ""));
    }

    @Test
    void getLastSnippet_ShouldReturnEmptyString_WhenNoCharactersRead() {
        // Given: a fresh FastReader (no reads performed)
        // When
        String snippet = fastReader.getLastSnippet();
        // Then
        assertEquals("", snippet, "Snippet should be empty before any reads");
    }

    @Test
    void getLastSnippet_ShouldReturnCharactersReadSoFar() throws IOException {
        // Given: a FastReader positioned at the start of "HelloWorld"
        char[] buf = new char[5];
        int read = fastReader.read(buf, 0, 5);
        assertEquals(5, read, "Expected to read 5 characters");
        // When
        String snippet = fastReader.getLastSnippet();
        // Then
        assertEquals("Hello", snippet, "Snippet should contain the characters that were read");
    }

    @Test
    void getLastSnippet_ShouldReturnWholeString_WhenAllCharactersRead() throws IOException {
        // Given: read the entire underlying string
        char[] buf = new char[10];
        int read = fastReader.read(buf, 0, 10);
        assertEquals(10, read, "Expected to read the full 10 characters");
        // When
        String snippet = fastReader.getLastSnippet();
        // Then
        assertEquals("HelloWorld", snippet, "Snippet should contain the full content after full read");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalCasesProvider")
    void getLastSnippet_NormalCases(String description, char[] buffer, int position, String expected) throws Exception {
        // Arrange: inject the desired internal state
        setBuffer(fastReader, buffer);
        setPosition(fastReader, position);
        // Act
        String actual = fastReader.getLastSnippet();
        // Assert
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("boundaryCasesProvider")
    void getLastSnippet_BoundaryCases(String description, char[] buffer, int position, String expected) throws Exception {
        setBuffer(fastReader, buffer);
        setPosition(fastReader, position);
        String actual = fastReader.getLastSnippet();
        assertEquals(expected, actual, description);
    }

    @Test
    void getLastSnippet_ErrorCase_PositionBeyondBufferLength() throws Exception {
        // Arrange: buffer length 3, position set to 5 (beyond length)
        char[] buffer = new char[] { 'a', 'b', 'c' };
        setBuffer(fastReader, buffer);
        setPosition(fastReader, 5);
        // Act & Assert
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> fastReader.getLastSnippet(), "When position exceeds the actual buffer length, an ArrayIndexOutOfBoundsException should be thrown.");
    }

    @Test
    void getLastSnippet_NullBufferException() throws Exception {
        // Arrange: internal buffer is null, position > 0
        setBuffer(fastReader, null);
        setPosition(fastReader, 1);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> fastReader.getLastSnippet(), "When the internal buffer 'buf' is null and position is greater than 0, a NullPointerException should be thrown.");
    }
}
