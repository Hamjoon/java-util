package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Year;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class YearConversions_toLong_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly required but keeps the test tidy.
        converter = null;
    }

    private static Stream<Arguments> standardNumericAndTemporalProvider() {
        return Stream.of(// Year instance
        Arguments.of("Year instance should be converted to its numeric year value.", Year.of(2023), 2023L), // Integer
        Arguments.of("Integer value is returned unchanged as long.", Integer.valueOf(42), 42L), // Long within int range (truncated to int)
        Arguments.of("Long within int range is truncated to int and returned as long.", Long.valueOf(12345L), 12345L), // Double truncation
        Arguments.of("Floating‑point numbers are truncated toward zero before conversion.", Double.valueOf(99.99), 99L), // String with sign
        Arguments.of("String containing a valid integer representation is parsed.", "-7", -7L), // Non‑numeric String -> NumberFormatException
        Arguments.of("Non‑numeric String should cause a NumberFormatException.", "notANumber", NumberFormatException.class), // AtomicInteger
        Arguments.of("AtomicInteger value is extracted and converted.", new AtomicInteger(256), 256L), // Boolean true -> 1
        Arguments.of("Boolean true is interpreted as 1.", Boolean.TRUE, 1L), // Boolean false -> 0
        Arguments.of("Boolean false is interpreted as 0.", Boolean.FALSE, 0L));
    }

    private static Stream<Arguments> overflowAndTruncationProvider() {
        return Stream.of(Arguments.of("Negative Year instance should be converted to its numeric year value.", Year.of(-44), -44L), Arguments.of("Long.MAX_VALUE is truncated to int (0x7fffffff) before being returned as long.", Long.valueOf(Long.MAX_VALUE), 2147483647L), Arguments.of("Long.MIN_VALUE is truncated to int (0x80000000) before being returned as long.", Long.valueOf(Long.MIN_VALUE), -2147483648L), Arguments.of("BigInteger just above Integer.MAX_VALUE overflows to Integer.MIN_VALUE when cast to int.", new BigInteger("2147483648"), -2147483648L), Arguments.of("BigDecimal with fractional part is truncated toward zero before conversion.", new BigDecimal("12345.67"), 12345L), Arguments.of("Negative fractional BigDecimal truncates toward zero, yielding zero.", new BigDecimal("-0.99"), 0L), Arguments.of("AtomicLong value is cast to int (low 32 bits) before being returned as long.", new AtomicLong(9876543210L), 1286608618L));
    }

    private static Stream<Arguments> additionalNumericTypesProvider() {
        return Stream.of(Arguments.of("Byte value is widened to long via int conversion.", Byte.valueOf((byte) -128), -128L), Arguments.of("Short value is widened to long via int conversion.", Short.valueOf((short) 32767), 32767L), Arguments.of("Float value is truncated toward zero before conversion.", Float.valueOf(12.34f), 12L));
    }

    private static Stream<Arguments> atomicBooleanProvider() {
        return Stream.of(Arguments.of("AtomicBoolean true is interpreted as 1.", new AtomicBoolean(true), 1L), Arguments.of("AtomicBoolean false is interpreted as 0.", new AtomicBoolean(false), 0L));
    }

    private static Stream<Arguments> nullAndStringEdgeProvider() {
        return Stream.of(// null source -> NullPointerException (per JSON spec)
        Arguments.of("Passing null should raise a NullPointerException.", null, NullPointerException.class), // empty string
        Arguments.of("Empty string cannot be parsed as a number.", "", NumberFormatException.class), // whitespace‑trimmed string
        Arguments.of("String with surrounding whitespace is trimmed and parsed correctly.", "   42   ", 42L), // explicit plus sign
        Arguments.of("String with explicit plus sign is parsed as a positive number.", "+15", 15L), // hexadecimal not supported
        Arguments.of("Hexadecimal string format is not supported and should cause NumberFormatException.", "0x10", NumberFormatException.class));
    }

    private static Stream<Arguments> malformedNumericStringsProvider() {
        return Stream.of(Arguments.of("String containing non‑numeric characters after a valid prefix should trigger NumberFormatException.", "123abc"), Arguments.of("Underscore separators are not supported in numeric strings and should cause NumberFormatException.", "1_000"), Arguments.of("Scientific notation is not accepted by the parser and should result in NumberFormatException.", "1e3"), Arguments.of("A string consisting solely of whitespace cannot be parsed as a number and should raise NumberFormatException.", "   "));
    }

    private static Stream<Arguments> specialFloatingPointProvider() {
        return Stream.of(Arguments.of("NaN is not a valid integer representation and should cause NumberFormatException.", Double.NaN), Arguments.of("Positive infinity cannot be converted to an int and should raise NumberFormatException.", Double.POSITIVE_INFINITY), Arguments.of("Negative infinity cannot be converted to an int and should raise NumberFormatException.", Double.NEGATIVE_INFINITY));
    }

    @Test
    void toLong_fromYear_returnsYearValue() {
        Year year = Year.of(2023);
        long result = YearConversions.toLong(year, converter);
        assertEquals(2023L, result, "Year should be converted to its numeric value");
    }

    @Test
    void toLong_fromStringNumeric_returnsParsedLong() {
        String src = "1999";
        long result = YearConversions.toLong(src, converter);
        assertEquals(1999L, result, "String containing a numeric year should be parsed to long");
    }

    @Test
    void toLong_fromInteger_returnsLongValue() {
        Integer src = 2005;
        long result = YearConversions.toLong(src, converter);
        assertEquals(2005L, result, "Integer should be converted to long preserving the value");
    }

    @Test
    void toLong_fromMapWithYearKey_returnsMappedValue() {
        Map<String, Object> map = new HashMap<>();
        // MapConversions defines the key constant YEAR = "year"
        map.put("year", "2010");
        long result = YearConversions.toLong(map, converter);
        assertEquals(2010L, result, "Map with key 'year' should be converted to the corresponding long value");
    }

    @Test
    void toLong_fromNull_returnsZero() {
        long result = YearConversions.toLong(null, converter);
        assertEquals(0L, result, "Null source should result in 0 for primitive long conversion");
    }

    /**
     * Group: standard numeric and temporal conversions
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("standardNumericAndTemporalProvider")
    void toLong_standardNumericAndTemporal(String description, Object from, Object expected) {
        if (expected instanceof Class) {
            // Expected exception
            assertThrows((Class<? extends Throwable>) expected, () -> YearConversions.toLong(from, converter), description);
        } else {
            long result = YearConversions.toLong(from, converter);
            assertEquals(expected, result, description);
        }
    }

    /**
     * Group: overflow and truncation
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("overflowAndTruncationProvider")
    void toLong_overflowAndTruncation(String description, Object from, long expected) {
        long result = YearConversions.toLong(from, converter);
        assertEquals(expected, result, description);
    }

    /**
     * Group: additional numeric types
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalNumericTypesProvider")
    void toLong_additionalNumericTypes(String description, Object from, long expected) {
        long result = YearConversions.toLong(from, converter);
        assertEquals(expected, result, description);
    }

    /**
     * Group: atomic boolean handling
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("atomicBooleanProvider")
    void toLong_atomicBooleanHandling(String description, AtomicBoolean from, long expected) {
        long result = YearConversions.toLong(from, converter);
        assertEquals(expected, result, description);
    }

    /**
     * Group: null and string edge cases
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullAndStringEdgeProvider")
    void toLong_nullAndStringEdgeCases(String description, Object from, Object expected) {
        if (expected instanceof Class) {
            // Expected exception
            assertThrows((Class<? extends Throwable>) expected, () -> YearConversions.toLong(from, converter), description);
        } else {
            long result = YearConversions.toLong(from, converter);
            assertEquals(expected, result, description);
        }
    }

    /**
     * Group: unsupported type exception
     */
    @Test
    void toLong_unsupportedType_throwsClassCastException() {
        Object unsupported = new Object();
        assertThrows(ClassCastException.class, () -> YearConversions.toLong(unsupported, converter), "Passing an object of a type that has no conversion rule should result in a ClassCastException.");
    }

    /**
     * Group: null converter handling
     */
    @Test
    void toLong_nullConverter_throwsNullPointerException() {
        Integer src = Integer.valueOf(5);
        assertThrows(NullPointerException.class, () -> YearConversions.toLong(src, null), "A null Converter argument should cause a NullPointerException before any conversion is attempted.");
    }

    /**
     * Group: additional malformed numeric strings
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("malformedNumericStringsProvider")
    void toLong_malformedNumericStrings(String description, String src) {
        assertThrows(NumberFormatException.class, () -> YearConversions.toLong(src, converter), description);
    }

    /**
     * Group: special floating‑point values
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("specialFloatingPointProvider")
    void toLong_specialFloatingPointValues(String description, double src) {
        assertThrows(NumberFormatException.class, () -> YearConversions.toLong(src, converter), description);
    }
}