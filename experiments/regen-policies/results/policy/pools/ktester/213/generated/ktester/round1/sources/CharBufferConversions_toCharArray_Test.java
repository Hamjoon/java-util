package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.jupiter.api.*;
import java.nio.CharBuffer;
import static com.cedarsoftware.util.ArrayUtilities.EMPTY_CHAR_ARRAY;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toCharArray_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The default Converter can handle the built‑in types we need for the happy‑path tests.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to release; the static Converter will be garbage‑collected.
        converter = null;
    }

    /**
     * Parameter source for empty‑buffer scenarios (empty String & null).
     */
    private static Stream<Arguments> emptyBufferScenarios() {
        return Stream.of(// empty String → empty CharBuffer → EMPTY_CHAR_ARRAY
        Arguments.of("", converter, EMPTY_CHAR_ARRAY), // null source handled by a “null‑safe” converter (returns empty buffer)
        Arguments.of(null, nullSafeConverter(), EMPTY_CHAR_ARRAY));
    }

    /**
     * Parameter source for non‑empty String conversion.
     */
    private static Stream<Arguments> nonEmptyStringScenarios() {
        return Stream.of(Arguments.of("hello", new char[] { 'h', 'e', 'l', 'l', 'o' }), Arguments.of("builder", new char[] { 'b', 'u', 'i', 'l', 'd', 'e', 'r' }));
    }

    /**
     * Returns a Converter that safely converts {@code null} into an empty {@link CharBuffer}.
     * This mimics the behaviour of the hypothetical {@code NullSafeConverter.INSTANCE}
     * referenced in the JSON test data.
     */
    private static Converter nullSafeConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(isNull(), eq(CharBuffer.class))).thenReturn(CharBuffer.allocate(0));
        // For any non‑null input we delegate to the real converter to avoid masking bugs.
        when(mock.convert(any(), eq(CharBuffer.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            return CharBufferConversions.toCharBuffer(src, converter);
        });
        return mock;
    }

    @Test
    void toCharArray_fromNonEmptyCharBuffer_returnsCorrectArray() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("hello".toCharArray());
        // WHEN
        char[] result = CharBufferConversions.toCharArray(source, converter);
        // THEN
        assertArrayEquals(new char[] { 'h', 'e', 'l', 'l', 'o' }, result);
    }

    @Test
    void toCharArray_fromEmptyCharBuffer_returnsEmptyConstant() {
        // GIVEN
        // empty buffer, hasRemaining() == false
        CharBuffer source = CharBuffer.allocate(0);
        // WHEN
        char[] result = CharBufferConversions.toCharArray(source, converter);
        // THEN
        // The implementation returns the shared EMPTY_CHAR_ARRAY constant.
        assertSame(EMPTY_CHAR_ARRAY, result);
        assertEquals(0, result.length);
    }

    @Test
    void toCharArray_fromString_returnsCharArray() {
        // GIVEN
        String source = "world";
        // WHEN
        char[] result = CharBufferConversions.toCharArray(source, converter);
        // THEN
        assertArrayEquals(new char[] { 'w', 'o', 'r', 'l', 'd' }, result);
    }

    @Test
    void toCharArray_fromNull_returnsEmptyConstant() {
        // GIVEN
        Object source = null;
        // WHEN
        char[] result = CharBufferConversions.toCharArray(source, converter);
        // THEN
        // Converting null to a CharBuffer yields an empty buffer, so we get the EMPTY_CHAR_ARRAY.
        assertSame(EMPTY_CHAR_ARRAY, result);
        assertEquals(0, result.length);
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("emptyBufferScenarios")
    void toCharArray_emptyBufferScenarios(Object from, Converter conv, char[] expected) {
        char[] result = CharBufferConversions.toCharArray(from, conv);
        // The method should return the shared constant instance for empty results.
        assertSame(expected, result);
        assertEquals(0, result.length);
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\"")
    @MethodSource("nonEmptyStringScenarios")
    void toCharArray_nonEmptyString(String from, char[] expected) {
        char[] result = CharBufferConversions.toCharArray(from, converter);
        assertArrayEquals(expected, result);
    }

    @Test
    void toCharArray_fromCharBufferWithRemainingCharacters() {
        CharBuffer source = CharBuffer.wrap("world".toCharArray());
        char[] result = CharBufferConversions.toCharArray(source, converter);
        assertArrayEquals(new char[] { 'w', 'o', 'r', 'l', 'd' }, result);
    }

    @Test
    void toCharArray_fromStringBuilder_isConverted() {
        StringBuilder sb = new StringBuilder("builder");
        char[] result = CharBufferConversions.toCharArray(sb, converter);
        assertArrayEquals(new char[] { 'b', 'u', 'i', 'l', 'd', 'e', 'r' }, result);
    }

    @Test
    void toCharArray_fromCharArray_isWrappedAndCopied() {
        char[] src = new char[] { 'a', 'b', 'c' };
        char[] result = CharBufferConversions.toCharArray(src, converter);
        assertArrayEquals(new char[] { 'a', 'b', 'c' }, result);
    }

    @Test
    void toCharArray_customConverterReturnsPredefinedCharBuffer() {
        // Mock a Converter that always returns a CharBuffer containing "xy"
        Converter mock = mock(Converter.class);
        CharBuffer predefined = CharBuffer.wrap(new char[] { 'x', 'y' });
        when(mock.convert(any(), eq(CharBuffer.class))).thenReturn(predefined);
        char[] result = CharBufferConversions.toCharArray("any", mock);
        assertArrayEquals(new char[] { 'x', 'y' }, result);
        // Verify that the mock was indeed consulted
        verify(mock).convert(eq("any"), eq(CharBuffer.class));
    }

    @Test
    void toCharArray_converterWithOffsetPosition_returnsRemainingOnly() {
        // Converter returns a buffer for "abcde" but with position set to 2 -> "cde"
        Converter mock = mock(Converter.class);
        CharBuffer buffer = CharBuffer.wrap("abcde".toCharArray());
        // skip 'a' and 'b'
        buffer.position(2);
        when(mock.convert(any(), eq(CharBuffer.class))).thenReturn(buffer);
        char[] result = CharBufferConversions.toCharArray("unused", mock);
        assertArrayEquals(new char[] { 'c', 'd', 'e' }, result);
    }

    @Test
    void toCharArray_largeInputSize_isHandledCorrectly() {
        // 1,000 'z' characters
        StringBuilder sb = new StringBuilder(1000);
        sb.append("z".repeat(1000));
        char[] result = CharBufferConversions.toCharArray(sb.toString(), converter);
        assertEquals(1000, result.length);
        for (char c : result) {
            assertEquals('z', c);
        }
    }

    @Test
    void toCharArray_returnedArrayIsImmutableAgainstSourceBufferChanges() {
        CharBuffer source = CharBuffer.wrap(new char[] { 'p', 'q', 'r' });
        char[] result = CharBufferConversions.toCharArray(source, converter);
        // Mutate the original buffer after conversion
        source.put(0, 'z');
        // The previously returned array must stay unchanged
        assertArrayEquals(new char[] { 'p', 'q', 'r' }, result);
    }

    @Test
    void toCharArray_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toCharArray("any", null));
    }

    @Test
    void toCharArray_converterThrowsRuntimeException_propagates() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(CharBuffer.class))).thenThrow(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CharBufferConversions.toCharArray("trigger", mock));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void toCharArray_converterReturnsNull_throwsNullPointerException() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(CharBuffer.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toCharArray("nullbuffer", mock));
    }

    @Test
    void toCharArray_converterReturnsWrongType_throwsClassCastException() {
        Converter mock = mock(Converter.class);
        // Return an object that is NOT a CharBuffer (cast to CharBuffer to satisfy compile‑time)
        when(mock.convert(any(), eq(CharBuffer.class))).thenAnswer(invocation -> (CharBuffer) (Object) new Object());
        assertThrows(ClassCastException.class, () -> CharBufferConversions.toCharArray("wrongtype", mock));
    }

    @Test
    void toCharArray_unsupportedSourceType_throwsIllegalArgumentException() {
        // The default Converter cannot turn a plain Object into a CharBuffer.
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toCharArray(unsupported, converter));
    }
}
