package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringConversions_toCharBuffer_Test {

    //     @Mock
    private Converter mockConverter;

    /**
     * Provides a stream of arguments for the “null and non‑null source values” group.
     */
    static Stream<Arguments> sourceValuesProvider() {
        return Stream.of(Arguments.of(null, "null", "null input"), Arguments.of("", "", "empty String"), Arguments.of("Hello, World!", "Hello, World!", "non‑empty String"), Arguments.of(12345, "12345", "Integer"), Arguments.of(12.34, "12.34", "Double"), Arguments.of(new StringBuilder("builder"), "builder", "StringBuilder"), Arguments.of(new char[] { 'c', 'b', 'a' }, "cba", "char[]"), Arguments.of(new Object() {

            @Override
            public String toString() {
                return "customObject";
            }
        }, "customObject", "custom toString object"));
    }

    /**
     * Provides arguments for primitive wrapper and other CharSequence types.
     */
    static Stream<Arguments> primitiveWrapperProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, "true", "Boolean true"), Arguments.of(Boolean.FALSE, "false", "Boolean false"), Arguments.of('A', "A", "Character instance"), Arguments.of(new StringBuffer("buf"), "buf", "StringBuffer"), Arguments.of(CharBuffer.wrap("abc"), "abc", "CharBuffer"), Arguments.of(new char[] {}, "", "empty char[]"));
    }

    @Test
    void toCharBuffer_WithString_ReturnsMatchingCharBuffer() {
        CharBuffer result = StringConversions.toCharBuffer("hello world", mockConverter);
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals("hello world", result.toString(), "CharBuffer should contain the original string");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toCharBuffer_WithInteger_ReturnsCharBufferOfStringRepresentation() {
        CharBuffer result = StringConversions.toCharBuffer(12345, mockConverter);
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals("12345", result.toString(), "CharBuffer should contain the integer's string representation");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toCharBuffer_WithNull_ReturnsCharBufferContainingNullString() {
        CharBuffer result = StringConversions.toCharBuffer(null, mockConverter);
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals("null", result.toString(), "CharBuffer should contain the string \"null\" for a null input");
    }

    @Test
    void toCharBuffer_WithCharArray_ReturnsCharBufferOfArrayContents() {
        char[] chars = new char[] { 'a', 'b', 'c' };
        CharBuffer result = StringConversions.toCharBuffer(chars, mockConverter);
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals("abc", result.toString(), "CharBuffer should contain the characters from the array");
    }

    @ParameterizedTest(name = "toCharBuffer – {2}")
    @MethodSource("sourceValuesProvider")
    void toCharBuffer_VariousSourceValues(Object from, String expectedContent, String _description) {
        CharBuffer result = StringConversions.toCharBuffer(from, mockConverter);
        assertNotNull(result, "Result should never be null");
        assertEquals(expectedContent, result.toString(), () -> "Unexpected CharBuffer content for input: " + from);
        verifyNoInteractions(mockConverter);
    }

    @ParameterizedTest(name = "toCharBuffer – {2}")
    @MethodSource("primitiveWrapperProvider")
    void toCharBuffer_PrimitiveWrappersAndCharSequences(Object from, String expected, String _desc) {
        CharBuffer result = StringConversions.toCharBuffer(from, mockConverter);
        assertNotNull(result);
        assertEquals(expected, result.toString());
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toCharBuffer_WithNonNullConverter_Ignored() {
        Converter throwingConverter = mock(Converter.class);
        doThrow(new RuntimeException("Converter should not be invoked")).when(throwingConverter).convert(any(), any());
        CharBuffer result = StringConversions.toCharBuffer("ignored", throwingConverter);
        assertNotNull(result);
        assertEquals("ignored", result.toString(), "Method must ignore the supplied Converter and use the source's toString()");
    }

    @Test
    void toCharBuffer_WithNullSourceAndNonNullConverter_Ignored() {
        Converter throwingConverter = mock(Converter.class);
        doThrow(new RuntimeException("Converter should not be invoked")).when(throwingConverter).convert(any(), any());
        CharBuffer result = StringConversions.toCharBuffer(null, throwingConverter);
        assertNotNull(result);
        assertEquals("null", result.toString(), "Even with a non‑null Converter, null source should yield literal \"null\"");
    }

    @Test
    void toCharBuffer_SourceToStringThrows_RuntimeExceptionPropagated() {
        Object badObject = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("boom");
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toCharBuffer(badObject, mockConverter), "Exception from source's toString() must propagate");
        assertEquals("boom", ex.getMessage());
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toCharBuffer_CustomCharSequenceToStringThrows_IllegalStateExceptionPropagated() {
        CharSequence badSeq = new CharSequence() {

            @Override
            public int length() {
                return 3;
            }

            @Override
            public char charAt(int index) {
                return "abc".charAt(index);
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return "abc".subSequence(start, end);
            }

            @Override
            public String toString() {
                throw new IllegalStateException("charSeq fail");
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StringConversions.toCharBuffer(badSeq, mockConverter), "Exception from CharSequence.toString() must propagate");
        assertEquals("charSeq fail", ex.getMessage());
        verifyNoInteractions(mockConverter);
    }
}
