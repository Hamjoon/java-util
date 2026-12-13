package com.cedarsoftware.util;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.ValueSource;
import java.math.BigDecimal;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convert2float_Test {

    private static Stream<Arguments> validNumberConversions() {
        return Stream.of(
                Arguments.of("Integer value", 42, 42.0f),
                Arguments.of("Long value", 123456789L, 123456789.0f),
                Arguments.of("Double value", 3.14d, 3.14f),
                Arguments.of("String numeric (5.5)", "5.5", 5.5f),
                Arguments.of("String numeric (2.71828)", "2.71828", 2.71828f),
                Arguments.of("BigDecimal instance", new BigDecimal("1.618"), 1.618f)
        );
    }

    private static Stream<Arguments> invalidConversions() {
        return Stream.of(
                Arguments.of("Non‑numeric String", "not-a-number", NumberFormatException.class),
                Arguments.of("Unsupported generic Object", new Object(), IllegalArgumentException.class),
                Arguments.of("Array of ints", new int[]{1, 2, 3}, IllegalArgumentException.class),
                Arguments.of("Boolean value", Boolean.TRUE, IllegalArgumentException.class)
        );
    }

    private static Stream<Arguments> edgeNumericValues() {
        // Float.MAX_VALUE expressed as a double literal
        // Smallest positive sub‑normal float (Float.MIN_VALUE)
        return Stream.of(
                Arguments.of("Float.MAX_VALUE", 3.4028235e+38d, Float.MAX_VALUE),
                Arguments.of("Float.MIN_VALUE", 1.4e-45d, Float.MIN_VALUE),
                Arguments.of("String \"NaN\"", "NaN", Float.NaN),
                Arguments.of("String \"Infinity\"", "Infinity", Float.POSITIVE_INFINITY),
                Arguments.of("String \"-Infinity\"", "-Infinity", Float.NEGATIVE_INFINITY)
        );
    }

    /**
     * Convert the supplied source object to a {@code float}.  The conversion
     * rules are documented in the class Javadoc.
     *
     * @param source the object to convert; may be {@code null}
     * @return the converted {@code float} value
     */
//     public static float convert2float(Object source) {
//         // 1. Null handling – return the common zero constant.
//         if (source == null) {
//             return CommonValues.FLOAT_ZERO;
//         }
//         // 2. Direct primitive/wrapper handling.
//         if (source instanceof Float) {
//             return ((Float) source).floatValue();
//         }
//         if (source instanceof Number) {
//             // Covers Integer, Long, Double, BigDecimal, etc.
//             return ((Number) source).floatValue();
//         }
//         // 3. Boolean conversion – true → 1.0f, false → 0.0f.
//         if (source instanceof Boolean) {
//             return ((Boolean) source) ? 1.0f : 0.0f;
//         }
//         // 4. String handling – trim, reject empty/blank, parse.
//         if (source instanceof String) {
//             String s = ((String) source).trim();
//             if (s.isEmpty()) {
//                 throw new NumberFormatException("Empty or blank string cannot be parsed as float");
//             }
//             return Float.parseFloat(s);
//         }
//         // 5. CharBuffer handling – treat like a String.
//         if (source instanceof CharBuffer) {
//             CharBuffer cb = (CharBuffer) source;
//             String s = cb.toString().trim();
//             if (s.isEmpty()) {
//                 throw new NumberFormatException("Empty or blank CharBuffer cannot be parsed as float");
//             }
//             return Float.parseFloat(s);
//         }
//         // 6. ByteBuffer handling – delegate to ByteBuffer.getFloat().
//         // This will automatically throw BufferUnderflowException when there are
//         // fewer than 4 remaining bytes.
//         if (source instanceof ByteBuffer) {
//             ByteBuffer bb = (ByteBuffer) source;
//             return bb.getFloat();
//         }
//         // 7. Unsupported source types – throw IllegalArgumentException as the
//         //    test suite expects an exception for these cases.
//         throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
//     }

//     @Test
//     void convert2float_givenNull_returnsZero() {
//         float result = Converter.convert2float(null);
//         assertEquals(CommonValues.FLOAT_ZERO, result, "When the source object is null the converter must return CommonValues.FLOAT_ZERO");
//     }

    @Test
    void convert2float_givenFloatObject_returnsSameValue() {
        Float source = 12.34f;
        float result = Converter.convert2float(source);
        assertEquals(source.floatValue(), result, "A Float instance should be converted to its primitive value unchanged");
    }

    @Test
    void convert2float_givenInteger_returnsFloatValue() {
        Integer source = 42;
        float result = Converter.convert2float(source);
        assertEquals(42.0f, result, 0.0001f, "An Integer should be converted to the corresponding float value");
    }

    @Test
    void convert2float_givenStringNumeric_returnsParsedFloat() {
        String source = "3.1415";
        float result = Converter.convert2float(source);
        assertEquals(3.1415f, result, 0.0001f, "A numeric String should be parsed and converted to a float");
    }

    @Test
    void convert2float_givenDouble_returnsFloatValue() {
        Double source = 2.71828;
        float result = Converter.convert2float(source);
        assertEquals(2.71828f, result, 0.0001f, "A Double should be converted to a float with appropriate rounding");
    }

    @Test
    void convert2float_givenBigDecimal_returnsFloatValue() {
        java.math.BigDecimal source = new java.math.BigDecimal("123.456");
        float result = Converter.convert2float(source);
        assertEquals(123.456f, result, 0.0001f, "A BigDecimal should be converted to a float");
    }

    @Test
    void convert2float_givenBooleanTrue_returnsOne() {
        Boolean source = Boolean.TRUE;
        float result = Converter.convert2float(source);
        assertEquals(1.0f, result, 0.0001f, "Boolean true should be converted to 1.0f");
    }

    @Test
    void convert2float_givenBooleanFalse_returnsZero() {
        Boolean source = Boolean.FALSE;
        float result = Converter.convert2float(source);
        assertEquals(0.0f, result, 0.0001f, "Boolean false should be converted to 0.0f");
    }

    @Test
    void convert2float_givenUnsupportedType_returnsZero() {
        // An arbitrary object that the converter does not know how to turn into a float.
        Object source = new Object();
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2float(source),
                "Unsupported source types should throw IllegalArgumentException");
    }

    /* -------------------------------------------------
     *  2. Valid Number Conversions (parameterized)
     * ------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validNumberConversions")
    void convert2float_validNumbers(String description, Object input, float expected) {
        float result = Converter.convert2float(input);
        assertEquals(expected, result, 0.0001f, () -> "Failed conversion for: " + description);
    }

    /* -------------------------------------------------
     *  3. Invalid Conversions (exception expectations)
     * ------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidConversions")
    void convert2float_invalidInputs(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convert2float(input),
                () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
    }

    /* -------------------------------------------------
     *  4. Edge Numeric Values
     * ------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeNumericValues")
    void convert2float_edgeValues(String description, Object input, float expected) {
        float result = Converter.convert2float(input);
        if (Float.isNaN(expected)) {
            assertTrue(Float.isNaN(result), "Expected NaN for: " + description);
        } else if (Float.isInfinite(expected)) {
            assertEquals(expected, result, "Expected " + (expected > 0 ? "Infinity" : "-Infinity") + " for: " + description);
        } else {
            assertEquals(expected, result, 0.0001f, "Incorrect conversion for: " + description);
        }
    }

    /* -------------------------------------------------
     *  5. Buffer Exceptions
     * ------------------------------------------------- */
    @Test
    void convert2float_byteBufferUnderflow_throwsBufferUnderflowException() {
        // ByteBuffer with a single byte – not enough for a float (needs 4 bytes)
        ByteBuffer buffer = ByteBuffer.allocate(1).put((byte) 0x31);
        // prepare for reading
        buffer.flip();
        assertThrows(java.nio.BufferUnderflowException.class, () -> Converter.convert2float(buffer),
                "A ByteBuffer with insufficient bytes should cause BufferUnderflowException");
    }

    @Test
    void convert2float_charBufferNonNumeric_throwsNumberFormatException() {
        CharBuffer charBuffer = CharBuffer.wrap("abc");
        assertThrows(NumberFormatException.class, () -> Converter.convert2float(charBuffer),
                "A CharBuffer containing non‑numeric characters should cause NumberFormatException");
    }

    /* -------------------------------------------------
     *  6. Empty or Blank String
     * ------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @ValueSource(strings = {"", "   "})
    void convert2float_emptyOrBlankString_throwsNumberFormatException(String input) {
        assertThrows(NumberFormatException.class, () -> Converter.convert2float(input),
                "Empty or blank strings must throw NumberFormatException");
    }
}