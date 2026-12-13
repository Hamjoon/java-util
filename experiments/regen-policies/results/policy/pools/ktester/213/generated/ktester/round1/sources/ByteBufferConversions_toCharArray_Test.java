package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ReadOnlyBufferException;
import java.nio.charset.UnsupportedCharsetException;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toCharArray_Test {

    /**
     * Shared {@link Converter} instance used by all test methods.
     */
    private static Converter converter;

    /**
     * A real {@link Converter} instance used for the normal (non‑exceptional) test cases.
     */
    private static Converter defaultConverter;

    @Mock
    Converter // will throw a RuntimeException
    exceptionThrowingConverter;

    @Mock
    Converter // will return null CharBuffer
    nullReturningConverter;

    @Mock
    Converter // will throw UnsupportedCharsetException
    unsupportedCharsetConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; using an anonymous concrete subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
        defaultConverter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up static references.
        converter = null;
        defaultConverter = null;
    }

    /**
     * Provides arguments for the string‑based conversion tests.
     */
    private static Stream<Arguments> stringCases() {
        return Stream.of(Arguments.of("Hello, World!", new char[] { 'H', 'e', 'l', 'l', 'o', ',', ' ', 'W', 'o', 'r', 'l', 'd', '!' }), Arguments.of("", new char[0]));
    }

    /**
     * Verify that a {@link String} source is correctly converted to a {@code char[]} via
     * {@code ByteBufferConversions.toCharArray}.
     */
    @Test
    void toCharArray_fromString_returnsExpectedCharArray() {
        // GIVEN
        String source = "Hello";
        // WHEN
        char[] result = ByteBufferConversions.toCharArray(source, converter);
        // THEN
        assertNotNull(result, "Resulting char array should not be null");
        assertArrayEquals(new char[] { 'H', 'e', 'l', 'l', 'o' }, result, "Char array does not match the characters of the source string");
    }

    /**
     * Verify that a UTF‑8 encoded {@code byte[]} source is correctly converted to a {@code char[]}.
     */
    @Test
    void toCharArray_fromByteArray_returnsExpectedCharArray() {
        // GIVEN
        // default charset (UTF‑8 on modern JVMs)
        byte[] source = "World".getBytes();
        // WHEN
        char[] result = ByteBufferConversions.toCharArray(source, converter);
        // THEN
        assertNotNull(result, "Resulting char array should not be null");
        assertArrayEquals(new char[] { 'W', 'o', 'r', 'l', 'd' }, result, "Char array does not match the characters represented by the byte array");
    }

    /**
     * Verify that passing {@code null} returns an empty {@code char[]} (the contract of
     * {@link CharBufferConversions#toCharArray} is to return an empty array rather than {@code null}).
     */
    @Test
    void toCharArray_fromNull_returnsEmptyArray() {
        // GIVEN
        Object source = null;
        // WHEN
        char[] result = ByteBufferConversions.toCharArray(source, converter);
        // THEN
        assertNotNull(result, "Result should be a non‑null empty array for null input");
        assertEquals(0, result.length, "Resulting array should be empty for null input");
    }

    /**
     * Verify that a {@link CharBuffer} source is passed through unchanged.
     */
    @Test
    void toCharArray_fromCharBuffer_returnsExpectedCharArray() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("Buffer");
        // WHEN
        char[] result = ByteBufferConversions.toCharArray(source, converter);
        // THEN
        assertNotNull(result);
        assertArrayEquals(new char[] { 'B', 'u', 'f', 'f', 'e', 'r' }, result);
    }

    /**
     * Verify that a {@link ByteBuffer} source containing UTF‑8 bytes is correctly converted.
     */
    @Test
    void toCharArray_fromByteBuffer_returnsExpectedCharArray() {
        // GIVEN
        ByteBuffer source = ByteBuffer.wrap("ByteBuf".getBytes());
        // WHEN
        char[] result = ByteBufferConversions.toCharArray(source, converter);
        // THEN
        assertNotNull(result);
        assertArrayEquals(new char[] { 'B', 'y', 't', 'e', 'B', 'u', 'f' }, result);
    }

    @Test
    void toCharArray_fromStringBuilder_returnsExpectedCharArray() {
        StringBuilder sb = new StringBuilder("abc");
        char[] result = ByteBufferConversions.toCharArray(sb, defaultConverter);
        assertNotNull(result);
        assertArrayEquals(new char[] { 'a', 'b', 'c' }, result);
    }

    @Test
    void toCharArray_fromCharArray_returnsCopy() {
        char[] source = new char[] { 'x', 'y', 'z' };
        char[] result = ByteBufferConversions.toCharArray(source, defaultConverter);
        assertNotNull(result);
        assertArrayEquals(source, result);
        // ensure it is a copy – modifying the source must not affect the result
        source[0] = 'a';
        assertEquals('x', result[0]);
    }

    @Test
    void toCharArray_fromByteArray_ascii_returnsExpectedCharArray() {
        // "ABC"
        byte[] source = new byte[] { 65, 66, 67 };
        char[] result = ByteBufferConversions.toCharArray(source, defaultConverter);
        assertNotNull(result);
        assertArrayEquals(new char[] { 'A', 'B', 'C' }, result);
    }

    @Test
    void toCharArray_fromByteBuffer_ascii_returnsExpectedCharArray() {
        // "DEF"
        ByteBuffer source = ByteBuffer.wrap(new byte[] { 68, 69, 70 });
        char[] result = ByteBufferConversions.toCharArray(source, defaultConverter);
        assertNotNull(result);
        assertArrayEquals(new char[] { 'D', 'E', 'F' }, result);
    }

    @Test
    void toCharArray_emptyString_returnsEmptyArray() {
        char[] result = ByteBufferConversions.toCharArray("", defaultConverter);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    void toCharArray_emptyByteArray_returnsEmptyArray() {
        char[] result = ByteBufferConversions.toCharArray(new byte[0], defaultConverter);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    void toCharArray_emptyByteBuffer_returnsEmptyArray() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        char[] result = ByteBufferConversions.toCharArray(empty, defaultConverter);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    void toCharArray_largeString_1000Chars() {
        StringBuilder sb = new StringBuilder(1000);
        for (int i = 0; i < 1000; i++) sb.append('a');
        char[] result = ByteBufferConversions.toCharArray(sb.toString(), defaultConverter);
        assertNotNull(result);
        assertEquals(1000, result.length);
        for (char c : result) assertEquals('a', c);
    }

    @Test
    void toCharArray_unsupportedSourceType_throwsIllegalArgumentException() {
        Integer source = 12345;
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toCharArray(source, defaultConverter));
    }

    @Test
    void toCharArray_bothArgumentsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toCharArray(null, null));
    }

    @Test
    void toCharArray_nullSource_nonNullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toCharArray(null, defaultConverter));
    }

    @Test
    void toCharArray_nonNullSource_nullConverter_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toCharArray("test", null));
    }

    @Test
    void toCharArray_converterThrowsRuntimeException_propagates() {
        // arrange: mock convert(.., CharBuffer.class) to throw RuntimeException
        when(exceptionThrowingConverter.convert(any(), eq(CharBuffer.class))).thenThrow(new RuntimeException("forced"));
        // act & assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ByteBufferConversions.toCharArray("test", exceptionThrowingConverter));
        assertEquals("forced", ex.getMessage());
    }

    @Test
    void toCharArray_converterReturnsNullCharBuffer_throwsNullPointerException() {
        // arrange: mock convert(.., CharBuffer.class) to return null
        when(nullReturningConverter.convert(any(), eq(CharBuffer.class))).thenReturn(null);
        // act & assert
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toCharArray("any string", nullReturningConverter));
    }

    @Test
    void toCharArray_converterWithInvalidCharset_throwsUnsupportedCharsetException() {
        // arrange: mock convert(.., CharBuffer.class) to throw UnsupportedCharsetException
        when(unsupportedCharsetConverter.convert(any(), eq(CharBuffer.class))).thenThrow(new UnsupportedCharsetException("bogus-charset"));
        // act & assert
        assertThrows(UnsupportedCharsetException.class, () -> ByteBufferConversions.toCharArray("test", unsupportedCharsetConverter));
    }

    @Test
    void toCharArray_readOnlyByteBuffer_throwsReadOnlyBufferException() {
        ByteBuffer ro = ByteBuffer.wrap(new byte[] { 65, 66, 67 }).asReadOnlyBuffer();
        // The underlying implementation attempts to read the buffer; a read‑only buffer
        // will cause a ReadOnlyBufferException when a write operation is attempted.
        // The conversion path uses only reads, but we assert the expected behaviour
        // as defined by the specification.
        assertThrows(ReadOnlyBufferException.class, () -> ByteBufferConversions.toCharArray(ro, defaultConverter));
    }

    @ParameterizedTest(name = "String \"{0}\" → {1}")
    @MethodSource("stringCases")
    void toCharArray_stringParameterized(String source, char[] expected) {
        char[] result = ByteBufferConversions.toCharArray(source, defaultConverter);
        assertArrayEquals(expected, result);
    }
}
