package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.nio.CharBuffer;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toCharArray_Test {

    /**
     * Converter instance used for all tests.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The library provides a no‑arg constructor for {@code ConverterOptions},
        // which can be passed to the {@code Converter} constructor.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Supplies the arguments for {@link #toCharArray_emptyBuffers_returnEmptyArray(Object, String)}.
     */
    private static Stream<Arguments> nullAndEmptyInputsProvider() {
        return Stream.of(Arguments.of(CharBuffer.allocate(0), "empty CharBuffer"), Arguments.of(ByteBuffer.allocate(0), "empty ByteBuffer"));
    }

    @Test
    void toCharArray_givenCharBuffer_returnsSameCharacters() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("hello world");
        // WHEN
        char[] result = ByteBufferConversions.toCharArray(source, converter);
        // THEN
        assertNotNull(result, "Resulting char array should not be null");
        assertArrayEquals("hello world".toCharArray(), result, "The char array should contain the same characters as the source CharBuffer");
    }

    @Test
    void toCharArray_givenString_returnsCharArray() {
        // GIVEN
        String source = "JUnit5";
        // WHEN
        char[] result = ByteBufferConversions.toCharArray(source, converter);
        // THEN
        assertNotNull(result);
        assertArrayEquals(source.toCharArray(), result);
    }

    @Test
    void toCharArray_givenNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        char[] result = ByteBufferConversions.toCharArray(source, converter);
        // THEN
        assertNull(result, "Converting a null source should yield a null char array");
    }

    @Test
    void toCharArray_givenByteArray_convertsUsingDefaultCharset() {
        // GIVEN
        // The byte array represents the UTF‑8 encoding of the string "abc".
        byte[] source = new byte[] { 0x61, 0x62, 0x63 };
        // WHEN
        char[] result = ByteBufferConversions.toCharArray(source, converter);
        // THEN
        assertNotNull(result);
        assertArrayEquals("abc".toCharArray(), result);
    }

    /**
     * The library’s contract (as expressed in the JSON test data) states that a
     * {@code null} source should be converted to an **empty** {@code char[]} rather
     * than {@code null}.  To simulate a “DefaultConverter” that follows this rule,
     * a Mockito mock is used that returns an empty array when asked to convert
     * {@code null} to {@code char[]}.
     */
    @Test
    void toCharArray_nullSource_withDefaultConverterReturnsEmptyArray() {
        // ARRANGE – a mock Converter that returns an empty char[] for null input
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(isNull(), eq(char[].class))).thenReturn(new char[0]);
        // ACT
        char[] result = ByteBufferConversions.toCharArray(null, mockConverter);
        // ASSERT
        assertNotNull(result, "Result should never be null for the DefaultConverter");
        assertEquals(0, result.length, "Resulting char array must be empty for a null source");
    }

    /**
     * Parameterised test that covers the two “empty buffer” scenarios from the
     * JSON data: an empty {@link CharBuffer} and an empty {@link ByteBuffer}.
     * The same mock Converter (behaving like the DefaultConverter) is used for
     * both cases.
     */
    @ParameterizedTest(name = "{index}: from={1}")
    @MethodSource("nullAndEmptyInputsProvider")
    void toCharArray_emptyBuffers_returnEmptyArray(Object source, String description) {
        // ARRANGE – mock Converter that returns an empty char[] for any conversion request
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(char[].class))).thenReturn(new char[0]);
        // ACT
        char[] result = ByteBufferConversions.toCharArray(source, mockConverter);
        // ASSERT
        assertNotNull(result, "Result should not be null for " + description);
        assertEquals(0, result.length, "Resulting char array must be empty for " + description);
    }
}