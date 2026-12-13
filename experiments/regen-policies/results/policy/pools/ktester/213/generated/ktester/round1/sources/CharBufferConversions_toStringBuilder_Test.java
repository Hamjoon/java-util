package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.CharBuffer;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toStringBuilder_Test {

    /**
     * Shared {@link Converter} instance used by all test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we only need a concrete instance.
        // An anonymous subclass provides the required concrete type.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// CharBuffer input
        arguments(CharBuffer.wrap("abc"), "abc", "CharBuffer input should produce identical content"), // String input
        arguments("Hello, World!", "Hello, World!", "Plain String should be copied verbatim"), // Empty String input
        arguments("", "", "Empty String should result in empty StringBuilder"), // char[] input
        arguments(new char[] { 'J', 'a', 'v', 'a' }, "Java", "char[] should be converted preserving order"), // ByteBuffer (UTF‑8) input
        arguments(ByteBuffer.wrap("abc".getBytes(StandardCharsets.UTF_8)), "abc", "ByteBuffer containing UTF‑8 bytes should decode correctly"), // byte[] (UTF‑8) input
        arguments("xyz".getBytes(StandardCharsets.UTF_8), "xyz", "byte[] containing UTF‑8 bytes should decode correctly"), // Map with VALUE key
        arguments(Collections.singletonMap(MapConversions.VALUE, "mapValue"), "mapValue", "Map containing the special VALUE key should use its value"));
    }

    @Test
    void toStringBuilder_fromString_returnsMatchingStringBuilder() {
        // GIVEN
        String source = "hello world";
        // WHEN
        StringBuilder result = CharBufferConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result, "Resulting StringBuilder should not be null");
        assertEquals(source, result.toString(), "StringBuilder content must match the original String");
    }

    @Test
    void toStringBuilder_fromCharBuffer_returnsMatchingStringBuilder() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("char buffer content");
        // WHEN
        StringBuilder result = CharBufferConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(source.toString(), result.toString(), "StringBuilder content must match the CharBuffer content");
    }

    @Test
    void toStringBuilder_fromCharArray_returnsMatchingStringBuilder() {
        // GIVEN
        char[] source = new char[] { 'a', 'b', 'c', '1', '2', '3' };
        String expected = new String(source);
        // WHEN
        StringBuilder result = CharBufferConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.toString(), "StringBuilder content must match the char[] conversion");
    }

    @Test
    void toStringBuilder_fromEmptyString_returnsEmptyStringBuilder() {
        // GIVEN
        String source = "";
        // WHEN
        StringBuilder result = CharBufferConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals("", result.toString(), "StringBuilder should be empty when source string is empty");
    }

    @Test
    void toStringBuilder_fromNull_returnsNullStringBuilder() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        // The contract of CharBufferConversions is to forward the conversion to the
        // Converter. The default Converter returns null for a null source when the
        // target type is an object, so we expect a NullPointerException when the
        // resulting CharBuffer is used to construct a StringBuilder.
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toStringBuilder(source, converter), "Converting a null source should result in NPE from StringBuilder constructor");
    }

    @Test
    void toStringBuilder_fromNull_returnsEmptyStringBuilder() {
        // GIVEN
        Object source = null;
        // WHEN
        StringBuilder result = CharBufferConversions.toStringBuilder(source, converter);
        // THEN
        // The default Converter treats a null source as an empty CharBuffer,
        // resulting in an empty StringBuilder.
        assertNotNull(result, "Result should not be null");
        assertEquals("", result.toString(), "Converting a null source should yield an empty StringBuilder");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("normalConversionProvider")
    void toStringBuilder_normalConversions(Object source, String expected, String description) {
        // WHEN
        StringBuilder result = CharBufferConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result, "Result must not be null for: " + description);
        assertEquals(expected, result.toString(), "Unexpected StringBuilder content for: " + description);
    }

    @Test
    void toStringBuilder_customConverterOverridesDefault() {
        // GIVEN: a source that the default converter cannot handle (Integer)
        Integer source = 123;
        // Create a mock Converter that returns a specific CharBuffer when asked for one.
        Converter custom = Mockito.mock(Converter.class);
        Mockito.when(custom.convert(Mockito.eq(source), Mockito.eq(CharBuffer.class))).thenReturn(CharBuffer.wrap("converted"));
        // WHEN
        StringBuilder result = CharBufferConversions.toStringBuilder(source, custom);
        // THEN
        assertNotNull(result);
        assertEquals("converted", result.toString(), "Custom converter should dictate the final StringBuilder content");
    }

    @Test
    void toStringBuilder_unsupportedSource_throwsIllegalArgumentException() {
        // GIVEN
        // not a supported type
        Object source = new Object();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toStringBuilder(source, converter), "Unsupported source types should trigger IllegalArgumentException");
    }

    @Test
    void toStringBuilder_converterReturnsNull_throwsNullPointerException() {
        // GIVEN
        String source = "any";
        // Mock a Converter that returns null for CharBuffer conversion
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(Mockito.eq(source), Mockito.eq(CharBuffer.class))).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toStringBuilder(source, mock), "A null CharBuffer from the converter should cause NPE in StringBuilder ctor");
    }

    @Test
    void toStringBuilder_fromNull_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        // The default Converter returns null for a null source when the target type is
        // an object, so we expect a NullPointerException when the resulting CharBuffer
        // is used to construct a StringBuilder.
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toStringBuilder(source, converter), "Converting a null source should result in NPE from StringBuilder constructor");
    }
}
