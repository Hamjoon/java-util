package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

// Added import for the library‑specific exception used in the test expectations
class Converter_convert2float_Test {

    /* --------------------------------------------------------------------- */
    private static Object toObject(Object descriptor) throws Exception {
        if (!(descriptor instanceof String)) {
            // already a proper object (Integer, Double, Boolean, etc.)
            return descriptor;
        }
        String s = (String) descriptor;
        if (s.startsWith("BigDecimal:")) {
            return new BigDecimal(s.substring("BigDecimal:".length()));
        }
        if (s.startsWith("BigInteger:")) {
            return new BigInteger(s.substring("BigInteger:".length()));
        }
        if (s.startsWith("AtomicInteger:")) {
            return new AtomicInteger(Integer.parseInt(s.substring("AtomicInteger:".length())));
        }
        if (s.startsWith("AtomicLong:")) {
            return new AtomicLong(Long.parseLong(s.substring("AtomicLong:".length())));
        }
        if (s.startsWith("char:")) {
            // the payload is a single character literal, e.g. "char:9"
            return s.charAt("char:".length());
        }
        if (s.startsWith("CharBuffer:")) {
            return CharBuffer.wrap(s.substring("CharBuffer:".length()));
        }
        if (s.startsWith("ByteBuffer:")) {
            return ByteBuffer.wrap(s.substring("ByteBuffer:".length()).getBytes(StandardCharsets.UTF_8));
        }
        if (s.startsWith("Float.NaN")) {
            return Float.NaN;
        }
        if (s.startsWith("Float.POSITIVE_INFINITY")) {
            return Float.POSITIVE_INFINITY;
        }
        if (s.startsWith("Float.NEGATIVE_INFINITY")) {
            return Float.NEGATIVE_INFINITY;
        }
        if (s.startsWith("Date:")) {
            // Simple ISO‑like date without time component
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
            return fmt.parse(s.substring("Date:".length()));
        }
        if (s.startsWith("UUID:")) {
            return UUID.fromString(s.substring("UUID:".length()));
        }
        // plain string (including whitespace, signs, scientific notation, etc.)
        return s;
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> validNumericConversionsProvider() {
        return Stream.of(Arguments.of(42, 42.0f, "Integer to float"), Arguments.of(2.5, 2.5f, "Double to float"), Arguments.of(3.14e2, 314.0f, "Scientific notation Double to float"), Arguments.of("7.89", 7.89f, "Numeric String to float"), Arguments.of("0", 0.0f, "Zero String to float"));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> validBooleanConversionsProvider() {
        return Stream.of(Arguments.of(true, 1.0f, "Boolean true → 1.0f"), Arguments.of(false, 0.0f, "Boolean false → 0.0f"));
    }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> invalidConversionsProvider() {
//         return Stream.of(Arguments.of("not-a-number", IllegalArgumentException.class, "Non‑numeric String → IllegalArgumentException"), Arguments.of(new HashMap<>(), ConversionException.class, "Arbitrary Map → ConversionException"));
//     }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> boundaryNumericConversionsProvider() {
        return Stream.of(Arguments.of(Float.MAX_VALUE, Float.MAX_VALUE, "Float.MAX_VALUE → same value"), Arguments.of(Float.MIN_VALUE, Float.MIN_VALUE, "Float.MIN_VALUE → same value"), Arguments.of(Double.MAX_VALUE, Float.POSITIVE_INFINITY, "Double.MAX_VALUE → +Infinity"), Arguments.of(-Double.MAX_VALUE, Float.NEGATIVE_INFINITY, "Negative Double.MAX_VALUE → -Infinity"), Arguments.of("NaN", Float.NaN, "String \"NaN\" → Float.NaN"));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> stringEdgeCasesProvider() {
        return Stream.of(Arguments.of("  123.45  ", 123.45f, "Whitespace‑trimmed string"), Arguments.of("+6.78", 6.78f, "Explicit plus sign"), Arguments.of("1e2", 100.0f, "Scientific notation in string"), Arguments.of("", IllegalArgumentException.class, "Empty string → IllegalArgumentException"), Arguments.of("   ", IllegalArgumentException.class, "Whitespace‑only string → IllegalArgumentException"));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> otherNumberTypesProvider() {
        return Stream.of(Arguments.of("BigDecimal:12345.6789", 12345.6789f, "BigDecimal conversion"), Arguments.of("BigInteger:987654321", 987654321.0f, "BigInteger conversion"), Arguments.of((byte) 7, 7.0f, "Primitive byte (auto‑boxed)"), Arguments.of((short) -12, -12.0f, "Primitive short (auto‑boxed)"), Arguments.of(1234567890123L, 1234567900000.0f, "Long exceeding 2^24 → nearest float"), Arguments.of("AtomicInteger:55", 55.0f, "AtomicInteger conversion"), Arguments.of("AtomicLong:-99", -99.0f, "AtomicLong conversion"));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> charAndBufferConversionsProvider() {
        return Stream.of(Arguments.of("char:9", 57.0f, "Character '9' → Unicode code point 57"), Arguments.of("CharBuffer:12.34", 12.34f, "CharBuffer containing numeric string"), Arguments.of("ByteBuffer:56.78", 56.78f, "ByteBuffer with UTF‑8 numeric string"));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> specialFloatValuesProvider() {
        return Stream.of(Arguments.of("Float.NaN", Float.NaN, "Float.NaN → NaN"), Arguments.of("Float.POSITIVE_INFINITY", Float.POSITIVE_INFINITY, "Positive infinity preserved"), Arguments.of("Float.NEGATIVE_INFINITY", Float.NEGATIVE_INFINITY, "Negative infinity preserved"));
    }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> unsupportedTypesProvider() {
//         return Stream.of(Arguments.of(new int[] { 1, 2, 3 }, ConversionException.class, "int[] array → ConversionException"), Arguments.of(Arrays.asList(1, 2), ConversionException.class, "List<Integer> → ConversionException"), Arguments.of(Collections.singletonMap("a", 1), ConversionException.class, "Map → ConversionException"), Arguments.of("Date:2023-01-01", ConversionException.class, "java.util.Date → ConversionException"), Arguments.of("UUID:123e4567-e89b-12d3-a456-426614174000", ConversionException.class, "UUID → ConversionException"));
//     }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> invalidBufferContentProvider() {
        return Stream.of(Arguments.of("CharBuffer:abc", IllegalArgumentException.class, "Non‑numeric CharBuffer → IllegalArgumentException"), Arguments.of("ByteBuffer:xyz", IllegalArgumentException.class, "Non‑numeric ByteBuffer → IllegalArgumentException"));
    }

    @Test
    void convert2float_NullInput_ReturnsZero() {
        // given
        Object input = null;
        // when
        float result = Converter.convert2float(input);
        // then
        assertEquals(0.0f, result, "Null input should return Float zero");
    }

    @Test
    void convert2float_IntegerInput_ReturnsCorrespondingFloat() {
        // given
        Integer input = 42;
        // when
        float result = Converter.convert2float(input);
        // then
        assertEquals(42.0f, result, 0.00001f, "Integer should be converted to the same float value");
    }

    @Test
    void convert2float_StringNumericInput_ReturnsParsedFloat() {
        // given
        String input = "123.45";
        // when
        float result = Converter.convert2float(input);
        // then
        assertEquals(123.45f, result, 0.00001f, "Numeric string should be parsed to float");
    }

    @Test
    void convert2float_DoubleInput_ReturnsFloatValue() {
        // given
        Double input = 99.99;
        // when
        float result = Converter.convert2float(input);
        // then
        assertEquals(99.99f, result, 0.00001f, "Double should be converted to float preserving the value");
    }

    @Test
    void convert2float_InvalidString_ThrowsNumberFormatException() {
        // given
        String input = "not-a-number";
        // when / then
        assertThrows(NumberFormatException.class, () -> Converter.convert2float(input), "Non‑numeric string should cause NumberFormatException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validNumericConversionsProvider")
    void convert2float_ValidNumericConversions(Object inputDesc, float expected, String description) throws Exception {
        Object input = toObject(inputDesc);
        float result = Converter.convert2float(input);
        assertEquals(expected, result, 0.00001f, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validBooleanConversionsProvider")
    void convert2float_ValidBooleanConversions(Object inputDesc, float expected, String description) throws Exception {
        Object input = toObject(inputDesc);
        float result = Converter.convert2float(input);
        assertEquals(expected, result, 0.00001f, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidConversionsProvider")
    void convert2float_InvalidConversions(Object inputDesc, Class<? extends Throwable> expectedException, String description) throws Exception {
        Object input = toObject(inputDesc);
        assertThrows(expectedException, () -> Converter.convert2float(input), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("boundaryNumericConversionsProvider")
    void convert2float_BoundaryNumericConversions(Object inputDesc, float expected, String description) throws Exception {
        Object input = toObject(inputDesc);
        float result = Converter.convert2float(input);
        if (Float.isNaN(expected)) {
            assertTrue(Float.isNaN(result), description);
        } else if (Float.isInfinite(expected)) {
            assertTrue(Float.isInfinite(result) && Math.signum(result) == Math.signum(expected), description);
        } else {
            assertEquals(expected, result, 0.00001f, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("stringEdgeCasesProvider")
    void convert2float_StringEdgeCases(Object inputDesc, Object expectedOrException, String description) throws Exception {
        Object input = toObject(inputDesc);
        if (expectedOrException instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> ex = (Class<? extends Throwable>) expectedOrException;
            assertThrows(ex, () -> Converter.convert2float(input), description);
        } else {
            float expected = ((Number) expectedOrException).floatValue();
            float result = Converter.convert2float(input);
            assertEquals(expected, result, 0.00001f, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("otherNumberTypesProvider")
    void convert2float_OtherNumberTypes(Object inputDesc, float expected, String description) throws Exception {
        Object input = toObject(inputDesc);
        float result = Converter.convert2float(input);
        assertEquals(expected, result, 0.00001f, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("charAndBufferConversionsProvider")
    void convert2float_CharAndBufferConversions(Object inputDesc, float expected, String description) throws Exception {
        Object input = toObject(inputDesc);
        float result = Converter.convert2float(input);
        assertEquals(expected, result, 0.00001f, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("specialFloatValuesProvider")
    void convert2float_SpecialFloatValues(Object inputDesc, float expected, String description) throws Exception {
        Object input = toObject(inputDesc);
        float result = Converter.convert2float(input);
        if (Float.isNaN(expected)) {
            assertTrue(Float.isNaN(result), description);
        } else if (Float.isInfinite(expected)) {
            assertTrue(Float.isInfinite(result) && Math.signum(result) == Math.signum(expected), description);
        } else {
            assertEquals(expected, result, 0.00001f, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unsupportedTypesProvider")
    void convert2float_UnsupportedTypes(Object inputDesc, Class<? extends Throwable> expectedException, String description) throws Exception {
        Object input = toObject(inputDesc);
        assertThrows(expectedException, () -> Converter.convert2float(input), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidBufferContentProvider")
    void convert2float_InvalidBufferContent(Object inputDesc, Class<? extends Throwable> expectedException, String description) throws Exception {
        Object input = toObject(inputDesc);
        assertThrows(expectedException, () -> Converter.convert2float(input), description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void convert2float_InvalidStringNumericFormat_ThrowsIllegalArgumentException() {
        String input = "1,000";
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2float(input), "String with grouping comma should raise IllegalArgumentException");
    }
}