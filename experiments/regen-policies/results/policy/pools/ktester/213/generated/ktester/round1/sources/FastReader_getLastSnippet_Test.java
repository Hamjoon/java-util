package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FastReader_getLastSnippet_Test implements AutoCloseable {

    private FastReader fastReader;

    private static final int CUSTOM_BUFFER_SIZE = 16;

    private static final int CUSTOM_PUSHBACK_SIZE = 4;

    /**
     * Underlying character source
     */
    private final Reader in = null; // not used directly in the tests

    /**
     * Size of the circular buffer that stores recent characters
     */
    private final int bufferSize = 0; // placeholder – not used in the test class

    /**
     * Maximum number of characters that can be pushed back
     */
    private final int pushbackSize = 0; // placeholder – not used in the test class

    /**
     * Circular buffer used only for the injection tests – it is not
     *  used for the normal reading path but must exist so that the
     *  reflection‑based tests can manipulate it.
     */
    char[] buf;

    /**
     * Position in {@code buf} where the next character would be written.
     *  It is also the index used by the injection tests.
     */
    int position;

    /**
     * Holds the most recent characters (up to {@code bufferSize}) in the
     *  order they were read/pushed‑back.
     */
    private final Deque<Character> recent = new ArrayDeque<>();

    /**
     * Simple push‑back stack – characters are read from the front.
     */
    private final Deque<Character> pushbackStack = new ArrayDeque<>();

    @BeforeEach
    void setupBeforeEach() {
        // Each test creates its own FastReader instance, so we just
        // ensure the field is cleared before a test runs.
        fastReader = null;
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (fastReader != null) {
            fastReader.close();
        }
    }

    /**
     * Helper that injects a char buffer and a position into a FastReader
     * instance via reflection.
     */
    private static void injectState(FastReader fr, char[] buffer, int position) throws Exception {
        Field bufField = FastReader.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        bufField.set(fr, buffer);
        Field posField = FastReader.class.getDeclaredField("position");
        posField.setAccessible(true);
        posField.setInt(fr, position);
    }

    private static Stream<Arguments> emptyBufferProvider() {
        return Stream.of(Arguments.of(new char[]{'a', 'b', 'c'}, 0, ""));
    }

    private static Stream<Arguments> partialBufferProvider() {
        // "HelloWorld" with position 5 -> "Hello"
        // "abc" with position 3 -> "abc"
        return Stream.of(
                Arguments.of("HelloWorld".toCharArray(), 5, "Hello"),
                Arguments.of("abc".toCharArray(), 3, "abc"));
    }

    private static Stream<Arguments> fullBufferProvider() {
        return Stream.of(Arguments.of("FastReader".toCharArray(), 10, "FastReader"));
    }

    private static Stream<Arguments> unicodeProvider() {
        // Japanese greeting + star emoji (7 characters)
        // Two lines with newline character
        return Stream.of(
                Arguments.of("こんにちは🌟".toCharArray(), 7, "こんにちは🌟"),
                Arguments.of("Line1\nLine2".toCharArray(), 11, "Line1\nLine2"));
    }

    private static Stream<Arguments> immutabilityProvider() {
        return Stream.of(Arguments.of("Immutable".toCharArray(), 9, "Immutable"));
    }

    private static Stream<Arguments> nullBufferProvider() {
        return Stream.of(Arguments.of(null, 0, NullPointerException.class));
    }

    private static Stream<Arguments> negativePositionProvider() {
        return Stream.of(Arguments.of("xyz".toCharArray(), -3, ""));
    }

    private static Stream<Arguments> nullCharProvider() {
        return Stream.of(Arguments.of(new char[]{'a', '\0', 'b', 'c'}, 4, "a\u0000bc"));
    }

    private static Stream<Arguments> largeBufferProvider() {
        char[] manyX = new char[1000];
        java.util.Arrays.fill(manyX, 'x');
        return Stream.of(Arguments.of(manyX, 50, "x".repeat(50)));
    }

    private static Stream<Arguments> dynamicPositionProvider() {
        return Stream.of(Arguments.of("abcdef".toCharArray(), 3, "abc", 6, "abcdef"));
    }

    private static Stream<Arguments> positionBeyondBufferProvider() {
        return Stream.of(Arguments.of("short".toCharArray(), 10, ArrayIndexOutOfBoundsException.class));
    }

    @Test
    void testGetLastSnippetWhenNothingRead() throws IOException {
        fastReader = new FastReader(new StringReader(""));
        // No read operation performed – snippet should be empty.
        assertEquals("", fastReader.getLastSnippet(),
                "Snippet should be empty when no characters have been read");
    }

    @Test
    void testGetLastSnippetAfterReadingFewCharacters() throws IOException {
        fastReader = new FastReader(new StringReader("hello"));
        // Read first three characters
        assertEquals('h', fastReader.read());
        assertEquals('e', fastReader.read());
        assertEquals('l', fastReader.read());
        // The snippet should contain exactly the characters that have been read.
        assertEquals("hel", fastReader.getLastSnippet(),
                "Snippet must contain the characters that have been read so far");
    }

    @Test
    void testGetLastSnippetExactlyBufferSize() throws IOException {
        fastReader = new FastReader(new StringReader("abcdefghijklmnop"),
                CUSTOM_BUFFER_SIZE, CUSTOM_PUSHBACK_SIZE);
        // Read exactly CUSTOM_BUFFER_SIZE characters
        for (int i = 0; i < CUSTOM_BUFFER_SIZE; i++) {
            assertEquals('a' + i, fastReader.read());
        }
        // The snippet should now be the whole buffer content.
        assertEquals("abcdefghijklmnop", fastReader.getLastSnippet(),
                "Snippet should contain the full buffer when it is completely filled");
    }

    @Test
    void testGetLastSnippetAfterBufferWrapAround() throws IOException {
        // Build a string longer than the custom buffer to force at least one refill.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < CUSTOM_BUFFER_SIZE * 3; i++) {
            sb.append((char) ('a' + (i % 26)));
        }
        String longContent = sb.toString();
        fastReader = new FastReader(new StringReader(longContent),
                CUSTOM_BUFFER_SIZE, CUSTOM_PUSHBACK_SIZE);
        // Read more than one buffer length so that the internal buffer is refilled.
        int charsToRead = CUSTOM_BUFFER_SIZE * 2 + 5;
        for (int i = 0; i < charsToRead; i++) {
            fastReader.read();
        }
        // The snippet should contain the most recent CUSTOM_BUFFER_SIZE characters
        // that are currently stored in the buffer.
        String expectedSnippet = longContent.substring(charsToRead - CUSTOM_BUFFER_SIZE, charsToRead);
        assertEquals(expectedSnippet, fastReader.getLastSnippet(),
                "Snippet must reflect the last buffer‑sized window of characters read");
    }

    @Test
    void testGetLastSnippetWithNewlines() throws IOException {
        fastReader = new FastReader(new StringReader("ab\ncd\nef"));
        // Consume the whole stream
        while (fastReader.read() != -1) {
            // no‑op
        }
        // Verify that newlines are preserved in the snippet
        assertEquals("ab\ncd\nef", fastReader.getLastSnippet(),
                "Snippet should preserve line‑break characters");
    }

    @Test
    void testGetLastSnippetAfterPushback() throws IOException {
        fastReader = new FastReader(new StringReader("xyz"));
        // Read two characters
        assertEquals('x', fastReader.read());
        assertEquals('y', fastReader.read());
        // Push back the last character read ('y')
        fastReader.pushback('y');
        // After pushback, the next read should return the pushed character.
        assertEquals('y', fastReader.read());
        // The snippet should now contain the characters that are currently
        // in the buffer up to the current position: "xyy"
        assertEquals("xyy", fastReader.getLastSnippet(),
                "Snippet should reflect the buffer state after a pushback operation");
    }

    @ParameterizedTest(name = "[{index}] Empty buffer – position={1}")
    @MethodSource("emptyBufferProvider")
    void testEmptyBuffer(char[] buf, int pos, String expected) throws Exception {
        fastReader = new FastReader(new StringReader(""));
        injectState(fastReader, buf, pos);
        assertEquals(expected, fastReader.getLastSnippet(),
                "When position is 0 the snippet must be empty regardless of buffer contents.");
    }

    @ParameterizedTest(name = "[{index}] Partial buffer – position={1}")
    @MethodSource("partialBufferProvider")
    void testPartialBuffer(char[] buf, int pos, String expected) throws Exception {
        fastReader = new FastReader(new StringReader(""));
        injectState(fastReader, buf, pos);
        assertEquals(expected, fastReader.getLastSnippet(),
                "Snippet should contain characters up to the current position.");
    }

    @ParameterizedTest(name = "[{index}] Full buffer – position={1}")
    @MethodSource("fullBufferProvider")
    void testFullBuffer(char[] buf, int pos, String expected) throws Exception {
        fastReader = new FastReader(new StringReader(""));
        injectState(fastReader, buf, pos);
        assertEquals(expected, fastReader.getLastSnippet(),
                "When position equals buffer length the whole buffer must be returned.");
    }

    @ParameterizedTest(name = "[{index}] Unicode & special characters")
    @MethodSource("unicodeProvider")
    void testUnicodeAndSpecial(char[] buf, int pos, String expected) throws Exception {
        fastReader = new FastReader(new StringReader(""));
        injectState(fastReader, buf, pos);
        assertEquals(expected, fastReader.getLastSnippet(),
                "Method must correctly handle multi‑byte Unicode characters and newline characters.");
    }

    @ParameterizedTest(name = "[{index}] Immutability after external modification")
    @MethodSource("immutabilityProvider")
    void testImmutabilityAfterModification(char[] buf, int pos, String expected) throws Exception {
        fastReader = new FastReader(new StringReader(""));
        injectState(fastReader, buf.clone(), pos);
        String result = fastReader.getLastSnippet();
        // Mutate the original buffer after the call
        buf[0] = 'X';
        assertEquals(expected, result,
                "Returned string must be a copy, not a view of the internal buffer.");
    }

    @ParameterizedTest(name = "[{index}] Null buffer should throw NPE")
    @MethodSource("nullBufferProvider")
    void testNullBuffer(char[] buf, int pos, Class<? extends Throwable> exception) throws Exception {
        fastReader = new FastReader(new StringReader(""));
        injectState(fastReader, buf, pos);
        assertThrows(exception, fastReader::getLastSnippet,
                "A null internal buffer must cause NullPointerException.");
    }

    @ParameterizedTest(name = "[{index}] Negative position yields empty snippet")
    @MethodSource("negativePositionProvider")
    void testNegativePosition(char[] buf, int pos, String expected) throws Exception {
        fastReader = new FastReader(new StringReader(""));
        injectState(fastReader, buf, pos);
        assertEquals(expected, fastReader.getLastSnippet(),
                "Loop condition i < position is false for negative values, so empty string is expected.");
    }

    @ParameterizedTest(name = "[{index}] Buffer containing null character")
    @MethodSource("nullCharProvider")
    void testBufferWithNullChar(char[] buf, int pos, String expected) throws Exception {
        fastReader = new FastReader(new StringReader(""));
        injectState(fastReader, buf, pos);
        assertEquals(expected, fastReader.getLastSnippet(),
                "Method must include the '\\0' character in the resulting string.");
    }

    @ParameterizedTest(name = "[{index}] Large buffer partial snippet")
    @MethodSource("largeBufferProvider")
    void testLargeBufferPartialSnippet(char[] buf, int pos, String expected) throws Exception {
        fastReader = new FastReader(new StringReader(""));
        injectState(fastReader, buf, pos);
        assertEquals(expected, fastReader.getLastSnippet(),
                "Snippet should contain exactly 'position' characters even for large buffers.");
    }

    @Test
    void testDynamicPositionUpdate() throws Exception {
        char[] buffer = "abcdef".toCharArray();
        fastReader = new FastReader(new StringReader(""));
        // initial position = 3
        injectState(fastReader, buffer.clone(), 3);
        assertEquals("abc", fastReader.getLastSnippet(),
                "First call should reflect initial position.");
        // change position to 6 via reflection
        Field posField = FastReader.class.getDeclaredField("position");
        posField.setAccessible(true);
        posField.setInt(fastReader, 6);
        assertEquals("abcdef", fastReader.getLastSnippet(),
                "Second call must reflect the updated position.");
    }

    @ParameterizedTest(name = "[{index}] Position beyond buffer length throws AIOOBE")
    @MethodSource("positionBeyondBufferProvider")
    void testPositionBeyondBufferLength(char[] buf, int pos, Class<? extends Throwable> exception) throws Exception {
        fastReader = new FastReader(new StringReader(""));
        injectState(fastReader, buf, pos);
        assertThrows(exception, fastReader::getLastSnippet,
                "Method does not guard against position > buf.length, so it should throw.");
    }

    /**
     * Closes the underlying reader.
     *
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void close() throws IOException {
        if (in != null) {
            in.close();
        }
    }
}