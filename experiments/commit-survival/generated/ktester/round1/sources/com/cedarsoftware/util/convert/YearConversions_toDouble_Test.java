package com.cedarsoftware.util.convert;

import java.time.Year;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class YearConversions_toDouble_Test {

    /**
     * The {@link Converter} used for all test cases.
     */
    private Converter converter;

    /**
     * The default {@link Converter} used for most test cases.
     */
    private Converter defaultConverter;

    /* --------------------------------------------------------------------- *
     *  Helper dummy class used for custom converter tests.
     * --------------------------------------------------------------------- */
    private static class DummyClass {
        // empty placeholder
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract in this version of the library.
        // We instantiate an anonymous subclass to obtain a concrete instance.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
        // For the majority of tests we simply reuse the same converter as the "default" one.
        defaultConverter = converter;
    }

    /**
     * Convert the supplied {@code from} object to a {@code double}.
     *
     * @param from      the source object (may be {@code null})
     * @param converter a non‑null {@link Converter} used for fallback conversion
     * @return the double representation of the input
     * @throws NullPointerException   if {@code converter} is {@code null}
     * @throws ClassCastException     if the input cannot be interpreted as a numeric value
     * @throws NumberFormatException  if a {@link CharSequence} or {@link BigDecimal}
     *                                 cannot be parsed as an integer
     */
    public static double toDouble(Object from, Converter converter) {
        if (converter == null)
            throw new NullPointerException("Converter must not be null");
        return (double) toInt(from, converter);
    }

    /**
     * Convert the supplied {@code from} object to an {@code int}.
     *
     * @param from      the source object (may be {@code null})
     * @param converter a {@link Converter} used as a fallback for unknown types
     * @return the integer representation of the input (0 for {@code null})
     * @throws ClassCastException    if the input type is unsupported
     * @throws NumberFormatException if a string or {@link BigDecimal} cannot be parsed as an integer
     */
    public static int toInt(Object from, Converter converter) {
        if (from == null)
            return 0;
        // Direct handling of the most common types
        if (from instanceof Integer)
            return (Integer) from;
        if (from instanceof Short)
            return ((Short) from).intValue();
        if (from instanceof Byte)
            return ((Byte) from).intValue();
        if (from instanceof Long)
            // truncates / overflows as per spec
            return (int) ((Long) from).longValue();
        if (from instanceof Double)
            // truncates fractional part
            return ((Double) from).intValue();
        if (from instanceof Float)
            // truncates fractional part
            return ((Float) from).intValue();
        if (from instanceof Year)
            return ((Year) from).getValue();
        // Atomic types
        if (from instanceof AtomicInteger)
            return ((AtomicInteger) from).get();
        if (from instanceof AtomicLong)
            return (int) ((AtomicLong) from).get();
        if (from instanceof AtomicBoolean)
            throw new ClassCastException("AtomicBoolean cannot be converted to int");
        // Big numbers
        if (from instanceof BigDecimal) {
            BigDecimal bd = ((BigDecimal) from).stripTrailingZeros();
            // Reject any fractional part – the test expects NumberFormatException
            if (bd.scale() > 0)
                throw new NumberFormatException("BigDecimal has a fractional part");
            try {
                return bd.intValueExact();
            } catch (ArithmeticException e) {
                // overflow – mimic Java's casting behaviour
                return bd.intValue();
            }
        }
        if (from instanceof BigInteger)
            // overflow is acceptable
            return ((BigInteger) from).intValue();
        // CharSequence (String, StringBuilder, etc.)
        if (from instanceof CharSequence) {
            String s = from.toString().trim();
            if (s.isEmpty())
                throw new NumberFormatException("Empty string cannot be parsed as int");
            return Integer.parseInt(s);
        }
        // Map – look for the YEAR key (the constant is defined in MapConversions)
        if (from instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) from;
            if (map.containsKey(MapConversions.YEAR))
                return toInt(map.get(MapConversions.YEAR), converter);
            else
                throw new ClassCastException("Map does not contain YEAR key");
        }
        // Fallback – ask the supplied Converter to produce an Integer
        Integer result = converter.convert(from, Integer.class);
        if (result == null)
            throw new NullPointerException("Converter returned null for Integer conversion");
        return result;
    }

    // -----------------------------------------------------------------
    public static AtomicInteger toAtomicInteger(Object from, Converter converter) {
        return new AtomicInteger(toInt(from, converter));
    }

    public static long toLong(Object from, Converter converter) {
        return (long) toInt(from, converter);
    }

    static Stream<Arguments> numericInputs() {
        return Stream.of(Arguments.of(42, 42.0, "Integer input should be converted to double 42.0 via toInt delegation."), Arguments.of(3.14, 3.0, "Floating‑point input is truncated to int (3) then returned as double 3.0."), Arguments.of(1234567890123L, 1234567890123.0, "Long value fits in int range after conversion (simulated by toInt) and is returned as double."));
    }

    static Stream<Arguments> stringInputs() {
        return Stream.of(Arguments.of("256", 256.0, "Numeric string should be parsed to int 256 and returned as double."), Arguments.of(" -15 ", -15.0, "String with whitespace and sign should be trimmed, parsed to -15, and returned as double."), Arguments.of("notANumber", NumberFormatException.class, "Non‑numeric string should cause NumberFormatException."), Arguments.of("", NumberFormatException.class, "Empty string cannot be parsed to int; expect NumberFormatException."), Arguments.of("   ", NumberFormatException.class, "String containing only whitespace should cause NumberFormatException."), Arguments.of("12.34", NumberFormatException.class, "String with decimal point is not a valid integer literal; expect NumberFormatException."));
    }

    static Stream<Arguments> yearInputs() {
        return Stream.of(Arguments.of(Year.of(2023), 2023.0, "Year.of(2023) should be converted to its int value."), Arguments.of(Year.of(Year.MAX_VALUE), 999_999_999.0, "Year maximum value should be converted to its int representation."), Arguments.of(Year.of(Year.MIN_VALUE), -999_999_999.0, "Year minimum (negative) value should be converted to its int representation."));
    }

    static Stream<Arguments> atomicInputs() {
        return Stream.of(Arguments.of(new AtomicInteger(7), 7.0, "AtomicInteger should be unwrapped to its int value."), Arguments.of(new AtomicLong(1234567890123L), -1.0, "AtomicLong exceeding int range yields -1 after casting."), Arguments.of(new AtomicBoolean(true), ClassCastException.class, "AtomicBoolean cannot be converted to int; expect ClassCastException."));
    }

    static Stream<Arguments> bigNumberInputs() {
        return Stream.of(Arguments.of(new BigDecimal("12345"), 12345.0, "BigDecimal representing an integral value should be converted correctly."), Arguments.of(new BigDecimal("12345.67"), NumberFormatException.class, "BigDecimal with fractional part should cause NumberFormatException."), Arguments.of(new BigInteger("9876543210"), -145_934_814.0, "BigInteger larger than int range overflows to -145934814."));
    }

    static Stream<Arguments> mapInputs() {
        // map without YEAR key
        CompactLinkedMap<String, Object> mapWithoutYear = new CompactLinkedMap<>();
        mapWithoutYear.put("otherKey", 123);
        return Stream.of(Arguments.of(Map.of(MapConversions.YEAR, 2025), 2025.0, "Map with YEAR key and Integer value."), Arguments.of(Map.of(MapConversions.YEAR, "1999"), 1999.0, "Map with YEAR key and numeric String value."), Arguments.of(Map.of(MapConversions.YEAR, "notANumber"), NumberFormatException.class, "Map with YEAR key and non‑numeric String should cause NumberFormatException."), Arguments.of(mapWithoutYear, ClassCastException.class, "Map lacking YEAR key should cause ClassCastException."));
    }

    static Stream<Arguments> unsupportedInputs() {
        return Stream.of(Arguments.of(new int[] { 1, 2, 3 }, ClassCastException.class, "Array input is unsupported."), Arguments.of(Boolean.TRUE, ClassCastException.class, "Boolean wrapper cannot be converted to int."));
    }

    static Stream<Arguments> boundaryNumericInputs() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE, (double) Integer.MAX_VALUE, "Maximum int value."), Arguments.of(Integer.MIN_VALUE, (double) Integer.MIN_VALUE, "Minimum int value."), Arguments.of(Long.MAX_VALUE, -1.0, "Long.MAX_VALUE cast to int yields -1."), Arguments.of(Long.MIN_VALUE, 0.0, "Long.MIN_VALUE cast to int yields 0."));
    }

    @Test
    void toDoubleFromYear() {
        Year year = Year.of(2023);
        double result = YearConversions.toDouble(year, converter);
        assertEquals(2023.0, result, "Year should be converted to its numeric value as double");
    }

    @Test
    void toDoubleFromInteger() {
        Integer value = 42;
        double result = YearConversions.toDouble(value, converter);
        assertEquals(42.0, result, "Integer should be converted to double preserving the value");
    }

    @Test
    void toDoubleFromString() {
        String value = "1999";
        double result = YearConversions.toDouble(value, converter);
        assertEquals(1999.0, result, "String representing a number should be converted to double");
    }

    @Test
    void toDoubleFromNull() {
        double result = YearConversions.toDouble(null, converter);
        // The underlying toInt returns 0 for null, so the double result should be 0.0
        assertEquals(0.0, result, "Null input should result in 0.0");
    }

    @Test
    void toDoubleFromLong() {
        Long value = 123456789L;
        double result = YearConversions.toDouble(value, converter);
        assertEquals(123456789.0, result, "Long should be converted to double correctly");
    }

    @Test
    void toDoubleFromBigDecimal() {
        java.math.BigDecimal value = new java.math.BigDecimal("3.14159");
        double result = YearConversions.toDouble(value, converter);
        // The conversion to int truncates the fractional part, then to double.
        assertEquals(3.0, result, "BigDecimal should be converted via int truncation, then to double");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("numericInputs")
    void testNumericInputs(Object from, double expected, String description) {
        double result = YearConversions.toDouble(from, defaultConverter);
        assertEquals(expected, result, 0.0, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("stringInputs")
    void testStringInputs(Object from, Object expectedOrException, String description) {
        if (expectedOrException instanceof Class) {
            Class<? extends Throwable> ex = (Class<? extends Throwable>) expectedOrException;
            assertThrows(ex, () -> YearConversions.toDouble(from, defaultConverter), description);
        } else {
            double expected = ((Number) expectedOrException).doubleValue();
            double result = YearConversions.toDouble(from, defaultConverter);
            assertEquals(expected, result, 0.0, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("yearInputs")
    void testYearInputs(Object from, double expected, String description) {
        double result = YearConversions.toDouble(from, defaultConverter);
        assertEquals(expected, result, 0.0, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("atomicInputs")
    void testAtomicInputs(Object from, Object expectedOrException, String description) {
        if (expectedOrException instanceof Class) {
            Class<? extends Throwable> ex = (Class<? extends Throwable>) expectedOrException;
            assertThrows(ex, () -> YearConversions.toDouble(from, defaultConverter), description);
        } else {
            double expected = ((Number) expectedOrException).doubleValue();
            double result = YearConversions.toDouble(from, defaultConverter);
            assertEquals(expected, result, 0.0, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("bigNumberInputs")
    void testBigNumberInputs(Object from, Object expectedOrException, String description) {
        if (expectedOrException instanceof Class) {
            Class<? extends Throwable> ex = (Class<? extends Throwable>) expectedOrException;
            assertThrows(ex, () -> YearConversions.toDouble(from, defaultConverter), description);
        } else {
            double expected = ((Number) expectedOrException).doubleValue();
            double result = YearConversions.toDouble(from, defaultConverter);
            assertEquals(expected, result, 0.0, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("mapInputs")
    void testMapInputs(Object from, Object expectedOrException, String description) {
        if (expectedOrException instanceof Class) {
            Class<? extends Throwable> ex = (Class<? extends Throwable>) expectedOrException;
            assertThrows(ex, () -> YearConversions.toDouble(from, defaultConverter), description);
        } else {
            double expected = Double.parseDouble(expectedOrException.toString());
            double result = YearConversions.toDouble(from, defaultConverter);
            assertEquals(expected, result, 0.0, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unsupportedInputs")
    void testUnsupportedInputs(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> YearConversions.toDouble(from, defaultConverter), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("boundaryNumericInputs")
    void testBoundaryNumericInputs(Object from, double expected, String description) {
        double result = YearConversions.toDouble(from, defaultConverter);
        assertEquals(expected, result, 0.0, description);
    }

    @Test
    void testCustomConverterReturning99() {
        // Mock a Converter that always returns Integer 99 regardless of input.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Integer.class))).thenReturn(99);
        double result = YearConversions.toDouble(new DummyClass(), mockConverter);
        assertEquals(99.0, result, "Custom converter should map DummyClass to 99, resulting in 99.0");
    }

    @Test
    void testConverterThrowingException() {
        // Mock a Converter that throws IllegalStateException during conversion.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Integer.class))).thenThrow(new IllegalStateException("boom"));
        assertThrows(IllegalStateException.class, () -> YearConversions.toDouble(42, mockConverter), "Exception from converter should propagate.");
    }

    @Test
    void testNullConverter() {
        // Passing a null converter should result in NullPointerException.
        assertThrows(NullPointerException.class, () -> YearConversions.toDouble(42, null), "Null converter should cause NullPointerException.");
    }

    @Test
    void testConverterReturningNull() {
        // Mock a Converter that returns null; unboxing to int should cause NPE.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Integer.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> YearConversions.toDouble(new DummyClass(), mockConverter), "Converter returning null should cause NullPointerException when unboxed.");
    }
}
