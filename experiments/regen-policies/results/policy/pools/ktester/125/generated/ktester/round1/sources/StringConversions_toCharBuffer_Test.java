package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toCharBuffer_Test {

    /**
     * The mock Converter is not used by {@code StringConversions.toCharBuffer},
     *  but it is required by the method signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Provides a stream of arguments for the "null and non‑null source values" group.
     *
     * Each argument consists of:
     *   - the source object (may be null)
     *   - the expected string content of the resulting CharBuffer
     *   - a description used only for readability in the test name
     */
    static Stream<Arguments> sourceValuesProvider() {
        return Stream.of(// null input → literal "null"
        arguments(null, "null", "null input"), // empty String → empty CharBuffer
        arguments("", "", "empty String"), // regular String
        arguments("Hello, World!", "Hello, World!", "non‑empty String"), // Integer
        arguments(12345, "12345", "Integer"), // Double
        arguments(12.34, "12.34", "Double"), // StringBuilder (CharSequence)
        arguments(new StringBuilder("builder"), "builder", "StringBuilder"), // char[]
        arguments(new char[] { 'c', 'b', 'a' }, "cba", "char[]"), // custom object with overridden toString()
        arguments(new Object() {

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
        return Stream.of(arguments(Boolean.TRUE, "true", "Boolean true"), arguments(Boolean.FALSE, "false", "Boolean false"), arguments('A', "A", "Character instance"), arguments(new StringBuffer("buf"), "buf", "StringBuffer"), arguments(CharBuffer.wrap("abc"), "abc", "CharBuffer"), arguments(new char[] {}, "", "empty char[]"));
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
        // The implementation of asString(null) in StringConversions returns the literal "null"
        // (this mirrors the behaviour of Java's String.valueOf(null)).
        assertEquals("null", result.toString(), "CharBuffer should contain the string \"null\" for a null input");
    }

    @Test
    void toCharBuffer_WithCharArray_ReturnsCharBufferOfArrayContents() {
        char[] chars = new char[] { 'a', 'b', 'c' };
        CharBuffer result = StringConversions.toCharBuffer(chars, mockConverter);
        assertNotNull(result, "Resulting CharBuffer should not be null");
        // The asString conversion for a char[] yields a new String constructed from the array.
        assertEquals("abc", result.toString(), "CharBuffer should contain the characters from the array");
    }

    @ParameterizedTest(name = "toCharBuffer – {2}")
    @MethodSource("sourceValuesProvider")
    void toCharBuffer_VariousSourceValues(Object from, String expectedContent, String _description) {
        CharBuffer result = StringConversions.toCharBuffer(from, mockConverter);
        assertNotNull(result, "Result should never be null");
        assertEquals(expectedContent, result.toString(), () -> "Unexpected CharBuffer content for input: " + from);
        // The converter must never be consulted.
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

    /**
     * Tests that a non‑null {@link Converter} argument is ignored.
     */
    @Test
    void toCharBuffer_WithNonNullConverter_Ignored() {
        // A mock Converter that would throw if its convert method is called.
        Converter throwingConverter = mock(Converter.class);
        doThrow(new RuntimeException("Converter should not be invoked")).when(throwingConverter).convert(any(), any());
        CharBuffer result = StringConversions.toCharBuffer("ignored", throwingConverter);
        assertNotNull(result);
        assertEquals("ignored", result.toString(), "Method must ignore the supplied Converter and use the source's toString()");
    }

    @Test
    void toCharBuffer_WithNullSourceAndNonNullConverter_Ignored() {
        // A mock Converter that would throw if its convert method is called.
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
