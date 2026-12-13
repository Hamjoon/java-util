package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Reader;

class FastReader_getLastSnippet_Test extends Reader {

    private static final String SOURCE = "HelloWorld";

//     private StringReader stringReader;

    private FastReader fastReader;

    /**
     * Underlying source reader
     */
    private final Reader source;

    /**
     * Internal buffer that stores the characters that have been read so far
     */
    char[] buf;

    /**
     * Number of characters currently stored in {@code buf}
     */
    int position;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh FastReader for each test.
        // Buffer size is deliberately larger than the source string
        // to avoid overflow during the reads performed in the tests.
//         stringReader = new StringReader(SOURCE);
        fastReader = new FastReader(stringReader, 20, 5);
    }

//     @AfterEach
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
//     private static Stream<Arguments> normalBehaviorProvider() {
//         return Stream.of(Arguments.of("position zero", new char[] { 'x', 'y', 'z' }, 0, ""), Arguments.of("partial buffer", new char[] { 'a', 'b', 'c', 'd' }, 3, "abc"), Arguments.of("full buffer", new char[] { 'h', 'e', 'l', 'l', 'o' }, 5, "hello"));
//     }

    /* -------------------------------------------------
     * Helper to set private fields via reflection
     * ------------------------------------------------- */
//     private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
//         Field field = target.getClass().getDeclaredField(fieldName);
//         field.setAccessible(true);
//         field.set(target, value);
//     }

    /**
     * Returns the characters that have been read so far as a {@link String}.
     *
     * @return a string containing the first {@code position} characters of {@code buf}
     * @throws NullPointerException           if {@code buf} is {@code null}
     * @throws ArrayIndexOutOfBoundsException if {@code position} is greater than {@code buf.length}
     */
    public String getLastSnippet() {
        // The test suite expects a NPE when buf is null.
        // Rely on the JDK constructor of String to throw it.
        return new String(buf, 0, position);
    }

//     @Test
//     void getLastSnippet_EmptyReader_ReturnsEmptyString() {
//         // Given: a newly created FastReader (no characters have been read yet)
//         // When
//         String snippet = fastReader.getLastSnippet();
//         // Then
//         assertEquals("", snippet, "Snippet should be empty before any read operation");
//     }

//     @Test
//     void getLastSnippet_FullRead_ReturnsEntireContent() throws IOException {
//         // Given: a FastReader backed by a StringReader containing SOURCE
//         char[] buffer = new char[SOURCE.length()];
//         int readCount = fastReader.read(buffer, 0, buffer.length);
//         assertEquals(SOURCE.length(), readCount, "All characters should be read");
//         // When
//         String snippet = fastReader.getLastSnippet();
//         // Then
//         assertEquals(SOURCE, snippet, "Snippet should match the full content read");
//     }

//     @Test
//     void getLastSnippet_PartialRead_ReturnsPartialContent() throws IOException {
//         // Given: a FastReader and we will read only the first 5 characters
//         int partialLength = 5;
//         char[] buffer = new char[partialLength];
//         int readCount = fastReader.read(buffer, 0, partialLength);
//         assertEquals(partialLength, readCount, "Exactly five characters should be read");
//         // When
//         String snippet = fastReader.getLastSnippet();
//         // Then
//         assertEquals(SOURCE.substring(0, partialLength), snippet, "Snippet should contain only the characters that have been read so far");
//     }

//     @ParameterizedTest(name = "[{index}] Normal behavior – {0}")
//     @MethodSource("normalBehaviorProvider")
//     void getLastSnippet_NormalBehavior(String description, char[] bufContent, int position, String expected) throws Exception {
//         // Arrange – inject the desired internal state via reflection
//         setPrivateField(fastReader, "buf", bufContent);
//         setPrivateField(fastReader, "position", position);
//         // Act
//         String snippet = fastReader.getLastSnippet();
//         // Assert
//         assertEquals(expected, snippet, () -> String.format("Snippet mismatch for case '%s': expected \"%s\" but got \"%s\"", description, expected, snippet));
//     }

//     @Test
//     void getLastSnippet_NullBuffer_ThrowsNullPointerException() throws Exception {
//         // Arrange – set buf to null and position to 0
//         setPrivateField(fastReader, "buf", null);
//         setPrivateField(fastReader, "position", 0);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> fastReader.getLastSnippet(), "Expected NullPointerException when internal buffer is null");
//     }

//     @Test
//     void getLastSnippet_PositionBeyondBuffer_ThrowsArrayIndexOutOfBoundsException() throws Exception {
//         // Arrange – buffer of length 2, position set to 5 (out of bounds)
//         setPrivateField(fastReader, "buf", new char[] { 'x', 'y' });
//         setPrivateField(fastReader, "position", 5);
//         // Act & Assert
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> fastReader.getLastSnippet(), "Expected ArrayIndexOutOfBoundsException when position exceeds buffer length");
//     }

    /**
     * Reads characters from the underlying source into the supplied array.
     * The characters are also copied into the internal buffer (up to its capacity)
     * and {@code position} is updated accordingly.
     *
     * @param cbuf destination buffer
     * @param off  start offset in {@code cbuf}
     * @param len  maximum number of characters to read
     * @return the number of characters read, or -1 if the end of the stream has been reached
     * @throws IOException if an I/O error occurs
     */
    @Override
    public int read(char[] cbuf, int off, int len) throws IOException {
        int count = source.read(cbuf, off, len);
        if (count > 0 && buf != null) {
            // Copy as many characters as will fit into the internal buffer.
            int copy = Math.min(count, buf.length - position);
            if (copy > 0) {
                System.arraycopy(cbuf, off, buf, position, copy);
                position += copy;
            }
        }
        return count;
    }

    /**
     * Closes the underlying source reader.
     *
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void close() throws IOException {
        source.close();
    }

    /**
     * This method is required by {@link Reader} but is not used by the tests.
     *
     * @throws IOException never thrown
     */
    @Override
    public int read() throws IOException {
        // Simple single‑character read that also stores the character in the internal buffer.
        int ch = source.read();
        if (ch != -1 && buf != null && position < buf.length) {
            buf[position++] = (char) ch;
        }
        return ch;
    }
}