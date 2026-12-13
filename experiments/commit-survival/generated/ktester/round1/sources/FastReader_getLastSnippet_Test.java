package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.io.StringReader;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class FastReader_getLastSnippet_Test {

    private static final String SOURCE = "HelloWorld";

    private StringReader stringReader;

    private FastReader fastReader;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh FastReader for each test.
        // Buffer size is deliberately larger than the source string
        // to avoid overflow during the reads performed in the tests.
        stringReader = new StringReader(SOURCE);
        fastReader = new FastReader(stringReader, 20, 5);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the FastReader (and underlying StringReader) are closed.
        fastReader.close();
    }

    /**
     * Provides normal‑behavior test data.
     *
     * Each argument consists of:
     * <ul>
     *   <li>description – used only for readability in the test name</li>
     *   <li>buffer content</li>
     *   <li>position value</li>
     *   <li>expected result string</li>
     * </ul>
     */
    private static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(// position = 0 → empty string regardless of buffer content
        Arguments.of("position zero", new char[] { 'x', 'y', 'z' }, 0, ""), // position = 3, buffer longer than position
        Arguments.of("partial buffer", new char[] { 'a', 'b', 'c', 'd' }, 3, "abc"), // position equals full length of buffer
        Arguments.of("full buffer", new char[] { 'h', 'e', 'l', 'l', 'o' }, 5, "hello"));
    }

    /* -------------------------------------------------
     * Helper to set private fields via reflection
     * ------------------------------------------------- */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void getLastSnippet_EmptyReader_ReturnsEmptyString() {
        // Given: a newly created FastReader (no characters have been read yet)
        // When
        String snippet = fastReader.getLastSnippet();
        // Then
        assertEquals("", snippet, "Snippet should be empty before any read operation");
    }

    @Test
    void getLastSnippet_FullRead_ReturnsEntireContent() throws IOException {
        // Given: a FastReader backed by a StringReader containing SOURCE
        char[] buffer = new char[SOURCE.length()];
        int readCount = fastReader.read(buffer, 0, buffer.length);
        assertEquals(SOURCE.length(), readCount, "All characters should be read");
        // When
        String snippet = fastReader.getLastSnippet();
        // Then
        assertEquals(SOURCE, snippet, "Snippet should match the full content read");
    }

    @Test
    void getLastSnippet_PartialRead_ReturnsPartialContent() throws IOException {
        // Given: a FastReader and we will read only the first 5 characters
        int partialLength = 5;
        char[] buffer = new char[partialLength];
        int readCount = fastReader.read(buffer, 0, partialLength);
        assertEquals(partialLength, readCount, "Exactly five characters should be read");
        // When
        String snippet = fastReader.getLastSnippet();
        // Then
        assertEquals(SOURCE.substring(0, partialLength), snippet, "Snippet should contain only the characters that have been read so far");
    }

    @ParameterizedTest(name = "[{index}] Normal behavior – {0}")
    @MethodSource("normalBehaviorProvider")
    void getLastSnippet_NormalBehavior(String description, char[] bufContent, int position, String expected) throws Exception {
        // Arrange – inject the desired internal state via reflection
        setPrivateField(fastReader, "buf", bufContent);
        setPrivateField(fastReader, "position", position);
        // Act
        String snippet = fastReader.getLastSnippet();
        // Assert
        assertEquals(expected, snippet, () -> String.format("Snippet mismatch for case '%s': expected \"%s\" but got \"%s\"", description, expected, snippet));
    }

    @Test
    void getLastSnippet_NullBuffer_ThrowsNullPointerException() throws Exception {
        // Arrange – set buf to null and position to 0
        setPrivateField(fastReader, "buf", null);
        setPrivateField(fastReader, "position", 0);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> fastReader.getLastSnippet(), "Expected NullPointerException when internal buffer is null");
    }

    @Test
    void getLastSnippet_PositionBeyondBuffer_ThrowsArrayIndexOutOfBoundsException() throws Exception {
        // Arrange – buffer of length 2, position set to 5 (out of bounds)
        setPrivateField(fastReader, "buf", new char[] { 'x', 'y' });
        setPrivateField(fastReader, "position", 5);
        // Act & Assert
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> fastReader.getLastSnippet(), "Expected ArrayIndexOutOfBoundsException when position exceeds buffer length");
    }
}
