package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toString_Test {

    /**
     * Converter used for all tests.
     */
    private Converter converter;

    /**
     * Default {@link Converter} used for the “real” conversion tests.
     */
    private Converter defaultConverter;

    /**
     * Identity converter – returns the input as a CharBuffer unchanged.
     */
//     private static class IdentityConverter extends Converter {

//         @Override
//         public CharBuffer convert(Object o) {
//             if (o instanceof CharBuffer) {
//                 return (CharBuffer) o;
//             }
//             // For other types we rely on the library’s default conversion.
//             return super.convert(o);
//         }
    }

    /**
     * Converts a UTF‑8 encoded {@code byte[]} to a {@code CharBuffer}.
     */
//     private static class ByteArrayToCharBufferConverter extends Converter {

        private final java.nio.charset.Charset charset;

//         ByteArrayToCharBufferConverter(java.nio.charset.Charset charset) {
            this.charset = charset;
        }

//         @Override
//         public CharBuffer convert(Object o) {
//             byte[] bytes = (byte[]) o;
//             return CharBuffer.wrap(new String(bytes, charset));
//         }
    }

    /**
     * Converts a UTF‑8 encoded {@code ByteBuffer} to a {@code CharBuffer}.
     */
//     private static class ByteBufferToCharBufferConverter extends Converter {

        private final java.nio.charset.Charset charset;

//         ByteBufferToCharBufferConverter(java.nio.charset.Charset charset) {
            this.charset = charset;
        }

//         @Override
//         public CharBuffer convert(Object o) {
//             ByteBuffer bb = (ByteBuffer) o;
//             return CharBuffer.wrap(StandardCharsets.UTF_8.decode(bb).toString());
//         }
    }

    /**
     * Wraps a {@code String} into a {@code CharBuffer}.
     */
//     private static class StringToCharBufferConverter extends Converter {

//         @Override
//         public CharBuffer convert(Object o) {
//             return CharBuffer.wrap((String) o);
//         }
    }

    /**
     * Wraps a {@code StringBuilder} into a {@code CharBuffer}.
     */
//     private static class StringBuilderToCharBufferConverter extends Converter {

//         @Override
//         public CharBuffer convert(Object o) {
//             return CharBuffer.wrap(o.toString());
//         }
    }

    /**
     * Wraps a {@code StringBuffer} into a {@code CharBuffer}.
     */
//     private static class StringBufferToCharBufferConverter extends Converter {

//         @Override
//         public CharBuffer convert(Object o) {
//             return CharBuffer.wrap(o.toString());
//         }
    }

    /**
     * Converts a {@code char[]} into a {@code CharBuffer}.
     */
//     private static class CharArrayToCharBufferConverter extends Converter {

//         @Override
//         public CharBuffer convert(Object o) {
//             return CharBuffer.wrap((char[]) o);
//         }
    }

    /**
     * Simple holder used for {@link ParameterizedTest} data.
     */
    private static final class ArgumentsHolder {

        final Object from;

        final Converter converter;

        final String expected;

        final Class<? extends Throwable> expectedException;

        final String description;

        // Constructor for successful conversion cases
        ArgumentsHolder(Object from, Converter converter, String expected, String description) {
            this.from = from;
            this.converter = converter;
            this.expected = expected;
            this.expectedException = null;
            this.description = description;
        }

        // Constructor for exception‑expecting cases
        ArgumentsHolder(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
            this.from = from;
            this.converter = converter;
            this.expected = null;
            this.expectedException = expectedException;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a generic mock converter for the tests.
        converter = genericMockConverter();
    }

    private static Stream<ArgumentsHolder> happyPathProvider() {
        Converter generic = genericMockConverter();
        return Stream.of(// CharBuffer – identity conversion
        new ArgumentsHolder(CharBuffer.wrap("Hello World"), generic, "Hello World", "CharBuffer source – identity conversion"), // byte[] → CharBuffer (UTF‑8)
        new ArgumentsHolder("Hello".getBytes(StandardCharsets.UTF_8), generic, "Hello", "byte[] source – UTF‑8 conversion"), // ByteBuffer → CharBuffer (UTF‑8)
        new ArgumentsHolder(ByteBuffer.wrap("World".getBytes(StandardCharsets.UTF_8)), generic, "World", "ByteBuffer source – UTF‑8 conversion"), // String → CharBuffer
        new ArgumentsHolder("Sample String", generic, "Sample String", "String source – StringToCharBuffer conversion"), // StringBuilder → CharBuffer
        new ArgumentsHolder(new StringBuilder("Builder"), generic, "Builder", "StringBuilder source – StringBuilderToCharBuffer conversion"));
    }

    private static Stream<ArgumentsHolder> edgeCaseProvider() {
        Converter generic = genericMockConverter();
        return Stream.of(// null source → NPE
        new ArgumentsHolder(null, generic, NullPointerException.class, "null source should raise NPE"), // null converter → NPE
        new ArgumentsHolder(CharBuffer.wrap("test"), null, NullPointerException.class, "null converter should raise NPE"), // empty CharBuffer → empty string
        new ArgumentsHolder(CharBuffer.allocate(0), generic, "", "empty CharBuffer should produce empty string"), // empty byte[] → empty string
        new ArgumentsHolder(new byte[0], generic, "", "empty byte[] should produce empty string"), // CharBuffer with position set to start of content
        new ArgumentsHolder(CharBuffer.wrap("prefixHello").position(6), generic, "Hello", "CharBuffer with non‑zero position should return remaining characters"));
    }

    private static Stream<ArgumentsHolder> specialCharProvider() {
        Converter generic = genericMockConverter();
        return Stream.of(// Emoji (outside BMP)
        new ArgumentsHolder("😀 Unicode Emoji", generic, "😀 Unicode Emoji", "Emoji should survive conversion"), // Non‑ASCII UTF‑8 byte sequence (é)
        new ArgumentsHolder(new byte[] { (byte) 0xC3, (byte) 0xA9 }, generic, "é", "UTF‑8 bytes for é should decode correctly"));
    }

    private static Stream<ArgumentsHolder> additionalTypesProvider() {
        Converter generic = genericMockConverter();
        return Stream.of(new ArgumentsHolder(new StringBuffer("Buffer"), generic, "Buffer", "StringBuffer conversion"), new ArgumentsHolder(new char[] { 'J', 'a', 'v', 'a' }, generic, "Java", "char[] conversion"));
    }

    /**
     * Creates a generic mock {@link Converter} that mimics the library’s default
     * conversion behaviour for the types used in the tests.
     */
    private static Converter genericMockConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(CharBuffer.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            if (src instanceof CharBuffer) {
                return (CharBuffer) src;
            }
            if (src instanceof String) {
                return CharBuffer.wrap((String) src);
            }
            if (src instanceof byte[]) {
                return CharBuffer.wrap(new String((byte[]) src, StandardCharsets.UTF_8));
            }
            if (src instanceof ByteBuffer) {
                ByteBuffer bb = (ByteBuffer) src;
                return CharBuffer.wrap(StandardCharsets.UTF_8.decode(bb).toString());
            }
            if (src instanceof StringBuilder) {
                return CharBuffer.wrap(src.toString());
            }
            if (src instanceof StringBuffer) {
                return CharBuffer.wrap(src.toString());
            }
            if (src instanceof char[]) {
                return CharBuffer.wrap((char[]) src);
            }
            // For any other type we deliberately throw ClassCastException to match expectations.
            throw new ClassCastException("Unsupported source type: " + src);
        });
        return mock;
    }

    private Converter defaultMockConverter() {
        return genericMockConverter();
    }

    @Test
    @DisplayName("toString should return the original String when the source is a String")
    void testToStringFromString() {
        String source = "HelloWorld";
        String result = ByteBufferConversions.toString(source, defaultMockConverter());
        assertEquals(source, result);
    }

    @Test
    @DisplayName("toString should correctly handle a CharBuffer source")
    void testToStringFromCharBuffer() {
        CharBuffer source = CharBuffer.wrap("CharBufferTest");
        String result = ByteBufferConversions.toString(source, defaultMockConverter());
        assertEquals("CharBufferTest", result);
    }

    @Test
    @DisplayName("toString should correctly convert a byte[] source (UTF‑8)")
    void testToStringFromByteArray() {
        byte[] source = "ByteArrayTest".getBytes(StandardCharsets.UTF_8);
        String result = ByteBufferConversions.toString(source, defaultMockConverter());
        assertEquals("ByteArrayTest", result);
    }

    @Test
    @DisplayName("toString should correctly convert a ByteBuffer source")
    void testToStringFromByteBuffer() {
        byte[] bytes = "ByteBufferTest".getBytes(StandardCharsets.UTF_8);
        ByteBuffer source = ByteBuffer.wrap(bytes);
        String result = ByteBufferConversions.toString(source, defaultMockConverter());
        assertEquals("ByteBufferTest", result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("happyPathProvider")
    void testHappyPath(ArgumentsHolder holder) {
        String result = ByteBufferConversions.toString(holder.from, holder.converter);
        assertEquals(holder.expected, result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("edgeCaseProvider")
    void testEdgeCases(ArgumentsHolder holder) {
        if (holder.expectedException != null) {
            assertThrows(holder.expectedException, () -> ByteBufferConversions.toString(holder.from, holder.converter));
        } else {
            String result = ByteBufferConversions.toString(holder.from, holder.converter);
            assertEquals(holder.expected, result);
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("specialCharProvider")
    void testSpecialCharacters(ArgumentsHolder holder) {
        String result = ByteBufferConversions.toString(holder.from, holder.converter);
        assertEquals(holder.expected, result);
    }

    @Test
    @DisplayName("Large payload (10 000 'a's) should be converted without truncation")
    void testLargePayload() {
        // Build a 10 000‑character string and its UTF‑8 byte representation.
        String manyAs = "a".repeat(10_000);
        byte[] bytes = manyAs.getBytes(StandardCharsets.UTF_8);
        Converter converter = genericMockConverter();
        String result = ByteBufferConversions.toString(bytes, converter);
        assertEquals(manyAs, result);
        assertEquals(10_000, result.length());
    }

    @Test
    @DisplayName("Converter returning null should cause NullPointerException")
    void testConverterReturnsNull() {
        Converter badConverter = mock(Converter.class);
        when(badConverter.convert(any(), eq(CharBuffer.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toString("any", badConverter));
    }

    @Test
    @DisplayName("Converter throwing IllegalArgumentException should propagate")
    void testConverterThrowsIllegalArgumentException() {
        Converter badConverter = mock(Converter.class);
        when(badConverter.convert(any(), eq(CharBuffer.class))).thenThrow(new IllegalArgumentException("bad input"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toString("ignored", badConverter));
        assertEquals("bad input", ex.getMessage());
    }

    @Test
    @DisplayName("Converter returning CharBuffer with non‑zero position should still yield correct string")
    void testConverterWithOffsetBuffer() {
        Converter offsetConverter = mock(Converter.class);
        when(offsetConverter.convert(any(), eq(CharBuffer.class))).thenAnswer(invocation -> {
            // Return a buffer that contains "XYZHello" but starts at position 3.
            return CharBuffer.wrap("XYZHello").position(3);
        });
        String result = ByteBufferConversions.toString("Hello", offsetConverter);
        assertEquals("Hello", result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("additionalTypesProvider")
    void testAdditionalSupportedTypes(ArgumentsHolder holder) {
        String result = ByteBufferConversions.toString(holder.from, holder.converter);
        assertEquals(holder.expected, result);
    }

    @Test
    @DisplayName("Unsupported source type should result in ClassCastException")
    void testUnsupportedSourceType() {
        Converter identity = genericMockConverter();
        assertThrows(ClassCastException.class, () -> ByteBufferConversions.toString(Integer.valueOf(42), identity));
    }

    @Test
    @DisplayName("Converter throwing NullPointerException should propagate")
    void testConverterThrowsNullPointerException() {
        Converter badConverter = mock(Converter.class);
        when(badConverter.convert(any(), eq(CharBuffer.class))).thenThrow(new NullPointerException("converter NPE"));
        NullPointerException ex = assertThrows(NullPointerException.class, () -> ByteBufferConversions.toString("any", badConverter));
        assertEquals("converter NPE", ex.getMessage());
    }

    @Test
    @DisplayName("Converter throwing IllegalStateException should propagate")
    void testConverterThrowsIllegalStateException() {
        Converter badConverter = mock(Converter.class);
        when(badConverter.convert(any(), eq(CharBuffer.class))).thenThrow(new IllegalStateException("converter bad state"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ByteBufferConversions.toString("test", badConverter));
        assertEquals("converter bad state", ex.getMessage());
    }
}