package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

class NumberConversions_floatingPointToBigDecimal_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Use the constructor that accepts ConverterOptions (default options).
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        converter = null;
    }

    /* -------------------------------------------------------------
     *  Valid numeric conversions – parameterised
     * ------------------------------------------------------------- */
    private static Stream<Arguments> validNumericProvider() {
        return Stream.of(// Double
        Arguments.of(123.45D, null, BigDecimal.valueOf(123.45)), // Float
        Arguments.of(10.5F, null, BigDecimal.valueOf(10.5)), // Numeric String
        Arguments.of("42.0", null, BigDecimal.valueOf(42.0)), // BigDecimal (loss of scale is expected)
        Arguments.of(new BigDecimal("99.99"), null, BigDecimal.valueOf(99.99)), // AtomicInteger
        Arguments.of(new AtomicInteger(7), null, BigDecimal.valueOf(7)), // AtomicLong (max value)
        Arguments.of(new AtomicLong(Long.MAX_VALUE), null, BigDecimal.valueOf(9.223372036854776E18)), // BigInteger (large value – precision loss is intentional)
        Arguments.of(new BigInteger("123456789012345678901234567890"), null, BigDecimal.valueOf(1.2345678901234568E29)));
    }

    /* -------------------------------------------------------------
     *  Special floating‑point values – expect NumberFormatException
     * ------------------------------------------------------------- */
    private static Stream<Arguments> specialFloatProvider() {
        return Stream.of(Arguments.of(Double.NaN), Arguments.of(Double.POSITIVE_INFINITY), Arguments.of(Float.NaN), Arguments.of(Float.NEGATIVE_INFINITY));
    }

    /* -------------------------------------------------------------
     *  Unsupported types – expect IllegalArgumentException
     * ------------------------------------------------------------- */
    private static Stream<Arguments> unsupportedProvider() {
        return Stream.of(Arguments.of(true), Arguments.of(new Object()), Arguments.of(new java.util.Date()), Arguments.of(java.util.Calendar.getInstance()), Arguments.of(java.time.LocalDate.now()));
    }

    /* -------------------------------------------------------------
     *  String edge cases
     * ------------------------------------------------------------- */
    private static Stream<Arguments> stringEdgeProvider() {
        return Stream.of(Arguments.of("-0.0", BigDecimal.valueOf(-0.0)), Arguments.of("1.7976931348623157E308", BigDecimal.valueOf(1.7976931348623157E308)), Arguments.of("-Infinity", NumberFormatException.class));
    }

    /* -------------------------------------------------------------
     *  Invalid string formats – expect NumberFormatException
     * ------------------------------------------------------------- */
    private static Stream<String> invalidStringProvider() {
        return Stream.of("12abc", "   ", "1.2.3");
    }

    @Test
    void testFloatingPointToBigDecimal_WithDouble() {
        Double source = 123.45;
        BigDecimal expected = BigDecimal.valueOf(123.45);
        BigDecimal result = NumberConversions.floatingPointToBigDecimal(source, converter);
        assertEquals(expected, result, "Conversion from Double should produce the correct BigDecimal");
    }

    @Test
    void testFloatingPointToBigDecimal_WithFloat() {
        Float source = 12.34f;
        // Float is widened to double inside the method, so we compare with the double value.
        BigDecimal expected = BigDecimal.valueOf(12.34d);
        BigDecimal result = NumberConversions.floatingPointToBigDecimal(source, converter);
        assertEquals(expected, result, "Conversion from Float should produce the correct BigDecimal");
    }

    @Test
    void testFloatingPointToBigDecimal_WithStringNumber() {
        // The Converter is capable of converting a numeric String to a double.
        String source = "987.65";
        BigDecimal expected = BigDecimal.valueOf(987.65);
        BigDecimal result = NumberConversions.floatingPointToBigDecimal(source, converter);
        assertEquals(expected, result, "Conversion from numeric String should produce the correct BigDecimal");
    }

    @Test
    void testFloatingPointToBigDecimal_WithBigDecimal() {
        // When the source is already a BigDecimal, the conversion should preserve its value.
        BigDecimal source = new BigDecimal("543.21");
        // The method ultimately calls toDouble, which will lose scale, but the contract of
        // floatingPointToBigDecimal is to use BigDecimal.valueOf(double), so we expect that.
        BigDecimal expected = BigDecimal.valueOf(543.21);
        BigDecimal result = NumberConversions.floatingPointToBigDecimal(source, converter);
        assertEquals(expected, result, "Conversion from BigDecimal should match BigDecimal.valueOf(double)");
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("validNumericProvider")
    void testFloatingPointToBigDecimal_ValidNumeric(Object from, Converter conv, BigDecimal expected) {
        // Use the supplied converter (null means the default instance created in @BeforeEach)
        Converter used = (conv != null) ? conv : converter;
        BigDecimal result = NumberConversions.floatingPointToBigDecimal(from, used);
        assertEquals(expected, result, () -> "Conversion of " + (from == null ? "null" : from.getClass().getSimpleName()) + " should produce expected BigDecimal");
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("specialFloatProvider")
    void testFloatingPointToBigDecimal_SpecialFloatingPoints(Object from) {
        assertThrows(NumberFormatException.class, () -> NumberConversions.floatingPointToBigDecimal(from, converter), "Special floating‑point value should cause NumberFormatException");
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("unsupportedProvider")
    void testFloatingPointToBigDecimal_UnsupportedTypes(Object from) {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.floatingPointToBigDecimal(from, converter), "Unsupported type should raise IllegalArgumentException");
    }

    /* -------------------------------------------------------------
     *  Null and empty‑string handling
     * ------------------------------------------------------------- */
    @Test
    void testFloatingPointToBigDecimal_NullInput() {
        // According to the spec, null is treated as 0.0
        BigDecimal result = NumberConversions.floatingPointToBigDecimal(null, converter);
        assertEquals(BigDecimal.valueOf(0.0), result, "Null input should yield BigDecimal 0.0");
    }

    @Test
    void testFloatingPointToBigDecimal_EmptyString() {
        assertThrows(NumberFormatException.class, () -> NumberConversions.floatingPointToBigDecimal("", converter), "Empty string should cause NumberFormatException");
    }

    @ParameterizedTest(name = "[{index}] str={0}")
    @MethodSource("stringEdgeProvider")
    void testFloatingPointToBigDecimal_StringEdgeCases(String str, Object expected) {
        if (expected instanceof Class && ((Class<?>) expected).equals(NumberFormatException.class)) {
            assertThrows(NumberFormatException.class, () -> NumberConversions.floatingPointToBigDecimal(str, converter), "String \"" + str + "\" should cause NumberFormatException");
        } else {
            BigDecimal expectedBd = (BigDecimal) expected;
            BigDecimal result = NumberConversions.floatingPointToBigDecimal(str, converter);
            assertEquals(expectedBd, result, "String \"" + str + "\" should be parsed to expected BigDecimal");
        }
    }

    @ParameterizedTest(name = "[{index}] invalid=\"{0}\"")
    @MethodSource("invalidStringProvider")
    void testFloatingPointToBigDecimal_InvalidStrings(String invalid) {
        assertThrows(NumberFormatException.class, () -> NumberConversions.floatingPointToBigDecimal(invalid, converter), "Invalid numeric string should raise NumberFormatException");
    }

    /* -------------------------------------------------------------
     *  Custom converter influence – normal return
     * ------------------------------------------------------------- */
    @Test
    void testFloatingPointToBigDecimal_CustomConverter_ReturnsValue() {
        // Mock Converter – assume it has a method `convert(Object, Class<?>)` used internally.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq("123"), eq(Double.class))).thenReturn(456.78);
        BigDecimal result = NumberConversions.floatingPointToBigDecimal("123", mockConverter);
        assertEquals(BigDecimal.valueOf(456.78), result, "Custom converter should override default parsing and supply its own double value");
    }

    /* -------------------------------------------------------------
     *  Converter induced failures
     * ------------------------------------------------------------- */
    @Test
    void testFloatingPointToBigDecimal_CustomConverter_ThrowsRuntimeException() {
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Double.class))).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> NumberConversions.floatingPointToBigDecimal("123", mockConverter), "Exception from converter should propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void testFloatingPointToBigDecimal_CustomConverter_ReturnsNull() {
        Converter mockConverter = mock(Converter.class);
        // Returning null should cause a NullPointerException when unboxed to primitive double.
        when(mockConverter.convert(any(), eq(Double.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> NumberConversions.floatingPointToBigDecimal("123", mockConverter), "Null return from converter should lead to NullPointerException");
    }
}