package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toStringBuffer_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Real converter used for normal conversion scenarios.
     */
    private static Converter realConverter;

    /**
     * Mocked converter used for custom‑behaviour tests.
     */
    @Mock
    private Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
        // For the tests that need a “real” converter we can reuse the same instance.
        realConverter = converter;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Help GC – not strictly required but keeps the pattern symmetrical.
        converter = null;
        realConverter = null;
    }

    private static Stream<Arguments> stringInputProvider() {
        return Stream.of(Arguments.of("Hello World", "Hello World"), Arguments.of("", ""));
    }

    private static Stream<Arguments> charArrayInputProvider() {
        return Stream.of(Arguments.of(new char[] { 'a', 'b', 'c' }, "abc"), Arguments.of(new char[] {}, ""));
    }

    @Test
    void toStringBuffer_fromString_returnsMatchingStringBuffer() {
        String source = "hello world";
        StringBuffer result = CharArrayConversions.toStringBuffer(source, realConverter);
        assertNotNull(result, "Resulting StringBuffer should not be null");
        assertEquals(source, result.toString(), "StringBuffer content must match the source string");
    }

    @Test
    void toStringBuffer_fromCharArray_returnsMatchingStringBuffer() {
        char[] source = new char[] { 'a', 'b', 'c', 'd' };
        StringBuffer result = CharArrayConversions.toStringBuffer(source, realConverter);
        assertNotNull(result);
        assertEquals(new String(source), result.toString());
    }

    @Test
    void toStringBuffer_fromCharBuffer_returnsMatchingStringBuffer() {
        CharBuffer source = CharBuffer.wrap("xyz123");
        StringBuffer result = CharArrayConversions.toStringBuffer(source, realConverter);
        assertNotNull(result);
        assertEquals(source.toString(), result.toString());
    }

    @Test
    void toStringBuffer_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuffer(null, realConverter), "Passing a null source should result in NPE because StringBuffer(CharSequence) does not accept null");
    }

    /* ---------- Null input handling ---------- */
    @Test
    void toStringBuffer_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuffer("test", null), "A null Converter must cause NPE");
    }

    /* ---------- String input ---------- */
    @ParameterizedTest(name = "[{index}] source=\"{0}\"")
    @MethodSource("stringInputProvider")
    void toStringBuffer_stringInput(String source, String expected) {
        StringBuffer sb = CharArrayConversions.toStringBuffer(source, realConverter);
        assertNotNull(sb);
        assertEquals(expected, sb.toString());
    }

    /* ---------- Char array input ---------- */
    @ParameterizedTest(name = "[{index}] source={0}")
    @MethodSource("charArrayInputProvider")
    void toStringBuffer_charArrayInput(char[] source, String expected) {
        StringBuffer sb = CharArrayConversions.toStringBuffer(source, realConverter);
        assertNotNull(sb);
        assertEquals(expected, sb.toString());
    }

    /* ---------- CharBuffer input ---------- */
    @Test
    void toStringBuffer_charBufferInput() {
        CharBuffer src = CharBuffer.wrap("buffered");
        StringBuffer sb = CharArrayConversions.toStringBuffer(src, realConverter);
        assertNotNull(sb);
        assertEquals("buffered", sb.toString());
    }

    /* ---------- Byte array input (ASCII) ---------- */
    @Test
    void toStringBuffer_byteArrayAsciiInput() {
        // 'A','B','C'
        byte[] src = new byte[] { 65, 66, 67 };
        StringBuffer sb = CharArrayConversions.toStringBuffer(src, realConverter);
        assertNotNull(sb);
        assertEquals("ABC", sb.toString());
    }

    /* ---------- ByteBuffer input (UTF‑8) ---------- */
    @Test
    void toStringBuffer_byteBufferUtf8Input() {
        ByteBuffer src = ByteBuffer.wrap("éclair".getBytes(StandardCharsets.UTF_8));
        StringBuffer sb = CharArrayConversions.toStringBuffer(src, realConverter);
        assertNotNull(sb);
        assertEquals("éclair", sb.toString());
    }

    /* ---------- StringBuilder input ---------- */
    @Test
    void toStringBuffer_stringBuilderInput() {
        StringBuilder src = new StringBuilder("builder");
        StringBuffer sb = CharArrayConversions.toStringBuffer(src, realConverter);
        assertNotNull(sb);
        assertEquals("builder", sb.toString());
    }

    /* ---------- Large input ---------- */
    @Test
    void toStringBuffer_largeInput() {
        String large = "x".repeat(10_000) + "END";
        StringBuffer sb = CharArrayConversions.toStringBuffer(large, realConverter);
        assertNotNull(sb);
        assertEquals(large, sb.toString());
    }

    /* ---------- Custom converter handling ---------- */
//     @Test
//     void toStringBuffer_customNumberToStringConverter() {
//         // Mock a converter that treats Numbers as their String representation.
//         when(mockConverter.convert(eq(12345), eq(CharBuffer.class))).thenReturn(CharBuffer.wrap("12345"));
//         StringBuffer sb = CharArrayConversions.toStringBuffer(12345, mockConverter);
//         assertNotNull(sb);
//         assertEquals("12345", sb.toString());
//         verify(mockConverter, times(1)).convert(eq(12345), eq(CharBuffer.class));
//     }

    /* ---------- Unsupported type handling ---------- */
    @Test
    void toStringBuffer_unsupportedObject_throwsClassCastException() {
        Object unsupported = new Object();
        assertThrows(ClassCastException.class, () -> CharArrayConversions.toStringBuffer(unsupported, realConverter), "Unsupported source type should result in ClassCastException");
    }

    /* ---------- Converter exception propagation ---------- */
//     @Test
//     void toStringBuffer_converterThrows_exceptionPropagated() {
//         when(mockConverter.convert(any(), eq(CharBuffer.class))).thenThrow(new IllegalStateException("forced failure"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CharArrayConversions.toStringBuffer("test", mockConverter), "Exception from Converter must be propagated");
//         assertEquals("forced failure", ex.getMessage());
//     }

    /* ---------- Invalid UTF‑8 byte array handling ---------- */
    @Test
    void toStringBuffer_invalidUtf8ByteArray_throwsIllegalArgumentException() {
        // Invalid 2‑byte sequence
        byte[] malformed = new byte[] { (byte) 0xC3, (byte) 0x28 };
        assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toStringBuffer(malformed, realConverter), "Malformed UTF‑8 should trigger IllegalArgumentException");
    }

    /* ---------- Read‑only CharBuffer handling ---------- */
    @Test
    void toStringBuffer_readOnlyCharBuffer_throwsReadOnlyBufferException() {
        CharBuffer readOnly = CharBuffer.allocate(5).asReadOnlyBuffer();
        assertThrows(ReadOnlyBufferException.class, () -> CharArrayConversions.toStringBuffer(readOnly, realConverter), "Read‑only CharBuffer should cause ReadOnlyBufferException");
    }

    /* ---------- Unsupported primitive array handling ---------- */
    @Test
    void toStringBuffer_intArray_throwsClassCastException() {
        int[] ints = new int[] { 1, 2, 3 };
        assertThrows(ClassCastException.class, () -> CharArrayConversions.toStringBuffer(ints, realConverter), "int[] is not a supported source type");
    }
}