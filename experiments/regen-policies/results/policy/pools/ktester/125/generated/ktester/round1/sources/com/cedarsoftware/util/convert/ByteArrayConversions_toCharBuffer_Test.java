package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.io.CharArrayReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toCharBuffer_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Simple identity converter – returns the supplied object unchanged.
     */
//     static class IdentityConverter extends Converter {

        IdentityConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object o) {
//             return o;
//         }
    }

    /**
     * Converter that turns a byte[] into a String using the given charset.
     */
//     static class ByteArrayToStringConverter extends Converter {

        private final java.nio.charset.Charset charset;

        ByteArrayToStringConverter(java.nio.charset.Charset charset) {
//             super(new ConverterOptions());
            this.charset = charset;
        }

//         @Override
//         public Object convert(Object o) {
//             if (o instanceof byte[]) {
//                 return new String((byte[]) o, charset);
//             }
//             if (o instanceof ByteBuffer) {
//                 ByteBuffer bb = (ByteBuffer) o;
//                 byte[] bytes = new byte[bb.remaining()];
//                 bb.get(bytes);
//                 return new String(bytes, charset);
//             }
//             // fallback – rely on Object.toString()
//             return o.toString();
//         }
    }

    /**
     * Converter that simply calls Object.toString().
     */
//     static class ObjectToStringConverter extends Converter {

        ObjectToStringConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object o) {
//             return o.toString();
//         }
    }

    /**
     * Minimal custom object with a meaningful {@code toString()}.
     */
    static class CustomObject {

        private final String value;

        CustomObject(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a generic identity Converter for the majority of tests
        converter = identityConverter();
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /* -------------------------------------------------------------
     *  Normal conversions
     * ------------------------------------------------------------- */
    private static Stream<Arguments> normalConversionsProvider() {
        return Stream.of(// String → same content
        Arguments.of("Hello World", identityConverter(), "Hello World", "When the source object is a String, the method should wrap the same string in a CharBuffer."), // byte[] → decoded with ASCII
        Arguments.of(new byte[] { 72, 101, 108, 108, 111 }, byteArrayToStringConverter(StandardCharsets.US_ASCII), "Hello", "A byte[] source is converted to a String by the supplied Converter; the resulting CharBuffer must contain the decoded text."), // StringBuilder → uses its toString()
        Arguments.of(new StringBuilder("Builder"), identityConverter(), "Builder", "When the source is a CharSequence (StringBuilder), the method should use its toString() result."), // Custom object with overridden toString()
        Arguments.of(new CustomObject("Custom"), identityConverter(), "Custom", "A custom object's toString() value is used as the CharBuffer content."));
    }

    /* -------------------------------------------------------------
     *  Empty inputs
     * ------------------------------------------------------------- */
    private static Stream<Arguments> emptyInputsProvider() {
        return Stream.of(Arguments.of("", identityConverter(), "", "Empty String should be wrapped into an empty CharBuffer."), Arguments.of(new byte[] {}, byteArrayToStringConverter(StandardCharsets.UTF_8), "", "Empty byte array converted with UTF‑8 yields an empty String."));
    }

    /* -------------------------------------------------------------
     *  Charset variations
     * ------------------------------------------------------------- */
    private static Stream<Arguments> charsetVariationsProvider() {
        return Stream.of(Arguments.of(new byte[] { (byte) 0xC3, (byte) 0xA9 }, byteArrayToStringConverter(StandardCharsets.UTF_8), "é", "UTF‑8 decoder correctly transforms multi‑byte sequence to the character 'é'."), Arguments.of(new byte[] { (byte) 0xE9 }, byteArrayToStringConverter(StandardCharsets.ISO_8859_1), "é", "ISO‑8859‑1 decoder correctly transforms single‑byte sequence to the character 'é'."));
    }

    /* -------------------------------------------------------------
     *  Non‑String objects
     * ------------------------------------------------------------- */
    private static Stream<Arguments> nonStringObjectsProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(12345), identityConverter(), "12345", "A numeric wrapper is converted via its toString() representation."), Arguments.of(new StringBuffer("Buffer"), identityConverter(), "Buffer", "StringBuffer, as a CharSequence, yields its content when toString() is called."), Arguments.of(new CharArrayReader(new char[] { 'A', 'B', 'C' }), objectToStringConverter(), "java.io.CharArrayReader@", "When a non‑CharSequence object without a custom converter is supplied, its default toString() (class name + hash) is used."));
    }

    /**
     * Helper that creates a mock {@link Converter} which simply returns the supplied
     * object unchanged (identity conversion).
     */
    private static Converter identityConverter() {
        Converter c = mock(Converter.class);
        // convert(Object source, Class<T> targetClass)
        when(c.convert(any(), any())).thenAnswer(invocation -> invocation.getArgument(0));
        return c;
    }

    /**
     * Helper that creates a mock {@link Converter} which converts a {@code byte[]} (or
     * {@link ByteBuffer}) into a {@link String} using the supplied {@link Charset}.
     */
    private static Converter byteArrayToStringConverter(Charset charset) {
        Converter c = mock(Converter.class);
        when(c.convert(any(), any())).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            Class<?> target = invocation.getArgument(1);
            if (target == String.class) {
                if (src instanceof byte[]) {
                    return new String((byte[]) src, charset);
                }
                if (src instanceof ByteBuffer) {
                    ByteBuffer bb = (ByteBuffer) src;
                    byte[] bytes = new byte[bb.remaining()];
                    bb.get(bytes);
                    return new String(bytes, charset);
                }
                return src.toString();
            }
            // fallback – just return the source
            return src;
        });
        return c;
    }

    /**
     * Helper that creates a mock {@link Converter} which simply calls {@code toString()}
     * on the supplied object.
     */
    private static Converter objectToStringConverter() {
        Converter c = mock(Converter.class);
        when(c.convert(any(), any())).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            return src.toString();
        });
        return c;
    }

    @Test
    void toCharBuffer_WithString_ReturnsWrappedCharBuffer() {
        String source = "Hello, World!";
        CharBuffer result = ByteArrayConversions.toCharBuffer(source, converter);
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals(source, result.toString(), "CharBuffer content must match the original string");
    }

    @Test
    void toCharBuffer_WithByteArray_ReturnsWrappedCharBuffer() {
        byte[] source = new byte[] { 'J', 'a', 'v', 'a' };
        CharBuffer result = ByteArrayConversions.toCharBuffer(source, converter);
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals("Java", result.toString(), "CharBuffer content must be the string representation of the byte array");
    }

    @Test
    void toCharBuffer_WithByteBuffer_ReturnsWrappedCharBuffer() {
        ByteBuffer source = ByteBuffer.wrap(new byte[] { 'T', 'e', 's', 't' });
        CharBuffer result = ByteArrayConversions.toCharBuffer(source, converter);
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals("Test", result.toString(), "CharBuffer content must match the string representation of the ByteBuffer");
    }

    @Test
    void toCharBuffer_WithNullSource_ThrowsNullPointerException() {
        Object source = null;
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toCharBuffer(source, converter), "Calling toCharBuffer with a null source should throw NPE because CharBuffer.wrap(null) does");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("normalConversionsProvider")
    void toCharBuffer_NormalConversions(Object from, Converter conv, String expected, String _desc) {
        CharBuffer result = ByteArrayConversions.toCharBuffer(from, conv);
        assertNotNull(result);
        assertEquals(expected, result.toString());
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("emptyInputsProvider")
    void toCharBuffer_EmptyInputs(Object from, Converter conv, String expected, String _desc) {
        CharBuffer result = ByteArrayConversions.toCharBuffer(from, conv);
        assertNotNull(result);
        assertEquals(expected, result.toString());
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("charsetVariationsProvider")
    void toCharBuffer_CharsetVariations(Object from, Converter conv, String expected, String _desc) {
        CharBuffer result = ByteArrayConversions.toCharBuffer(from, conv);
        assertNotNull(result);
        assertEquals(expected, result.toString());
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nonStringObjectsProvider")
    void toCharBuffer_NonStringObjects(Object from, Converter conv, String expectedPrefix, String _desc) {
        CharBuffer result = ByteArrayConversions.toCharBuffer(from, conv);
        assertNotNull(result);
        String actual = result.toString();
        assertTrue(actual.startsWith(expectedPrefix), () -> "Expected result to start with '" + expectedPrefix + "' but was '" + actual + "'");
    }

    /* -------------------------------------------------------------
     *  Exception propagation
     * ------------------------------------------------------------- */
    @Test
    void toCharBuffer_ConverterThrowsException_PropagatesIt() {
        Converter exploding = mock(Converter.class);
        doThrow(new IllegalArgumentException("bad data")).when(exploding).convert(any(), any());
        byte[] source = new byte[] { 72, 101, 108, 108, 111 };
        assertThrows(IllegalArgumentException.class, () -> ByteArrayConversions.toCharBuffer(source, exploding), "The IllegalArgumentException from the supplied Converter must propagate unchanged.");
    }

    @Test
    void toCharBuffer_ConverterReturnsNull_LeadsToNPE() {
        Converter nullReturning = mock(Converter.class);
        when(nullReturning.convert(any(), any())).thenReturn(null);
        byte[] source = new byte[] { 72, 101, 108, 108, 111 };
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toCharBuffer(source, nullReturning), "A Converter that returns null leads to CharBuffer.wrap(null) which throws NullPointerException.");
    }

    /* -------------------------------------------------------------
     *  Large data handling
     * ------------------------------------------------------------- */
    @Test
    void toCharBuffer_LargeByteArray_IsFullyConverted() {
        byte[] large = new byte[10_000];
        for (int i = 0; i < large.length; i++) {
            // 'a'
            large[i] = 0x61;
        }
        Converter conv = byteArrayToStringConverter(StandardCharsets.US_ASCII);
        CharBuffer result = ByteArrayConversions.toCharBuffer(large, conv);
        assertNotNull(result);
        String expected = "a".repeat(10_000);
        assertEquals(expected, result.toString(), "Conversion of a large byte array should produce the full string without truncation.");
    }
}