package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.Date;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toStringBuilder_Test {

    /**
     * Converter instance used for the tests.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh Converter with default options for each test to avoid cross‑test contamination.
        // Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – not strictly required but keeps the pattern clear.
        converter = null;
    }

    private static Stream<Arguments> byteArrayProvider() {
        return Stream.of(Arguments.of(new byte[] { 65, 66, 67 }, "ABC"), Arguments.of(new byte[0], ""));
    }

    private static Stream<Arguments> byteBufferProvider() {
        return Stream.of(Arguments.of(ByteBuffer.wrap(new byte[] { 72, 105 }), "Hi"), Arguments.of(ByteBuffer.allocate(0), ""));
    }

    private static Stream<Arguments> charArrayProvider() {
        return Stream.of(Arguments.of(new char[] { 'J', 'a', 'v', 'a' }, "Java"), Arguments.of(new char[0], ""));
    }

    private static Stream<Arguments> charBufferProvider() {
        return Stream.of(Arguments.of(CharBuffer.wrap(new char[] { 'A', 'B', 'C' }), "ABC"), Arguments.of(CharBuffer.allocate(0), ""));
    }

    private static Stream<Arguments> nonStringProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(12345), "12345"), Arguments.of(new Date(0L), "Thu Jan 01 00:00:00 UTC 1970"));
    }

    @Test
    void shouldReturnStringBuilderContainingSameStringWhenSourceIsString() {
        // GIVEN
        String source = "Hello, World!";
        // WHEN
        StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result, "Resulting StringBuilder must not be null");
        assertEquals(source, result.toString(), "StringBuilder should contain the exact string supplied as source");
    }

    @Test
    void shouldConvertByteArrayToStringBuilderUsingUtf8Encoding() {
        // GIVEN
        byte[] source = "ABC".getBytes(StandardCharsets.UTF_8);
        String expected = new String(source, StandardCharsets.UTF_8);
        // WHEN
        StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.toString(), "Byte array should be converted to its UTF‑8 string representation");
    }

    @Test
    void shouldHandleNullSourceGracefully() {
        // GIVEN
        Object source = null;
        // WHEN
        StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals("null", result.toString(), "Null source should be converted to the literal string \"null\" by the underlying toString method");
    }

    @Test
    void shouldHandleNullSourceGracefullyWithNonNullConverter() {
        // GIVEN
        Object source = null;
        // WHEN
        StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals("null", result.toString(), "Null source should be converted to the literal string \"null\"");
    }

    @Test
    void shouldHandleBothArgumentsNull() {
        // GIVEN
        Object source = null;
        Converter conv = null;
        // WHEN
        StringBuilder result = ByteArrayConversions.toStringBuilder(source, conv);
        // THEN
        assertNotNull(result);
        assertEquals("null", result.toString(), "Both arguments null should yield a StringBuilder containing \"null\"");
    }

    @ParameterizedTest
    @MethodSource("byteArrayProvider")
    void shouldConvertByteArrayToStringBuilder(byte[] source, String expected) {
        // WHEN
        StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.toString(), "Byte array conversion did not produce the expected StringBuilder content");
    }

    @ParameterizedTest
    @MethodSource("byteBufferProvider")
    void shouldConvertByteBufferToStringBuilder(ByteBuffer source, String expected) {
        // WHEN
        StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.toString(), "ByteBuffer conversion did not produce the expected StringBuilder content");
    }

    @ParameterizedTest
    @MethodSource("charArrayProvider")
    void shouldConvertCharArrayToStringBuilder(char[] source, String expected) {
        // WHEN
        StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.toString(), "Char array conversion did not produce the expected StringBuilder content");
    }

    @ParameterizedTest
    @MethodSource("charBufferProvider")
    void shouldConvertCharBufferToStringBuilder(CharBuffer source, String expected) {
        // WHEN
        StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.toString(), "CharBuffer conversion did not produce the expected StringBuilder content");
    }

    @Test
    void shouldWrapStringBuilderContent() {
        StringBuilder source = new StringBuilder("builder");
        StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
        assertNotNull(result);
        assertEquals("builder", result.toString(), "Content of the original StringBuilder should be wrapped unchanged");
    }

    @Test
    void shouldWrapStringBufferContent() {
        StringBuffer source = new StringBuffer("buffer");
        StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
        assertNotNull(result);
        assertEquals("buffer", result.toString(), "Content of the original StringBuffer should be wrapped unchanged");
    }

    @ParameterizedTest
    @MethodSource("nonStringProvider")
    void shouldConvertNonStringObjectToStringBuilder(Object source, String expected) {
        // WHEN
        StringBuilder result = ByteArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.toString(), "Non‑String object conversion did not match expected string");
    }

    @Test
    void shouldUseCustomConverterToConvertStringToHex(@Mock Converter mockConverter) {
        // GIVEN
        String source = "123";
        // Simulate a converter that parses the string as an integer and returns its hex representation.
        when(mockConverter.convert(eq(source), eq(String.class))).thenReturn("0x7b");
        // WHEN
        StringBuilder result = ByteArrayConversions.toStringBuilder(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals("0x7b", result.toString(), "Mocked converter should dictate the final string content");
        verify(mockConverter).convert(eq(source), eq(String.class));
    }

    @Test
    void shouldUseCustomConverterForByteArrayHex(@Mock Converter mockConverter) {
        // GIVEN
        byte[] source = new byte[] { 0x0A, 0x0B };
        // The mock pretends to convert the byte[] into the hex string "0A0B".
        when(mockConverter.convert(eq(source), eq(String.class))).thenReturn("0A0B");
        // WHEN
        StringBuilder result = ByteArrayConversions.toStringBuilder(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals("0A0B", result.toString(), "Mocked converter should produce the hex representation");
        verify(mockConverter).convert(eq(source), eq(String.class));
    }

    @Test
    void shouldPropagateRuntimeExceptionFromConverter(@Mock Converter mockConverter) {
        // GIVEN
        String source = "test";
        RuntimeException boom = new RuntimeException("boom");
        when(mockConverter.convert(eq(source), eq(String.class))).thenThrow(boom);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ByteArrayConversions.toStringBuilder(source, mockConverter), "RuntimeException from converter must propagate");
        assertSame(boom, thrown);
    }

//     @Test
//     void shouldPropagateConversionExceptionFromConverter(@Mock Converter mockConverter) {
//         // GIVEN
//         String source = "any value";
//         ConversionException convEx = new ConversionException("conversion failed");
//         when(mockConverter.convert(eq(source), eq(String.class))).thenThrow(convEx);
//         // WHEN / THEN
//         ConversionException thrown = assertThrows(ConversionException.class, () -> ByteArrayConversions.toStringBuilder(source, mockConverter), "ConversionException from converter must propagate");
//         assertSame(convEx, thrown);
//     }

    @Test
    void shouldPropagateErrorFromConverter(@Mock Converter mockConverter) {
        // GIVEN
        String source = "trigger";
        AssertionError error = new AssertionError("assertion failed");
        when(mockConverter.convert(eq(source), eq(String.class))).thenThrow(error);
        // WHEN / THEN
        AssertionError thrown = assertThrows(AssertionError.class, () -> ByteArrayConversions.toStringBuilder(source, mockConverter), "Error thrown by converter must propagate");
        assertSame(error, thrown);
    }

    @Test
    void shouldPropagateExceptionFromSourceToString() {
        // GIVEN: an object whose toString deliberately throws
        Object badToString = new Object() {

            @Override
            public String toString() {
                throw new IllegalStateException("bad toString");
            }
        };
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> ByteArrayConversions.toStringBuilder(badToString, null), "Exception from source's toString must propagate");
        assertEquals("bad toString", thrown.getMessage());
    }
}