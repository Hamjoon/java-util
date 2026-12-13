package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.CharBuffer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toString_Test {

    /**
     * The Converter used for all tests.
     */
    private static Converter converter;

    /**
     * Simple identity conversion – returns the source unchanged (or performs
     * the minimal transformations that the {@code ByteBufferConversions}
     * implementation expects, such as turning a {@code char[]} into a
     * {@code CharBuffer}).
     */
//     private static final class IdentityConverter extends Converter {

        static final IdentityConverter INSTANCE = new IdentityConverter();

        private IdentityConverter() {
//             super(new ConverterOptions());
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object from, Class<T> to) {
            // Directly compatible
            if (to.isInstance(from)) {
                return (T) from;
            }
            // char[] → CharBuffer
            if (from instanceof char[] && to == CharBuffer.class) {
                return (T) CharBuffer.wrap((char[]) from);
            }
            // CharSequence → CharBuffer
            if (from instanceof CharSequence && to == CharBuffer.class) {
                return (T) CharBuffer.wrap(from.toString());
            }
            // byte[] → String (UTF‑8)
            if (from instanceof byte[] && to == String.class) {
                return (T) new String((byte[]) from, StandardCharsets.UTF_8);
            }
            // ByteBuffer → String (UTF‑8)
            if (from instanceof ByteBuffer && to == String.class) {
                ByteBuffer bb = ((ByteBuffer) from).asReadOnlyBuffer();
                byte[] bytes = new byte[bb.remaining()];
                bb.get(bytes);
                return (T) new String(bytes, StandardCharsets.UTF_8);
            }
            // Fallback – let the superclass (if any) handle it
            return super.convert(from, to);
        }
    }

    /**
     * Converter that lower‑cases any {@link CharSequence} it receives.
     */
//     private static final class LowerCaseConverter extends Converter {

        static final LowerCaseConverter INSTANCE = new LowerCaseConverter();

        private LowerCaseConverter() {
//             super(new ConverterOptions());
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object from, Class<T> to) {
            if (from instanceof CharSequence && to == String.class) {
                return (T) ((CharSequence) from).toString().toLowerCase();
            }
            // Defer to identity behaviour for everything else
            return IdentityConverter.INSTANCE.convert(from, to);
        }
    }

    /**
     * Converter that upper‑cases any {@link CharSequence} it receives.
     */
//     private static final class UpperCaseConverter extends Converter {

        static final UpperCaseConverter INSTANCE = new UpperCaseConverter();

        private UpperCaseConverter() {
//             super(new ConverterOptions());
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object from, Class<T> to) {
            if (from instanceof CharSequence && to == String.class) {
                return (T) ((CharSequence) from).toString().toUpperCase();
            }
            return IdentityConverter.INSTANCE.convert(from, to);
        }
    }

    /**
     * Converter that treats a {@code byte[]} as UTF‑8 encoded text.
     */
//     private static final class Utf8ByteArrayConverter extends Converter {

        static final Utf8ByteArrayConverter INSTANCE = new Utf8ByteArrayConverter();

        private Utf8ByteArrayConverter() {
//             super(new ConverterOptions());
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object from, Class<T> to) {
            if (from instanceof byte[] && to == String.class) {
                return (T) new String((byte[]) from, StandardCharsets.UTF_8);
            }
            if (from instanceof ByteBuffer && to == String.class) {
                ByteBuffer bb = ((ByteBuffer) from).asReadOnlyBuffer();
                byte[] bytes = new byte[bb.remaining()];
                bb.get(bytes);
                return (T) new String(bytes, StandardCharsets.UTF_8);
            }
            // For any other type, fall back to identity conversion.
            return IdentityConverter.INSTANCE.convert(from, to);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The public Converter API provides a no‑arg constructor.
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    static Stream<Arguments> stringAndCharSequenceProvider() {
        return Stream.of(Arguments.of("Pass a plain String; should return the original string.", "hello", "hello"), Arguments.of("Pass a CharBuffer; should return its string representation.", CharBuffer.wrap("world"), "world"), Arguments.of("Pass a char array; should produce a CharBuffer with the same characters.", new char[] { 'j', 'a', 'v', 'a' }, "java"));
    }

    static Stream<Arguments> byteArrayProvider() {
        return Stream.of(Arguments.of("UTF‑8 encoded byte array should be decoded to \"Hello\".", new byte[] { 72, 101, 108, 108, 111 }, "Hello"), Arguments.of("Empty byte array should result in an empty string.", new byte[0], ""));
    }

    static Stream<Arguments> byteBufferProvider() {
        return Stream.of(Arguments.of("ByteBuffer with ASCII bytes should be converted to \"ABC\" via UTF‑8 converter.", ByteBuffer.wrap(new byte[] { 65, 66, 67 }), "ABC"), Arguments.of("Empty ByteBuffer should produce an empty string.", ByteBuffer.allocate(0), ""));
    }

    @Test
    void toString_givenString_returnsSameString() {
        String input = "Hello, World!";
        String result = ByteBufferConversions.toString(input, converter);
        assertEquals(input, result);
    }

    @Test
    void toString_givenByteArray_returnsStringRepresentation() {
        byte[] bytes = "byte array".getBytes(StandardCharsets.UTF_8);
        String result = ByteBufferConversions.toString(bytes, converter);
        assertEquals("byte array", result);
    }

    @Test
    void toString_givenByteBuffer_returnsStringRepresentation() {
        byte[] bytes = "byte buffer".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        String result = ByteBufferConversions.toString(buffer, converter);
        assertEquals("byte buffer", result);
    }

    @Test
    void toString_givenCharBuffer_returnsStringRepresentation() {
        CharBuffer charBuffer = CharBuffer.wrap("char buffer");
        String result = ByteBufferConversions.toString(charBuffer, converter);
        assertEquals("char buffer", result);
    }

    @Test
    void toString_givenStringBuilder_returnsStringRepresentation() {
        StringBuilder sb = new StringBuilder("string builder");
        String result = ByteBufferConversions.toString(sb, converter);
        assertEquals("string builder", result);
    }

    @Test
    void toString_givenStringBuffer_returnsStringRepresentation() {
        StringBuffer sbuf = new StringBuffer("string buffer");
        String result = ByteBufferConversions.toString(sbuf, converter);
        assertEquals("string buffer", result);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringAndCharSequenceProvider")
    void toString_StringAndCharSequenceInputs(String description, Object from, Converter conv, String expected) {
        String result = ByteBufferConversions.toString(from, converter);
        assertEquals(expected, result);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("byteArrayProvider")
    void toString_ByteArrayInputs(String description, byte[] from, Converter conv, String expected) {
        String result = ByteBufferConversions.toString(from, converter);
        assertEquals(expected, result);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("byteBufferProvider")
    void toString_ByteBufferInputs(String description, ByteBuffer from, Converter conv, String expected) {
        String result = ByteBufferConversions.toString(from, converter);
        assertEquals(expected, result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_CharBufferWithLowerCaseConverter() {
        CharBuffer input = CharBuffer.wrap("mixedCASE");
        String result = ByteBufferConversions.toString(input, LowerCaseConverter.INSTANCE);
        assertEquals("mixedcase", result, "The LowerCaseConverter should transform all characters to lower case.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_givenNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toString(null, converter), "Passing null as the source should raise NullPointerException.");
    }

    @Test
    void toString_givenUnsupportedObject_throwsClassCastException() {
        Object unsupported = new Object();
        assertThrows(ClassCastException.class, () -> ByteBufferConversions.toString(unsupported, converter), "An object that cannot be converted to a CharBuffer should raise ClassCastException.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_largeString_isHandledWithoutTruncation() {
        // Build a 10,000‑character string consisting solely of 'x'.
        char[] chars = new char[10_000];
        java.util.Arrays.fill(chars, 'x');
        String largeString = new String(chars);
        String result = ByteBufferConversions.toString(largeString, converter);
        assertEquals(10_000, result.length(), "Result length should match the input length.");
        assertEquals(largeString, result, "The content of the large string must be unchanged.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_charArrayWithUpperCaseConverter() {
        char[] input = new char[] { 'J', 'A', 'V', 'A' };
        String result = ByteBufferConversions.toString(input, UpperCaseConverter.INSTANCE);
        assertEquals("JAVA", result, "UpperCaseConverter should convert all characters to upper case.");
    }
}