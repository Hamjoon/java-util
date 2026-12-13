package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toStringBuilder_Test {

    /**
     * A real {@code Converter} instance used for the tests.
     */
    private static Converter converter;

    /**
     * Identity converter – returns the input unchanged.
     */
    private static final Converter IDENTITY = new SimpleConverter(o -> o);

    /**
     * Converter that turns an {@link Integer} into its {@link String} representation.
     */
    private static final Converter INTEGER_TO_STRING = new SimpleConverter(o -> (o instanceof Integer) ? o.toString() : o);

    // using the identity converter for simplicity
    private static final Converter CONVERTER = IDENTITY;

    /**
     * Simple {@link Converter} implementation used for the tests.
     * It delegates conversion to a {@link Function}.
     */
//     private static final class SimpleConverter extends Converter {

//         private final Function<Object, Object> fn;

//         SimpleConverter(Function<Object, Object> fn) {
            this.fn = fn;
        }

//         @Override
//         public Object convert(Object from) {
//             return fn.apply(from);
//         }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object from, Class<T> to) {
            return (T) convert(from);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; use the default constructor.
        // If the library provides a no‑arg constructor for ConverterOptions, it will work.
        // Otherwise, adjust to the appropriate way of obtaining a default options object.
//         ConverterOptions options = new ConverterOptions();
        converter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

    static Stream<Object> emptyInputProvider() {
        return Stream.of(// empty String
        "", // empty byte[]
        new byte[0], // zero‑length CharBuffer
        CharBuffer.allocate(0));
    }

    /**
     * Creates a mock {@link Converter} that simply returns the supplied argument unchanged.
     */
//     private static Converter createIdentityConverter() {
//         Converter mock = mock(Converter.class);
//         // convert(Object)
//         when(mock.convert(any())).thenAnswer(invocation -> invocation.getArgument(0));
//         // convert(Object, Class<T>)
//         when(mock.convert(any(), any())).thenAnswer(invocation -> (Object) invocation.getArgument(0));
//         return mock;
//     }

    /**
     * Creates a mock {@link Converter} that converts {@link Integer} instances to their
     * {@link String} representation, otherwise returns the argument unchanged.
     */
//     private static Converter createIntegerToStringConverter() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any())).thenAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             if (arg instanceof Integer) {
//                 return arg.toString();
//             }
//             return arg;
//         });
//         when(mock.convert(any(), any())).thenAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             if (arg instanceof Integer) {
//                 return arg.toString();
//             }
//             return arg;
//         });
//         return mock;
//     }

    @Test
    void toStringBuilder_withNullInput_returnsEmptyBuilder() {
        // GIVEN
        Object from = null;
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(from, IDENTITY);
        // THEN
        assertNotNull(result, "Resulting StringBuilder should never be null");
        assertEquals(0, result.length(), "StringBuilder should be empty for null input");
    }

    @Test
    void toStringBuilder_withStringInput_returnsBuilderContainingString() {
        // GIVEN
        String from = "Hello, ByteBufferConversions!";
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(from, IDENTITY);
        // THEN
        assertNotNull(result, "Resulting StringBuilder should never be null");
        assertEquals(from, result.toString(), "StringBuilder should contain the exact characters of the input string");
    }

    @Test
    void toStringBuilder_withCharBufferInput_returnsBuilderContainingChars() {
        // GIVEN
        CharBuffer from = CharBuffer.wrap("CharBuffer content");
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(from, IDENTITY);
        // THEN
        assertNotNull(result, "Resulting StringBuilder should never be null");
        assertEquals(from.toString(), result.toString(), "StringBuilder should contain the same characters as the CharBuffer");
    }

    /**
     * Group: Unsupported type
     */
    @Test
    void toStringBuilder_withUnsupportedType_throwsIllegalArgumentException() {
        // GIVEN
        Integer from = 42;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toStringBuilder(from, IDENTITY), "Unsupported input type should cause IllegalArgumentException");
    }

    /**
     * Group: CharBuffer input (already covered, but retained for symmetry)
     */
    @Test
    void toStringBuilder_withCharBufferInput_returnsExpectedBuilder() {
        CharBuffer from = CharBuffer.wrap("hello");
        StringBuilder result = ByteBufferConversions.toStringBuilder(from, IDENTITY);
        assertEquals("hello", result.toString());
    }

    /**
     * Group: ByteBuffer input
     */
    @Test
    void toStringBuilder_withByteBufferInput_returnsBuilderContainingString() {
        // GIVEN
        ByteBuffer from = ByteBuffer.wrap(new byte[] { 'a', 'b', 'c' });
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(from, IDENTITY);
        // THEN
        assertEquals("abc", result.toString(), "ByteBuffer with ASCII bytes should be interpreted as characters");
    }

    /**
     * Group: byte[] input
     */
    @Test
    void toStringBuilder_withByteArrayInput_returnsBuilderContainingString() {
        // GIVEN
        byte[] from = new byte[] { 'x', 'y' };
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(from, IDENTITY);
        // THEN
        assertEquals("xy", result.toString(), "byte[] representing characters should be converted correctly");
    }

    /**
     * Group: char[] input
     */
    @Test
    void toStringBuilder_withCharArrayInput_returnsBuilderContainingString() {
        // GIVEN
        char[] from = new char[] { 'p', 'q' };
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(from, IDENTITY);
        // THEN
        assertEquals("pq", result.toString(), "char[] should be directly turned into a StringBuilder");
    }

    /**
     * Group: StringBuilder input
     */
    @Test
    void toStringBuilder_withStringBuilderInput_returnsCopyBuilder() {
        // GIVEN
        StringBuilder from = new StringBuilder("builder");
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(from, IDENTITY);
        // THEN
        assertEquals("builder", result.toString(), "A new StringBuilder should contain the same characters as the source");
        // Ensure it is a different instance
        assertNotSame(from, result, "Result should be a new instance, not the original");
    }

    /**
     * Group: StringBuffer input
     */
    @Test
    void toStringBuilder_withStringBufferInput_returnsBuilderContainingString() {
        // GIVEN
        StringBuffer from = new StringBuffer("buffer");
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(from, IDENTITY);
        // THEN
        assertEquals("buffer", result.toString());
    }

    /**
     * Group: Empty inputs – parameterized
     */
    @ParameterizedTest(name = "{index}: empty input ''{0}'' should produce empty StringBuilder")
    @MethodSource("emptyInputProvider")
    void toStringBuilder_withEmptyInput_returnsEmptyBuilder(Object from) {
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(from, IDENTITY);
        // THEN
        assertNotNull(result);
        assertEquals(0, result.length(), "Empty input should result in an empty StringBuilder");
    }

    /**
     * Group: Null input (different from the earlier null‑object test)
     */
    @Test
    void toStringBuilder_withExplicitNullFrom_throwsIllegalArgumentException() {
        // GIVEN
        Object from = null;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toStringBuilder(from, IDENTITY), "Passing a null reference should cause IllegalArgumentException");
    }

    /**
     * Group: Converter transforms unsupported type
     */
    @Test
    void toStringBuilder_withConverterTransformingUnsupportedType_returnsBuilder() {
        // GIVEN
        Integer from = 123;
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(from, INTEGER_TO_STRING);
        // THEN
        assertEquals("123", result.toString(), "Converter should transform Integer to its String representation");
    }

    /**
     * Group: Null converter
     */
    @Test
    void toStringBuilder_withNullConverter_throwsIllegalArgumentException() {
        // GIVEN
        String from = "sample";
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toStringBuilder(from, nullConverter), "Passing a null Converter should cause IllegalArgumentException");
    }
}