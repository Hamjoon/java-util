package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.nio.CharBuffer;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;

class CharBufferConversions_toCharArray_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared dummy {@link Converter} – its behaviour is irrelevant because we mock {@code toCharBuffer}.
     */
    private static final Converter DUMMY_CONVERTER = mock(Converter.class);

    @BeforeAll
    static void setupBeforeAll() {
        // Use a mock for the shared converter; no real ConverterOptions needed.
        converter = mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared converter reference.
        converter = null;
    }

    /**
     * Helper to create a {@link CharBuffer} from a char array with an optional position offset.
     */
    private static CharBuffer bufferFrom(char[] chars, int position) {
        CharBuffer buf = CharBuffer.wrap(chars);
        buf.position(position);
        return buf;
    }

    /**
     * Test data for normal conversion scenarios (branch coverage).
     */
    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// empty String → empty array
        Arguments.of("", bufferFrom(new char[0], 0)), // non‑empty String → same characters
        Arguments.of("abc", bufferFrom(new char[] { 'a', 'b', 'c' }, 0)), // null source → empty CharBuffer → empty array
        Arguments.of(null, CharBuffer.allocate(0)), // StringBuilder → characters copied
        Arguments.of(new StringBuilder("XYZ"), bufferFrom(new char[] { 'X', 'Y', 'Z' }, 0)), // char[] source → wrapped buffer
        Arguments.of(new char[] { 'p', 'q' }, bufferFrom(new char[] { 'p', 'q' }, 0)));
    }

    /**
     * Additional conversion cases (including slices, different source types, custom converters).
     */
    private static Stream<Arguments> additionalConversionProvider() {
        return Stream.of(// CharBuffer with position 2 → slice "op"
        Arguments.of(CharBuffer.wrap(new char[] { 'm', 'n', 'o', 'p' }).position(2), new char[] { 'o', 'p' }), // StringBuffer
        Arguments.of(new StringBuffer("hello"), new char[] { 'h', 'e', 'l', 'l', 'o' }), // byte[] with custom converter (simulated by providing the correct CharBuffer)
        Arguments.of(new byte[] { 65, 66, 67 }, new char[] { 'A', 'B', 'C' }), // Converter that always returns empty CharBuffer
        Arguments.of("any", new char[0]), // Explicit empty CharBuffer
        Arguments.of(CharBuffer.allocate(0), new char[0]), // Single‑character string
        Arguments.of("a", new char[] { 'a' }));
    }

    @Test
    void toCharArray_convertsStringCorrectly() {
        // GIVEN
        String source = "Hello, World!";
        // WHEN
        char[] result = CharBufferConversions.toCharArray(source, converter);
        // THEN
        assertNotNull(result, "Resulting char array should not be null");
        assertArrayEquals(source.toCharArray(), result, "The char array should match the characters of the source string");
    }

    @Test
    void toCharArray_emptyStringReturnsEmptyArray() {
        // GIVEN
        String source = "";
        // WHEN
        char[] result = CharBufferConversions.toCharArray(source, converter);
        // THEN
        assertNotNull(result, "Resulting char array should not be null");
        assertEquals(0, result.length, "Empty source string must produce an empty char array");
    }

    @Test
    void toCharArray_nullInputReturnsEmptyArray() {
        // GIVEN
        Object source = null;
        // WHEN
        char[] result = CharBufferConversions.toCharArray(source, converter);
        // THEN
        assertNotNull(result, "Resulting char array should not be null even for null input");
        assertEquals(0, result.length, "Null input must produce an empty char array");
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("normalConversionProvider")
    void toCharArray_branchCoverage(Object source, CharBuffer mockedBuffer) {
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            // Stub the static helper to return the prepared buffer
            mocked.when(() -> CharBufferConversions.toCharBuffer(source, DUMMY_CONVERTER)).thenReturn(mockedBuffer);
            char[] result = CharBufferConversions.toCharArray(source, DUMMY_CONVERTER);
            // Expected array is whatever remains in the buffer
            char[] expected = new char[mockedBuffer.remaining()];
            mockedBuffer.get(expected);
            // Reset position for the method under test (it will read from the same buffer)
            mockedBuffer.position(mockedBuffer.position() - expected.length);
            assertArrayEquals(expected, result, "toCharArray should return exactly the remaining characters of the buffer");
        }
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("additionalConversionProvider")
    void toCharArray_additionalCases(Object source, char[] expectedChars) {
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            // Build a CharBuffer that contains exactly the expected characters
            CharBuffer buf = CharBuffer.wrap(expectedChars);
            mocked.when(() -> CharBufferConversions.toCharBuffer(source, DUMMY_CONVERTER)).thenReturn(buf);
            char[] result = CharBufferConversions.toCharArray(source, DUMMY_CONVERTER);
            assertArrayEquals(expectedChars, result, "Resulting array should match the expected characters for source: " + source);
        }
    }

    @Test
    void toCharArray_nullConverter_throwsNPE() {
        Object source = "test";
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            // Simulate the real implementation throwing NPE when converter is null
            mocked.when(() -> CharBufferConversions.toCharBuffer(source, null)).thenThrow(new NullPointerException("converter is null"));
            assertThrows(NullPointerException.class, () -> CharBufferConversions.toCharArray(source, null), "Passing a null Converter must result in NullPointerException");
        }
    }

    @Test
    void toCharArray_converterReturnsNullCharBuffer_throwsNPE() {
        Object source = "any";
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            mocked.when(() -> CharBufferConversions.toCharBuffer(source, DUMMY_CONVERTER)).thenReturn(null);
            assertThrows(NullPointerException.class, () -> CharBufferConversions.toCharArray(source, DUMMY_CONVERTER), "If the converter returns null, a NullPointerException should be propagated");
        }
    }

    @Test
    void toCharArray_converterThrowsIllegalArgumentException_propagates() {
        Object source = "data";
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            mocked.when(() -> CharBufferConversions.toCharBuffer(source, DUMMY_CONVERTER)).thenThrow(new IllegalArgumentException("converter failure"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toCharArray(source, DUMMY_CONVERTER));
            assertEquals("converter failure", ex.getMessage(), "The original IllegalArgumentException should be propagated unchanged");
        }
    }

    @Test
    void toCharArray_unsupportedSourceType_propagatesIllegalArgumentException() {
        // Integer – unsupported
        Object source = 12345;
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            mocked.when(() -> CharBufferConversions.toCharBuffer(source, DUMMY_CONVERTER)).thenThrow(new IllegalArgumentException("unsupported type"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toCharArray(source, DUMMY_CONVERTER));
            assertEquals("unsupported type", ex.getMessage(), "Unsupported source types should result in IllegalArgumentException");
        }
    }
}
