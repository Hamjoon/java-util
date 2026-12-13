package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toString_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    /**
     * Simple placeholder type used only for the custom‑converter test.
     */
    static class MyCustomType {
        // No content needed.
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class now requires a ConverterOptions instance.
        // Using a default (empty) options object is sufficient for the tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        converter = null;
    }

    static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// CharBuffer input
        Arguments.of(CharBuffer.wrap("sample"), "sample"), // String input
        Arguments.of("plainString", "plainString"), // char[] input
        Arguments.of(new char[] { 'a', 'b', 'c' }, "abc"), // ByteBuffer input (UTF‑8 bytes)
        Arguments.of(ByteBuffer.wrap("bytes".getBytes(StandardCharsets.UTF_8)), "bytes"));
    }

    static Stream<Arguments> stringBuilderProvider() {
        return Stream.of(Arguments.of(new StringBuilder("builder"), "builder"));
    }

    static Stream<Arguments> stringBufferProvider() {
        return Stream.of(Arguments.of(new StringBuffer("buffer"), "buffer"));
    }

    static Stream<Arguments> byteArrayProvider() {
        return Stream.of(// ASCII characters
        Arguments.of(new byte[] { 'J', 'a', 'v', 'a' }, "Java"), // Multi‑byte UTF‑8 character (é)
        Arguments.of("é".getBytes(StandardCharsets.UTF_8), "é"));
    }

    static Stream<Arguments> emptyInputsProvider() {
        return Stream.of(// empty String
        Arguments.of("", ""), // empty char[]
        Arguments.of(new char[0], ""), // empty ByteBuffer
        Arguments.of(ByteBuffer.allocate(0), ""));
    }

    @Test
    void toString_WithStringInput_ReturnsSameString() {
        String source = "Hello, World!";
        String result = CharBufferConversions.toString(source, converter);
        assertEquals(source, result, "toString should return the original string value");
    }

    @Test
    void toString_WithCharBufferInput_ReturnsSameString() {
        CharBuffer source = CharBuffer.wrap("CharBuffer Content");
        String result = CharBufferConversions.toString(source, converter);
        assertEquals(source.toString(), result, "toString should correctly handle a CharBuffer input");
    }

    @Test
    void toString_WithByteArrayInput_ConvertsViaConverter() {
        // default charset (UTF‑8 compatible for ASCII)
        byte[] source = "ByteArray".getBytes();
        String result = CharBufferConversions.toString(source, converter);
        assertEquals("ByteArray", result, "toString should convert a byte[] to a CharBuffer and then to a String");
    }

    @Test
    void toString_WithEmptyCharArray_ReturnsEmptyString() {
        char[] source = new char[0];
        String result = CharBufferConversions.toString(source, converter);
        assertEquals("", result, "toString should return an empty string for an empty char[]");
    }

    /**
     * --------------------------------------------------------------
     *  Group: Valid conversions
     *  --------------------------------------------------------------
     */
    @ParameterizedTest(name = "[Valid] case {index}: from={0}")
    @MethodSource("validConversionsProvider")
    void toString_ValidConversions(Object from, String expected) {
        // The JSON specifies a null converter for these cases – we pass null explicitly.
        String result = CharBufferConversions.toString(from, null);
        assertEquals(expected, result);
    }

    /**
     * --------------------------------------------------------------
     *  Group: StringBuilder conversion
     *  --------------------------------------------------------------
     */
    @ParameterizedTest(name = "[StringBuilder] case {index}: from={0}")
    @MethodSource("stringBuilderProvider")
    void toString_StringBuilderConversion(StringBuilder from, String expected) {
        String result = CharBufferConversions.toString(from, null);
        assertEquals(expected, result);
    }

    /**
     * --------------------------------------------------------------
     *  Group: StringBuffer conversion
     *  --------------------------------------------------------------
     */
    @ParameterizedTest(name = "[StringBuffer] case {index}: from={0}")
    @MethodSource("stringBufferProvider")
    void toString_StringBufferConversion(StringBuffer from, String expected) {
        String result = CharBufferConversions.toString(from, null);
        assertEquals(expected, result);
    }

    /**
     * --------------------------------------------------------------
     *  Group: byte[] conversion (UTF‑8)
     *  --------------------------------------------------------------
     */
    @ParameterizedTest(name = "[byte[]] case {index}: from={0}")
    @MethodSource("byteArrayProvider")
    void toString_ByteArrayConversion(byte[] from, String expected) {
        String result = CharBufferConversions.toString(from, null);
        assertEquals(expected, result);
    }

    /**
     * --------------------------------------------------------------
     *  Group: ByteBuffer with non‑zero position/limit
     *  --------------------------------------------------------------
     */
    @Test
    void toString_ByteBufferWithSlice_ShouldDecodeOnlySlice() {
        // Build a ByteBuffer with padding bytes and a slice that contains "abc"
        ByteBuffer buffer = ByteBuffer.wrap(new byte[] { 0, (byte) 'a', (byte) 'b', (byte) 'c', 0 });
        buffer.position(1);
        // slice is bytes 1..3 inclusive
        buffer.limit(4);
        String result = CharBufferConversions.toString(buffer, null);
        assertEquals("abc", result, "Only the defined slice should be decoded");
    }

    /**
     * --------------------------------------------------------------
     *  Group: Empty inputs
     *  --------------------------------------------------------------
     */
    @ParameterizedTest(name = "[Empty] case {index}: from={0}")
    @MethodSource("emptyInputsProvider")
    void toString_EmptyInputs(Object from, String expected) {
        String result = CharBufferConversions.toString(from, null);
        assertEquals(expected, result);
    }

    /**
     * --------------------------------------------------------------
     *  Group: Null source handling
     *  --------------------------------------------------------------
     */
    @Test
    void toString_NullSource_ShouldThrowNPE() {
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toString(null, null), "Passing a null source object should result in NullPointerException");
    }

    /**
     * --------------------------------------------------------------
     *  Group: Custom Converter usage
     *  --------------------------------------------------------------
     */
    @Test
    void toString_CustomConverter_ShouldReturnConvertedValue() {
        // Arrange – a dummy source of a custom type.
        Object customSource = new MyCustomType();
        // Mock a Converter that returns a predefined CharBuffer irrespective of input.
        Converter customConverter = mock(Converter.class);
        when(customConverter.convert(any(), eq(CharBuffer.class))).thenReturn(CharBuffer.wrap("converted"));
        // Act
        String result = CharBufferConversions.toString(customSource, customConverter);
        // Assert
        assertEquals("converted", result, "Custom converter should dictate the resulting string");
        // Verify that the mock was indeed invoked with the expected arguments.
        verify(customConverter, times(1)).convert(customSource, CharBuffer.class);
    }
}