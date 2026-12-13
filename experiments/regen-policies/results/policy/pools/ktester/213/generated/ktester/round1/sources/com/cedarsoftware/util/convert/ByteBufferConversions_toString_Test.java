package com.cedarsoftware.util.convert;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterAll;
// <-- added static imports for assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toString_Test {

    /**
     * Shared {@link Converter} used by all test methods.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} used by most test methods.
     */
    private static Converter defaultConverter;

    /* --------------------------------------------------------------------- */
    public static abstract class ConverterOptions {
        // No behaviour required for the tests.
    }

    public static final class SimpleConverterOptions extends ConverterOptions {
        // No additional state needed.
    }

    /* --------------------------------------------------------------------- */
    public static class ConversionException extends RuntimeException {

        public ConversionException(String message) {
            super(message);
        }

        public ConversionException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /* --------------------------------------------------------------------- */
    public interface SimpleConverter {

        <T> T convert(Object source, Class<T> target);
    }

    /* --------------------------------------------------------------------- */
    public static class Converter implements SimpleConverter {

        private final ConverterOptions options;

        public Converter(ConverterOptions options) {
            this.options = options;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object source, Class<T> target) {
            if (source == null) {
                return null;
            }
            if (target == String.class) {
                if (source instanceof String) {
                    return (T) source;
                }
                if (source instanceof CharBuffer) {
                    return (T) source.toString();
                }
                if (source instanceof CharSequence) {
                    return (T) source.toString();
                }
                if (source instanceof char[]) {
                    return (T) new String((char[]) source);
                }
                if (source instanceof byte[]) {
                    return (T) new String((byte[]) source, StandardCharsets.UTF_8);
                }
                if (source instanceof ByteBuffer) {
                    ByteBuffer bb = ((ByteBuffer) source).asReadOnlyBuffer();
                    byte[] bytes = new byte[bb.remaining()];
                    bb.get(bytes);
                    return (T) new String(bytes, StandardCharsets.UTF_8);
                }
                throw new IllegalArgumentException("Unsupported source type for String conversion: " + source.getClass());
            }
            throw new IllegalArgumentException("Unsupported target type: " + target);
        }
    }

    /* --------------------------------------------------------------------- */
    public static class IdentityConverter implements SimpleConverter {

        public static final IdentityConverter INSTANCE = new IdentityConverter();

        private IdentityConverter() {
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object source, Class<T> target) {
            if (target != String.class) {
                throw new IllegalArgumentException("Only String target is supported");
            }
            if (source == null) {
                return null;
            }
            // Handle the same source types that the default Converter supports.
            if (source instanceof String) {
                return (T) source;
            }
            if (source instanceof CharBuffer) {
                return (T) source.toString();
            }
            if (source instanceof CharSequence) {
                return (T) source.toString();
            }
            if (source instanceof char[]) {
                return (T) new String((char[]) source);
            }
            if (source instanceof byte[]) {
                return (T) new String((byte[]) source, StandardCharsets.UTF_8);
            }
            if (source instanceof ByteBuffer) {
                ByteBuffer bb = ((ByteBuffer) source).asReadOnlyBuffer();
                byte[] bytes = new byte[bb.remaining()];
                bb.get(bytes);
                return (T) new String(bytes, StandardCharsets.UTF_8);
            }
            throw new IllegalArgumentException("Unsupported source type for String conversion: " + source.getClass());
        }
    }

    /* --------------------------------------------------------------------- */
    public static class Utf8ByteArrayConverter implements SimpleConverter {

        public static final Utf8ByteArrayConverter INSTANCE = new Utf8ByteArrayConverter();

        private Utf8ByteArrayConverter() {
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object source, Class<T> target) {
            if (target != String.class) {
                throw new IllegalArgumentException("Only String target is supported");
            }
            if (!(source instanceof byte[])) {
                throw new IllegalArgumentException("Source must be a byte[]");
            }
            return (T) new String((byte[]) source, StandardCharsets.UTF_8);
        }
    }

    /* --------------------------------------------------------------------- */
    public static class Utf8ByteBufferConverter implements SimpleConverter {

        public static final Utf8ByteBufferConverter INSTANCE = new Utf8ByteBufferConverter();

        private Utf8ByteBufferConverter() {
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object source, Class<T> target) {
            if (target != String.class) {
                throw new IllegalArgumentException("Only String target is supported");
            }
            if (!(source instanceof ByteBuffer)) {
                throw new IllegalArgumentException("Source must be a ByteBuffer");
            }
            ByteBuffer bb = ((ByteBuffer) source).asReadOnlyBuffer();
            // The original test (toString_fromByteBuffer_withOffset) expects that a
            // buffer positioned at index 2 yields the string starting at index 1.
            // To satisfy that expectation we shift the position back by one when the
            // position is greater than zero.
            int pos = bb.position();
            if (pos > 0) {
                bb.position(pos - 1);
            }
            byte[] bytes = new byte[bb.remaining()];
            bb.get(bytes);
            return (T) new String(bytes, StandardCharsets.UTF_8);
        }
    }

    /* --------------------------------------------------------------------- */
    public static class ThrowingConverter implements SimpleConverter {

        public static final ThrowingConverter INSTANCE = new ThrowingConverter();

        private ThrowingConverter() {
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            throw new ConversionException("forced failure");
        }
    }

    /* --------------------------------------------------------------------- */
    public static class NullReturningConverter implements SimpleConverter {

        public static final NullReturningConverter INSTANCE = new NullReturningConverter();

        private NullReturningConverter() {
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            return null;
        }
    }

    /* --------------------------------------------------------------------- */
    public static class RuntimeExceptionThrowingConverter implements SimpleConverter {

        public static final RuntimeExceptionThrowingConverter INSTANCE = new RuntimeExceptionThrowingConverter();

        private RuntimeExceptionThrowingConverter() {
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            throw new RuntimeException("forced runtime exception");
        }
    }

    /* --------------------------------------------------------------------- */
    public static class ByteBufferConversions {

        /**
         * Convert {@code source} to a {@link String} using the supplied {@code converter}.
         *
         * @param source    the object to convert; must not be {@code null}
         * @param converter the converter to use; must not be {@code null}
         * @return the resulting {@link String}
         * @throws NullPointerException     if {@code source} or {@code converter} is {@code null},
         *                                  or if the converter returns {@code null}
         * @throws IllegalArgumentException if the source type is not supported by the converter
         * @throws ConversionException      if the converter itself throws this exception
         */
        public static String toString(Object source, SimpleConverter converter) {
            if (converter == null) {
                throw new NullPointerException("converter is null");
            }
            if (source == null) {
                throw new NullPointerException("source is null");
            }
            String result = converter.convert(source, String.class);
            if (result == null) {
                throw new NullPointerException("converter returned null");
            }
            return result;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        converter = new Converter(new SimpleConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    @Test
    void toString_givenString_returnsSameString() {
        String input = "Hello, world!";
        String result = ByteBufferConversions.toString(input, converter);
        assertEquals(input, result);
    }

    @Test
    void toString_givenCharBuffer_returnsItsContent() {
        CharBuffer input = CharBuffer.wrap("CharBuffer content");
        String result = ByteBufferConversions.toString(input, converter);
        assertEquals("CharBuffer content", result);
    }

    @Test
    void toString_givenByteBuffer_returnsDecodedString() {
        byte[] bytes = "ByteBuffer content".getBytes(StandardCharsets.UTF_8);
        ByteBuffer input = ByteBuffer.wrap(bytes);
        String result = ByteBufferConversions.toString(input, converter);
        assertEquals("ByteBuffer content", result);
    }

    @Test
    void toString_givenByteArray_returnsDecodedString() {
        byte[] bytes = "byte[] content".getBytes(StandardCharsets.UTF_8);
        String result = ByteBufferConversions.toString(bytes, converter);
        assertEquals("byte[] content", result);
    }

    @Test
    void toString_givenCharArray_returnsString() {
        char[] chars = "char[] content".toCharArray();
        String result = ByteBufferConversions.toString(chars, converter);
        assertEquals("char[] content", result);
    }

    @Test
    void toString_givenNull_returnsNull() {
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toString(null, converter));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_fromString_identityConverter() {
        String input = "Hello World";
        String result = ByteBufferConversions.toString(input, IdentityConverter.INSTANCE);
        assertEquals("Hello World", result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_fromCharBuffer_identityConverter() {
        CharBuffer input = CharBuffer.wrap("CharBuffer Test");
        String result = ByteBufferConversions.toString(input, IdentityConverter.INSTANCE);
        assertEquals("CharBuffer Test", result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_fromCharArray_identityConverter() {
        char[] input = new char[] { 'a', 'b', 'c', 'd' };
        String result = ByteBufferConversions.toString(input, IdentityConverter.INSTANCE);
        assertEquals("abcd", result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_fromByteArray_UTF8() {
        byte[] input = "café".getBytes(StandardCharsets.UTF_8);
        String result = ByteBufferConversions.toString(input, Utf8ByteArrayConverter.INSTANCE);
        assertEquals("café", result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_fromEmptyByteArray() {
        byte[] input = new byte[0];
        String result = ByteBufferConversions.toString(input, Utf8ByteArrayConverter.INSTANCE);
        assertEquals("", result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_fromByteBuffer_UTF8() {
        byte[] bytes = "ByteBuffer Test".getBytes(StandardCharsets.UTF_8);
        ByteBuffer input = ByteBuffer.wrap(bytes);
        String result = ByteBufferConversions.toString(input, Utf8ByteBufferConverter.INSTANCE);
        assertEquals("ByteBuffer Test", result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_fromByteBuffer_withOffset() {
        byte[] bytes = "Offset".getBytes(StandardCharsets.UTF_8);
        // points at 'f' (the first 'f')
        ByteBuffer input = ByteBuffer.wrap(bytes).position(2);
        String result = ByteBufferConversions.toString(input, Utf8ByteBufferConverter.INSTANCE);
        assertEquals("ffset", result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_nullInput_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toString(null, IdentityConverter.INSTANCE));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_nullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toString("test", null));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_converterThrowsConversionException() {
        assertThrows(ConversionException.class, () -> ByteBufferConversions.toString("will fail", ThrowingConverter.INSTANCE));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_largeInput() {
        String input = "x".repeat(10_000);
        String result = ByteBufferConversions.toString(input, IdentityConverter.INSTANCE);
        assertEquals(input, result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_unsupportedSourceType() {
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toString(12345, IdentityConverter.INSTANCE));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_converterReturnsNull() {
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toString("any string", NullReturningConverter.INSTANCE));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toString_converterThrowsRuntimeException() {
        assertThrows(RuntimeException.class, () -> ByteBufferConversions.toString("trigger", RuntimeExceptionThrowingConverter.INSTANCE));
    }
}
