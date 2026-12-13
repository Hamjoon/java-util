package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.jupiter.api.*;
import java.math.BigInteger;
import java.time.Year;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
// <-- added
import static org.junit.jupiter.params.provider.Arguments.arguments;
// added import for Map.Entry
import java.util.Map.Entry;

@ExtendWith(MockitoExtension.class)
class YearConversions_toBigInteger_Test {

    /**
     * A {@link Converter} that will be shared by all test cases.
     */
    private static Converter converter;

    /**
     * Mocked {@link ConverterOptions} – only the {@code getConverterOverrides()} method is needed.
     */
//     @Mock
    private static ConverterOptions mockOptions;

    /**
     * Shared real converter used for the majority of test cases.
     */
    private static Converter sharedConverter;

    /**
     * Simple {@link ConverterOptions} implementation that returns an empty map of overrides.
     */
    private static final ConverterOptions EMPTY_OPTIONS = new ConverterOptions() {

        @Override
        public Map<Entry<Class<?>, Class<?>>, Convert<?>> getConverterOverrides() {
            return Collections.emptyMap();
        }
    };

    @BeforeAll
    static void setupBeforeAll() {
        // Use the simple empty options for both converters.
        converter = new Converter(EMPTY_OPTIONS);
        sharedConverter = new Converter(EMPTY_OPTIONS);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static resources if needed (none in this case).
        converter = null;
        sharedConverter = null;
    }

    /**
     * Calls {@code YearConversions.toBigInteger} using the provided source object and
     * converter. If {@code converter} is {@code null}, the shared real converter is used.
     */
    private static BigInteger invoke(Object from, Converter converter) {
        return YearConversions.toBigInteger(from, converter != null ? converter : sharedConverter);
    }

    /**
     * Null input handling – both arguments null.
     */
    static Stream<Arguments> nullInputProvider() {
        return Stream.of(arguments(null, null, BigInteger.ZERO, "Both source and converter are null – should treat source as 0."));
    }

    /**
     * Number conversions – Integer, Double, Long.
     */
    static Stream<Arguments> numberConversionProvider() {
        return Stream.of(arguments(42, null, BigInteger.valueOf(42), "Integer should be converted directly."), arguments(3.14, null, BigInteger.valueOf(3), "Double is truncated to its int part before wrapping."), arguments(1234567890123456789L, null, BigInteger.valueOf(1234567890123456789L), "Long value should preserve its full range."));
    }

    /**
     * Year object conversion.
     */
    static Stream<Arguments> yearConversionProvider() {
        return Stream.of(arguments(Year.of(2025), null, BigInteger.valueOf(2025), "Year instance should be converted to its numeric value."));
    }

    /**
     * String numeric conversion – valid and invalid strings.
     */
    static Stream<Arguments> stringConversionProvider() {
        return Stream.of(arguments("-17", null, BigInteger.valueOf(-17), "String representing a valid integer should be parsed."), arguments("   42  ", null, BigInteger.valueOf(42), "String with surrounding whitespace should be trimmed and parsed."), arguments("notANumber", null, IllegalArgumentException.class, "Non‑numeric string should cause IllegalArgumentException."), arguments("", null, IllegalArgumentException.class, "Empty string should cause IllegalArgumentException."), arguments("   ", null, IllegalArgumentException.class, "Whitespace‑only string should cause IllegalArgumentException."), arguments("2147483648", null, IllegalArgumentException.class, "String exceeding Integer.MAX_VALUE should cause IllegalArgumentException."), arguments("0xFF", null, IllegalArgumentException.class, "Hexadecimal notation is not supported – should cause IllegalArgumentException."));
    }

    /**
     * Unsupported type without a converter.
     */
    static Stream<Arguments> unsupportedWithoutConverterProvider() {
        return Stream.of(arguments(new Date(), null, IllegalArgumentException.class, "Unsupported type without converter should cause IllegalArgumentException."));
    }

    /**
     * Integer boundary values.
     */
    static Stream<Arguments> integerBoundaryProvider() {
        return Stream.of(arguments(Integer.MAX_VALUE, null, BigInteger.valueOf(Integer.MAX_VALUE), "Maximum int value should be converted unchanged."), arguments(Integer.MIN_VALUE, null, BigInteger.valueOf(Integer.MIN_VALUE), "Minimum int value should be converted unchanged."));
    }

    /**
     * Long overflow to int (casting).
     */
    static Stream<Arguments> longOverflowProvider() {
        return Stream.of(arguments(Long.MAX_VALUE, null, BigInteger.valueOf(-1), "Long.MAX_VALUE cast to int yields -1."), arguments(Long.MIN_VALUE, null, BigInteger.valueOf(Integer.MIN_VALUE), "Long.MIN_VALUE cast to int yields Integer.MIN_VALUE."));
    }

    /**
     * BigDecimal conversion.
     */
    static Stream<Arguments> bigDecimalProvider() {
        return Stream.of(arguments(new BigDecimal("12345.67"), null, BigInteger.valueOf(12345), "BigDecimal is truncated before wrapping."));
    }

    /**
     * BigInteger overflow handling – reduced to low 32 bits.
     */
    static Stream<Arguments> bigIntegerOverflowProvider() {
        BigInteger big = new BigInteger("9876543210");
        // low 32‑bits as int
        int lowBits = big.intValue();
        return Stream.of(arguments(big, null, BigInteger.valueOf(lowBits), "BigInteger larger than int range is reduced to low 32‑bits."));
    }

    /**
     * Atomic type conversions.
     */
    static Stream<Arguments> atomicConversionProvider() {
        return Stream.of(arguments(new AtomicInteger(55), null, BigInteger.valueOf(55), "AtomicInteger value should be extracted."), arguments(new AtomicLong(1234567890123L), null, BigInteger.valueOf((int) 1234567890123L), "AtomicLong cast to int (truncating higher bits)."), arguments(new AtomicBoolean(true), null, BigInteger.ONE, "AtomicBoolean true maps to 1."), arguments(new AtomicBoolean(false), null, BigInteger.ZERO, "AtomicBoolean false maps to 0."));
    }

    /**
     * Primitive boolean conversion.
     */
    static Stream<Arguments> primitiveBooleanProvider() {
        return Stream.of(arguments(true, null, BigInteger.ONE, "Primitive true should be interpreted as 1."), arguments(false, null, BigInteger.ZERO, "Primitive false should be interpreted as 0."));
    }

    /**
     * Year edge values.
     */
    static Stream<Arguments> yearEdgeProvider() {
        return Stream.of(arguments(Year.of(Year.MIN_VALUE), null, BigInteger.valueOf(Year.MIN_VALUE), "Minimum supported Year value should be converted correctly."), arguments(Year.of(Year.MAX_VALUE), null, BigInteger.valueOf(Year.MAX_VALUE), "Maximum supported Year value should be converted correctly."));
    }

    /**
     * Null source with custom converter returning a value.
     */
    static Stream<Arguments> nullSourceWithCustomConverterProvider() {
        return Stream.of(arguments(null, "return77", BigInteger.valueOf(77), "Null source but custom converter returns 77 – should be wrapped."));
    }

    /**
     * Floating‑point edge cases.
     */
    static Stream<Arguments> floatingPointEdgeProvider() {
        return Stream.of(arguments(Double.NaN, null, BigInteger.ZERO, "NaN is treated as 0."), arguments(Double.POSITIVE_INFINITY, null, BigInteger.valueOf(Integer.MAX_VALUE), "Positive infinity maps to Integer.MAX_VALUE."), arguments(Float.NEGATIVE_INFINITY, null, BigInteger.valueOf(Integer.MIN_VALUE), "Negative infinity maps to Integer.MIN_VALUE."));
    }

    @Test
    void toBigInteger_fromYear_returnsYearValueAsBigInteger() {
        Year year = Year.of(2023);
        BigInteger result = YearConversions.toBigInteger(year, converter);
        assertEquals(BigInteger.valueOf(2023), result, "Conversion of Year to BigInteger should yield the year's numeric value.");
    }

    @Test
    void toBigInteger_fromInteger_returnsSameValueAsBigInteger() {
        Integer number = 42;
        BigInteger result = YearConversions.toBigInteger(number, converter);
        assertEquals(BigInteger.valueOf(42), result, "Conversion of Integer to BigInteger should preserve the numeric value.");
    }

    @Test
    void toBigInteger_fromNull_returnsZero() {
        Object nullValue = null;
        BigInteger result = YearConversions.toBigInteger(nullValue, converter);
        assertEquals(BigInteger.ZERO, result, "Conversion of null should result in BigInteger zero (via toInt returning 0).");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("nullInputProvider")
    void testNullInputHandling(Object from, Converter conv, Object expected, String description) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> invoke(from, conv));
        } else {
            assertEquals(expected, invoke(from, conv), description);
        }
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("numberConversionProvider")
    void testNumberConversions(Object from, Converter conv, Object expected, String description) {
        assertEquals(expected, invoke(from, conv), description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("yearConversionProvider")
    void testYearConversion(Object from, Converter conv, Object expected, String description) {
        assertEquals(expected, invoke(from, conv), description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("stringConversionProvider")
    void testStringConversions(Object from, Converter conv, Object expected, String description) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> invoke(from, conv), description);
        } else {
            assertEquals(expected, invoke(from, conv), description);
        }
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("unsupportedWithoutConverterProvider")
    void testUnsupportedTypeWithoutConverter(Object from, Converter conv, Object expected, String description) {
        assertThrows((Class<? extends Throwable>) expected, () -> invoke(from, conv), description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("integerBoundaryProvider")
    void testIntegerBoundaryValues(Object from, Converter conv, Object expected, String description) {
        assertEquals(expected, invoke(from, conv), description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("longOverflowProvider")
    void testLongOverflowToInt(Object from, Converter conv, Object expected, String description) {
        assertEquals(expected, invoke(from, conv), description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("bigDecimalProvider")
    void testBigDecimalConversion(Object from, Converter conv, Object expected, String description) {
        assertEquals(expected, invoke(from, conv), description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("bigIntegerOverflowProvider")
    void testBigIntegerOverflowHandling(Object from, Converter conv, Object expected, String description) {
        assertEquals(expected, invoke(from, conv), description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("atomicConversionProvider")
    void testAtomicConversions(Object from, Converter conv, Object expected, String description) {
        assertEquals(expected, invoke(from, conv), description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("primitiveBooleanProvider")
    void testPrimitiveBooleanConversion(Object from, Converter conv, Object expected, String description) {
        assertEquals(expected, invoke(from, conv), description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("yearEdgeProvider")
    void testYearEdgeValues(Object from, Converter conv, Object expected, String description) {
        assertEquals(expected, invoke(from, conv), description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("nullSourceWithCustomConverterProvider")
    void testNullSourceWithCustomConverter(Object from, String scenario, Object expected, String description) {
        Converter mockConverter = mock(Converter.class);
        // Scenario "return77"
        when(mockConverter.convert(any(), eq(Integer.class))).thenReturn(77);
        assertEquals(expected, invoke(from, mockConverter), description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("floatingPointEdgeProvider")
    void testFloatingPointEdgeCases(Object from, Converter conv, Object expected, String description) {
        assertEquals(expected, invoke(from, conv), description);
    }
}