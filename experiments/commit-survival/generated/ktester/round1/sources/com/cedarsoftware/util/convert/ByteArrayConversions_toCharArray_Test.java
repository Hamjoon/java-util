package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toCharArray_Test {

    /**
     * Converter used for all tests.
     */
    private static Converter converter;

    /**
     * Converter used for the default‑conversion tests (null is passed to the method).
     */
    private static Converter defaultConverter;

    /**
     * Converter that converts a Number to an uppercase hexadecimal string.
     */
//     private static final class HexStringConverter extends Converter {

        HexStringConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object source, Class<?> target) {
//             if (source instanceof Number) {
//                 return Integer.toHexString(((Number) source).intValue()).toUpperCase();
//             }
//             return source;
//         }
    }

    /**
     * Converter that reverses a CharSequence before returning it.
     */
//     private static final class ReverseStringConverter extends Converter {

        ReverseStringConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object source, Class<?> target) {
//             if (source instanceof CharSequence) {
//                 StringBuilder sb = new StringBuilder((CharSequence) source);
//                 return sb.reverse().toString();
//             }
//             return source;
//         }
    }

    /**
     * Converter that always returns {@code null}.
     */
//     private static final class NullReturningConverter extends Converter {

        NullReturningConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object source, Class<?> target) {
//             return null;
//         }
    }

    /**
     * Converter that throws an IllegalArgumentException for any input.
     */
//     private static final class ThrowingConverter extends Converter {

        ThrowingConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object source, Class<?> target) {
//             throw new IllegalArgumentException("Conversion not supported");
//         }
    }

    /**
     * Simple object whose toString() returns a constant string.
     */
    private static final class MyObj {

        @Override
        public String toString() {
            return "custom";
        }
    }

    /**
     * Object whose toString() deliberately throws a RuntimeException.
     */
    private static final class BadToString {

        @Override
        public String toString() {
            throw new RuntimeException("Bad toString!");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; using the default constructor.
        // If a different constructor is needed, adjust accordingly.
//         ConverterOptions options = new ConverterOptions();
        converter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static resources if any (none for this test).
        converter = null;
    }

    private static Stream<Arguments> standardConversionProvider() {
        return Stream.of(// String input – should be unchanged
        Arguments.of("hello world", null, "String input should be returned unchanged as a char array.", "hello world".toCharArray()), // StringBuilder
        Arguments.of(new StringBuilder("abc"), null, "StringBuilder should be converted to its string representation and then to a char array.", "abc".toCharArray()), // StringBuffer
        Arguments.of(new StringBuffer("xyz"), null, "StringBuffer conversion follows the same path as StringBuilder.", "xyz".toCharArray()), // Integer (numeric)
        Arguments.of(12345, null, "Numeric types are converted via their toString() representation.", "12345".toCharArray()), // BigDecimal
        Arguments.of(new java.math.BigDecimal("12.34"), null, "BigDecimal should be converted to its string form.", "12.34".toCharArray()));
    }

    private static Stream<Arguments> additionalConversionProvider() {
        return Stream.of(// null input
        Arguments.of(null, null, "Null input should be converted to the string \"null\" and then to a char array.", "null".toCharArray()), // empty string
        Arguments.of("", null, "Empty string should result in an empty char array.", new char[0]), // byte[] representing ASCII characters
        Arguments.of(new byte[] { 65, 66, 67 }, null, "A byte array representing ASCII characters should be converted to the corresponding char array.", new char[] { 'A', 'B', 'C' }), // char[]
        Arguments.of(new char[] { 'x', 'y', 'z' }, null, "A char array should be turned into a String via toString and then back to the same char sequence.", new char[] { 'x', 'y', 'z' }), // boolean true
        Arguments.of(true, null, "Boolean true is converted via its toString representation \"true\".", "true".toCharArray()), // double (negative)
        Arguments.of(-123.45, null, "A double value is converted to its decimal string representation.", "-123.45".toCharArray()), // BigInteger
        Arguments.of(new java.math.BigInteger("12345678901234567890"), null, "BigInteger should be converted to its decimal string form.", "12345678901234567890".toCharArray()), // custom object with overridden toString()
        Arguments.of(new MyObj(), null, "A custom object whose toString() returns \"custom\" should produce that char array.", "custom".toCharArray()));
    }

    @Test
    void toCharArray_givenString_returnsMatchingCharArray() {
        // GIVEN
        String source = "Hello, World!";
        // WHEN
        char[] result = ByteArrayConversions.toCharArray(source, null);
        // THEN
        assertArrayEquals(source.toCharArray(), result, "The char array returned by toCharArray should match the source string's char array.");
    }

    @Test
    void toCharArray_givenByteArray_returnsMatchingCharArray() {
        // GIVEN
        byte[] sourceBytes = "ByteArray".getBytes(StandardCharsets.UTF_8);
        String expectedString = new String(sourceBytes, StandardCharsets.UTF_8);
        char[] expectedChars = expectedString.toCharArray();
        // WHEN
        char[] result = ByteArrayConversions.toCharArray(sourceBytes, null);
        // THEN
        assertArrayEquals(expectedChars, result, "The char array returned from a byte[] source should represent the same characters as the original string.");
    }

    @Test
    void toCharArray_givenCharBuffer_returnsMatchingCharArray() {
        // GIVEN
        java.nio.CharBuffer buffer = java.nio.CharBuffer.wrap("CharBufferTest");
        // WHEN
        char[] result = ByteArrayConversions.toCharArray(buffer, null);
        // THEN
        assertArrayEquals(buffer.array(), result, "The char array returned from a CharBuffer should match the buffer's underlying char array.");
    }

    @Test
    void toCharArray_givenNull_returnsEmptyCharArray() {
        // GIVEN
        Object source = null;
        // WHEN
        char[] result = ByteArrayConversions.toCharArray(source, null);
        // THEN
        assertArrayEquals("null".toCharArray(), result, "When the source object is null, the conversion should produce the string \"null\".");
    }

    /* --------------------------------------------------------------
     *  Standard conversions – primitive and common objects
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("standardConversionProvider")
    void toCharArray_standardConversions(Object from, Converter converter, String description, char[] expected) {
        // WHEN
        char[] result = ByteArrayConversions.toCharArray(from, converter);
        // THEN
        assertArrayEquals(expected, result, () -> "Failed for case: " + description);
    }

    /* --------------------------------------------------------------
     *  Additional conversions – arrays and primitives
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("additionalConversionProvider")
    void toCharArray_additionalConversions(Object from, Converter converter, String description, char[] expected) {
        char[] result = ByteArrayConversions.toCharArray(from, converter);
        assertArrayEquals(expected, result, () -> "Failed for case: " + description);
    }

    /* --------------------------------------------------------------
     *  Custom converter usage
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_customHexStringConverter() {
        // GIVEN – a mock Converter that turns a Number into an uppercase hex string
        Converter hexConverter = mock(Converter.class);
        when(hexConverter.convert(eq(255), any())).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            return Integer.toHexString(((Number) src).intValue()).toUpperCase();
        });
        // WHEN
        char[] result = ByteArrayConversions.toCharArray(255, hexConverter);
        // THEN
        assertArrayEquals("FF".toCharArray(), result, "HexStringConverter should convert integer 255 to \"FF\".");
    }

    @Test
    void toCharArray_customReverseStringConverter() {
        // GIVEN – a mock Converter that reverses a CharSequence
        Converter reverseConverter = mock(Converter.class);
        when(reverseConverter.convert(any(), any())).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            if (src instanceof CharSequence) {
                return new StringBuilder((CharSequence) src).reverse().toString();
            }
            return src;
        });
        // WHEN
        char[] result = ByteArrayConversions.toCharArray("test", reverseConverter);
        // THEN
        assertArrayEquals("tset".toCharArray(), result, "ReverseStringConverter should reverse the input string before conversion.");
    }

    /* --------------------------------------------------------------
     *  Edge cases – large and special strings
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_veryLongString() {
        // GIVEN
        String longString = "a".repeat(1000);
        // WHEN
        char[] result = ByteArrayConversions.toCharArray(longString, null);
        // THEN
        assertEquals(1000, result.length, "The resulting char array length must equal the input string length.");
        assertArrayEquals(longString.toCharArray(), result, "All characters must be preserved for a very long string.");
    }

    @Test
    void toCharArray_controlCharacters() {
        // GIVEN
        String control = "\u0000\u0001\u007F";
        // WHEN
        char[] result = ByteArrayConversions.toCharArray(control, null);
        // THEN
        assertArrayEquals(control.toCharArray(), result, "Control and non‑printable characters must be preserved unchanged.");
    }

    /* --------------------------------------------------------------
     *  Exception scenarios – converter returns null
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_converterReturnsNull_throwsNPE() {
        // GIVEN – a mock Converter that always returns null
        Converter nullReturning = mock(Converter.class);
        when(nullReturning.convert(any(), any())).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toCharArray(123, nullReturning), "If the converter returns null, toString() yields null and .toCharArray() should throw NPE.");
    }

    /* --------------------------------------------------------------
     *  Exception scenarios – converter throws exception
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_converterThrowsException_propagates() {
        // GIVEN – a mock Converter that throws IllegalArgumentException
        Converter throwing = mock(Converter.class);
        when(throwing.convert(any(), any())).thenThrow(new IllegalArgumentException("Conversion not supported"));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> ByteArrayConversions.toCharArray("test", throwing), "A converter that throws should propagate its exception.");
    }

    /* --------------------------------------------------------------
     *  Exception scenarios – source object's toString throws
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_sourceToStringThrows_propagates() {
        // GIVEN
        BadToString bad = new BadToString();
        // WHEN / THEN
        assertThrows(RuntimeException.class, () -> ByteArrayConversions.toCharArray(bad, null), "If the source object's toString() throws, the exception should propagate.");
    }
}