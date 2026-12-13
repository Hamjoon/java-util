package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Date;
import java.nio.CharBuffer;
import org.junit.jupiter.params.provider.MethodSource;   // <-- added missing semicolon
import java.nio.ByteBuffer;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toString_Test {

    private Converter converter;

    /**
     * A converter that simply returns the supplied object unchanged.
     */
//     static class IdentityConverter extends Converter {

        IdentityConverter() {
//             super(new ConverterOptions());
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T convert(Object from, Class<T> toClass) {
            // For the purpose of these tests we only need to support CharBuffer conversion.
            if (toClass == CharBuffer.class && from instanceof CharBuffer) {
                return (T) from;
            }
            // Defer to the superclass for any other conversion – it will throw if unsupported.
            return super.convert(from, toClass);
        }
    }

    /**
     * Converts a byte[] containing ASCII values into a CharBuffer.
     */
//     static class ByteArrayToCharConverter extends Converter {

        ByteArrayToCharConverter() {
//             super(new ConverterOptions());
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T convert(Object from, Class<T> toClass) {
            if (toClass == CharBuffer.class && from instanceof byte[]) {
                byte[] bytes = (byte[]) from;
                String s = new String(bytes, StandardCharsets.US_ASCII);
                return (T) CharBuffer.wrap(s);
            }
            return super.convert(from, toClass);
        }
    }

    /**
     * Converts a ByteBuffer containing ASCII values into a CharBuffer.
     */
//     static class ByteBufferToCharConverter extends Converter {

        ByteBufferToCharConverter() {
//             super(new ConverterOptions());
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T convert(Object from, Class<T> toClass) {
            if (toClass == CharBuffer.class && from instanceof ByteBuffer) {
                ByteBuffer bb = ((ByteBuffer) from).asReadOnlyBuffer();
                byte[] bytes = new byte[bb.remaining()];
                bb.get(bytes);
                String s = new String(bytes, StandardCharsets.US_ASCII);
                return (T) CharBuffer.wrap(s);
            }
            return super.convert(from, toClass);
        }
    }

    /**
     * Converts any object to its {@code String} representation and then to a CharBuffer.
     */
//     static class ToStringConverter extends Converter {

        ToStringConverter() {
//             super(new ConverterOptions());
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T convert(Object from, Class<T> toClass) {
            if (toClass == CharBuffer.class) {
                String s = String.valueOf(from);
                return (T) CharBuffer.wrap(s);
            }
            return super.convert(from, toClass);
        }
    }

    /**
     * A converter that always throws a RuntimeException – used to test exception propagation.
     */
//     static class ThrowingConverter extends Converter {

        ThrowingConverter() {
//             super(new ConverterOptions());
        }

        @Override
        public <T> T convert(Object from, Class<T> toClass) {
            throw new RuntimeException("Intentional failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The library's Converter now requires a ConverterOptions instance.
        // An anonymous subclass of the abstract ConverterOptions works for the tests
        // because the abstract class does not declare any abstract methods that need
        // implementation for the default behaviour.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Provides successful conversion cases.
     *
     * <p>Each {@link Arguments} consists of:
     * <ol>
     *   <li>source object</li>
     *   <li>converter instance (may be a custom stub)</li>
     *   <li>expected string result</li>
     * </ol>
     */
    private static Stream<Arguments> provideSuccessfulConversions() {
        // reuse the same default converter
        Converter defaultConv = new Converter(new ConverterOptions() {
        });
        return Stream.of(
                // CharBuffer – should return the same characters
                Arguments.of(CharBuffer.wrap("hello"), defaultConv, "hello"),
                // String – should return the same string
                Arguments.of("world", defaultConv, "world"),
                // char[] – should be converted to a String
                Arguments.of(new char[] { 'a', 'b', 'c' }, defaultConv, "abc"),
                // byte[] – ASCII bytes become characters
                Arguments.of(new byte[] { 65, 66, 67 }, defaultConv, "ABC"),
                // ByteBuffer – ASCII bytes become characters
                Arguments.of(ByteBuffer.wrap(new byte[] { 68, 69, 70 }), defaultConv, "DEF"),
                // Integer – fallback to toString()
                Arguments.of(12345, defaultConv, "12345")
        );
    }

    @Test
    void toString_WithStringInput_ReturnsSameString() {
        // GIVEN
        String source = "Hello, World!";
        // WHEN
        String result = CharBufferConversions.toString(source, converter);
        // THEN
        assertEquals(source, result);
    }

    @Test
    void toString_WithCharBufferInput_ReturnsSameContent() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("CharBuffer content");
        // WHEN
        String result = CharBufferConversions.toString(source, converter);
        // THEN
        assertEquals(source.toString(), result);
    }

    @Test
    void toString_WithCharArrayInput_ReturnsCorrespondingString() {
        // GIVEN
        char[] source = new char[] { 'a', 'b', 'c', 'd' };
        // WHEN
        String result = CharBufferConversions.toString(source, converter);
        // THEN
        assertEquals(new String(source), result);
    }

    @Test
    void toString_WithByteArrayInput_ReturnsStringUsingDefaultCharset() {
        // GIVEN
        byte[] source = "Byte array".getBytes(StandardCharsets.UTF_8);
        // WHEN
        String result = CharBufferConversions.toString(source, converter);
        // THEN
        assertEquals(new String(source, StandardCharsets.UTF_8), result);
    }

    @Test
    void toString_WithByteBufferInput_ReturnsStringUsingDefaultCharset() {
        // GIVEN
        byte[] bytes = "ByteBuffer content".getBytes(StandardCharsets.UTF_8);
        ByteBuffer source = ByteBuffer.wrap(bytes);
        // WHEN
        String result = CharBufferConversions.toString(source, converter);
        // THEN
        assertEquals(new String(bytes, StandardCharsets.UTF_8), result);
    }

    @Test
    void toString_WithNullInput_ReturnsStringLiteralNull() {
        // GIVEN
        Object source = null;
        // WHEN
        String result = CharBufferConversions.toString(source, converter);
        // THEN
        // The library defines that converting a null reference yields the literal "null".
        assertEquals("null", result);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideSuccessfulConversions")
    void toString_SuccessfulConversions(Object source, Converter customConverter, String expected) {
        // WHEN
        String result = CharBufferConversions.toString(source, customConverter);
        // THEN
        assertEquals(expected, result);
    }

    @Test
    void toString_NullSource_ThrowsNullPointerException() {
        Object source = null;
        // any non‑null converter
        Converter conv = new Converter(new ConverterOptions() {
        });
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toString(source, conv));
    }

    @Test
    void toString_NullConverter_ThrowsNullPointerException() {
        Object source = "test";
        Converter conv = null;
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toString(source, conv));
    }

    @Test
    void toString_UnsupportedTypeWithoutSuitableConverter_ThrowsIllegalArgumentException() {
        // java.util.Date is not handled by default
        Object source = new Date();
        // default converter does not know how to convert Date to CharBuffer
        Converter conv = new Converter(new ConverterOptions() {
        });
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toString(source, conv));
    }

    }