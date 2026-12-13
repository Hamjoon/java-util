package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Array;
import java.nio.*;
import java.util.*;
import java.util.stream.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toByteArray_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class now requires a ConverterOptions instance.
        // Using a default‑constructed ConverterOptions gives the standard behaviour needed for the tests.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> stringConversionProvider() {
        return Stream.of(Arguments.of("hello", "hello".getBytes(StandardCharsets.UTF_8)), Arguments.of("", new byte[0]));
    }

    private static Stream<Arguments> charArrayConversionProvider() {
        return Stream.of(Arguments.of(new char[] { 'a', 'b', 'c' }, "abc".getBytes(StandardCharsets.UTF_8)), Arguments.of(new char[0], new byte[0]));
    }

    @Test
    void toByteArray_givenNullInput_returnsNull() {
        byte[] result = CharBufferConversions.toByteArray(null, converter);
        assertNull(result, "Converting a null source should return null");
    }

    @Test
    void toByteArray_givenCharBuffer_returnsUtf8Bytes() {
        CharBuffer src = CharBuffer.wrap("hello");
        byte[] expected = "hello".getBytes(StandardCharsets.UTF_8);
        byte[] actual = CharBufferConversions.toByteArray(src, converter);
        assertArrayEquals(expected, actual, "CharBuffer should be converted to a UTF‑8 encoded byte array");
    }

    @Test
    void toByteArray_givenString_returnsUtf8Bytes() {
        String src = "Cedar";
        byte[] expected = src.getBytes(StandardCharsets.UTF_8);
        byte[] actual = CharBufferConversions.toByteArray(src, converter);
        assertArrayEquals(expected, actual, "String should be converted to a UTF‑8 encoded byte array");
    }

    @Test
    void toByteArray_givenEmptyCharBuffer_returnsEmptyArray() {
        CharBuffer src = CharBuffer.wrap("");
        byte[] expected = new byte[0];
        byte[] actual = CharBufferConversions.toByteArray(src, converter);
        assertArrayEquals(expected, actual, "An empty CharBuffer should result in an empty byte array");
    }

    @Test
    void toByteArray_givenUnsupportedType_throwsException() {
        Integer unsupported = 42;
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toByteArray(unsupported, converter), "Converting an unsupported type should throw IllegalArgumentException");
    }

    @Test
    void toByteArray_givenNullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toByteArray(null, converter), "When the source object is null the method should throw NullPointerException");
    }

    @Test
    void toByteArray_givenNullConverter_throwsNullPointerException() {
        CharBuffer src = CharBuffer.wrap("sample");
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toByteArray(src, null), "When the Converter argument is null the method should throw NullPointerException");
    }

    @ParameterizedTest(name = "{index}: charArray={0}")
    @MethodSource("charArrayConversionProvider")
    void toByteArray_givenCharArray_returnsUtf8Bytes(char[] input, byte[] expected) {
        byte[] actual = CharBufferConversions.toByteArray(input, converter);
        assertArrayEquals(expected, actual, "char[] should be converted to a UTF‑8 encoded byte array");
    }

    @Test
    void toByteArray_givenByteBuffer_returnsCopyOfContent() {
        // "data"
        ByteBuffer src = ByteBuffer.wrap(new byte[] { 100, 97, 116, 97 });
        byte[] actual = CharBufferConversions.toByteArray(src, converter);
        assertArrayEquals(new byte[] { 100, 97, 116, 97 }, actual, "When the source is a ByteBuffer, the method should return a copy of its bytes");
    }

    @Test
    void toByteArray_givenUnsupportedType_throwsClassCastException() {
        Integer unsupported = 123;
        assertThrows(ClassCastException.class, () -> CharBufferConversions.toByteArray(unsupported, converter), "Passing an unsupported type (Integer) should result in a ClassCastException");
    }

    @Test
    void toByteArray_givenUnsupportedArray_throwsIllegalArgumentException() {
        int[] unsupportedArray = new int[] { 1, 2, 3 };
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toByteArray(unsupportedArray, converter), "Passing an int[] (unsupported array type) should cause IllegalArgumentException");
    }

    @Test
    void toByteArray_givenLargeString_returnsCorrectLengthAndContent() {
        String large = String.join("", Collections.nCopies(10_000, "a"));
        byte[] result = CharBufferConversions.toByteArray(large, converter);
        assertEquals(10_000, result.length, "Result length must match input length");
        // every byte should be the UTF‑8 representation of 'a' (97)
        byte[] expected = new byte[10_000];
        Arrays.fill(expected, (byte) 97);
        assertArrayEquals(expected, result, "All bytes should be 97");
    }

//     @Test
//     void toByteArray_givenUpperCaseConverter_convertsToUpperCaseBeforeEncoding() {
//         // Mock a Converter that upper‑cases Char data before conversion.
//         Converter upperCaseConverter = mock(Converter.class);
//         // When asked to convert a String to CharBuffer, return an upper‑cased CharBuffer.
//         when(upperCaseConverter.convert(eq("test"), eq(CharBuffer.class))).thenReturn(CharBuffer.wrap("TEST"));
//         // For any other conversion path, delegate to a real converter to avoid NPEs.
//         when(upperCaseConverter.convert(any(), any())).thenAnswer(invocation -> {
//             Object src = invocation.getArgument(0);
//             Class<?> target = invocation.getArgument(1);
//             return new Converter(new ConverterOptions()).convert(src, target);
//         });
//         byte[] actual = CharBufferConversions.toByteArray("test", upperCaseConverter);
//         assertArrayEquals("TEST".getBytes(StandardCharsets.UTF_8), actual, "Custom converter should upper‑case the input before byte conversion");
//     }

    @Test
    void toByteArray_givenExceptionThrowingConverter_propagatesException() {
        Converter badConverter = mock(Converter.class);
        when(badConverter.convert(any(), any())).thenThrow(new IllegalStateException("Conversion failed"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CharBufferConversions.toByteArray("test", badConverter), "Exception from the converter must propagate unchanged");
        assertEquals("Conversion failed", ex.getMessage());
    }

    @Test
    void toByteArray_givenReadOnlyByteBuffer_throwsReadOnlyBufferException() {
        ByteBuffer readOnly = ByteBuffer.wrap(new byte[] { 1, 2, 3 }).asReadOnlyBuffer();
        // The underlying ByteBufferConversions.toByteArray attempts to copy the buffer;
        // a read‑only buffer triggers ReadOnlyBufferException.
        assertThrows(ReadOnlyBufferException.class, () -> CharBufferConversions.toByteArray(readOnly, converter), "Read‑only ByteBuffer should cause ReadOnlyBufferException");
    }
}