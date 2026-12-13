package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.math.BigInteger;
import java.time.Year;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class YearConversions_toBigInteger_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance.
        // Using the default options provided by the no‑arg constructor of
        // ConverterOptions.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the
        // test class tidy.
        converter = null;
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Integer zero
        Arguments.of(Integer.valueOf(0), BigInteger.valueOf(0), "Integer zero"), // Positive Integer
        Arguments.of(Integer.valueOf(12345), BigInteger.valueOf(12345), "Positive Integer"), // Long fitting into int range
        Arguments.of(Long.valueOf(2147483647L), BigInteger.valueOf(2147483647L), "Long max int"), // Double with fractional part (truncates toward zero)
        Arguments.of(Double.valueOf(42.9), BigInteger.valueOf(42), "Double 42.9"), // Negative numeric String
        Arguments.of("-17", BigInteger.valueOf(-17), "String \"-17\""), // String with leading zeros
        Arguments.of("00123", BigInteger.valueOf(123), "String \"00123\""), // java.time.Year
        Arguments.of(Year.of(1999), BigInteger.valueOf(1999), "Year.of(1999)"), // Map containing YEAR key with Integer value
        Arguments.of(mapOf("year", Integer.valueOf(2022)), BigInteger.valueOf(2022), "Map {year=2022}"), // AtomicInteger
        Arguments.of(new AtomicInteger(77), BigInteger.valueOf(77), "AtomicInteger(77)"), // AtomicLong within int range
        Arguments.of(new AtomicLong(555L), BigInteger.valueOf(555), "AtomicLong(555)"), // AtomicBoolean true
        Arguments.of(new AtomicBoolean(true), BigInteger.valueOf(1), "AtomicBoolean(true)"), // AtomicBoolean false
        Arguments.of(new AtomicBoolean(false), BigInteger.valueOf(0), "AtomicBoolean(false)"), // BigDecimal with fractional part
        Arguments.of(new BigDecimal("12345.67"), BigInteger.valueOf(12345), "BigDecimal 12345.67"), // BigInteger > MAX_INT (clamped)
        Arguments.of(BigInteger.valueOf(9876543210L), BigInteger.valueOf(Integer.MAX_VALUE), "BigInteger > MAX_INT (clamped)"), // Null source
        Arguments.of(null, BigInteger.valueOf(0), "null source"));
    }

    private static Stream<Arguments> boundaryConversionProvider() {
        return Stream.of(// Long.MAX_VALUE (clamped to Integer.MAX_VALUE)
        Arguments.of(Long.MAX_VALUE, BigInteger.valueOf(Integer.MAX_VALUE), "Long.MAX_VALUE"), // Long.MIN_VALUE (clamped to Integer.MIN_VALUE)
        Arguments.of(Long.MIN_VALUE, BigInteger.valueOf(Integer.MIN_VALUE), "Long.MIN_VALUE"), // Integer.MAX_VALUE
        Arguments.of(Integer.MAX_VALUE, BigInteger.valueOf(Integer.MAX_VALUE), "Integer.MAX_VALUE"), // Integer.MIN_VALUE
        Arguments.of(Integer.MIN_VALUE, BigInteger.valueOf(Integer.MIN_VALUE), "Integer.MIN_VALUE"), // String with surrounding whitespace
        Arguments.of("  42  ", BigInteger.valueOf(42), "String with whitespace"), // String with explicit plus sign
        Arguments.of("+17", BigInteger.valueOf(17), "String \"+17\""), // String representing a decimal number
        Arguments.of("123.45", BigInteger.valueOf(123), "String decimal \"123.45\""), // Map with YEAR key as numeric String
        Arguments.of(mapOf("year", "2023"), BigInteger.valueOf(2023), "Map {year=\"2023\"}"), // Map with YEAR key as Double
        Arguments.of(mapOf("year", Double.valueOf(2023.9)), BigInteger.valueOf(2023), "Map {year=2023.9}"), // Map without YEAR key (defaults to zero)
        Arguments.of(mapOf("notYear", Integer.valueOf(2022)), BigInteger.valueOf(0), "Map missing YEAR key"), // AtomicLong exceeding int range (clamped)
        Arguments.of(new AtomicLong(Long.MAX_VALUE), BigInteger.valueOf(Integer.MAX_VALUE), "AtomicLong.MAX_VALUE"), // AtomicLong below int range (clamped)
        Arguments.of(new AtomicLong(Long.MIN_VALUE), BigInteger.valueOf(Integer.MIN_VALUE), "AtomicLong.MIN_VALUE"), // AtomicInteger with Integer.MIN_VALUE
        Arguments.of(new AtomicInteger(Integer.MIN_VALUE), BigInteger.valueOf(Integer.MIN_VALUE), "AtomicInteger MIN_VALUE"), // BigInteger exactly at Integer.MAX_VALUE
        Arguments.of(BigInteger.valueOf(Integer.MAX_VALUE), BigInteger.valueOf(Integer.MAX_VALUE), "BigInteger MAX_INT"), // BigInteger exactly at Integer.MIN_VALUE
        Arguments.of(BigInteger.valueOf(Integer.MIN_VALUE), BigInteger.valueOf(Integer.MIN_VALUE), "BigInteger MIN_INT"), // Negative BigInteger within int range
        Arguments.of(BigInteger.valueOf(-1234567890L), BigInteger.valueOf(-1234567890L), "Negative BigInteger within range"));
    }

    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// NaN
        Arguments.of(Double.NaN, IllegalArgumentException.class, "Double.NaN"), // Positive infinity
        Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class, "Double.POSITIVE_INFINITY"), // Negative infinity
        Arguments.of(Double.NEGATIVE_INFINITY, IllegalArgumentException.class, "Double.NEGATIVE_INFINITY"), // Empty string
        Arguments.of("", IllegalArgumentException.class, "Empty string"), // Non‑numeric string
        Arguments.of("abc123", IllegalArgumentException.class, "Non‑numeric string"), // String literal "null"
        Arguments.of("null", IllegalArgumentException.class, "String \"null\""), // Whitespace‑only string
        Arguments.of("   ", IllegalArgumentException.class, "Whitespace‑only string"), // Hexadecimal notation not supported
        Arguments.of("0xFF", IllegalArgumentException.class, "Hexadecimal string"), // Plain Boolean true
        Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Boolean true"), // Plain Boolean false
        Arguments.of(Boolean.FALSE, IllegalArgumentException.class, "Boolean false"), // Arbitrary Object
        Arguments.of(new Object(), IllegalArgumentException.class, "Unsupported Object"));
    }

    private static Stream<Arguments> customConverterProvider() {
        return Stream.of(// Simple numeric String
        Arguments.of("123", BigInteger.valueOf(123), "String \"123\" with mock Converter"), // Map with YEAR key as String
        Arguments.of(mapOf("year", "2025"), BigInteger.valueOf(2025), "Map {year=\"2025\"} with mock Converter"));
    }

    /* --------------------------------------------------------------------- */
    private static Map<String, Object> mapOf(String key, Object value) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(key, value);
        return map;
    }

    @Test
    void toBigInteger_fromYear_returnsYearValue() {
        // GIVEN
        Year year = Year.of(2023);
        // WHEN
        BigInteger result = YearConversions.toBigInteger(year, converter);
        // THEN
        assertEquals(BigInteger.valueOf(2023), result, "Year should be converted to its numeric value wrapped in BigInteger");
    }

    @Test
    void toBigInteger_fromInteger_returnsSameValue() {
        // GIVEN
        Integer source = 42;
        // WHEN
        BigInteger result = YearConversions.toBigInteger(source, converter);
        // THEN
        assertEquals(BigInteger.valueOf(42), result);
    }

    @Test
    void toBigInteger_fromStringNumeric_returnsParsedValue() {
        // GIVEN
        String source = "1999";
        // WHEN
        BigInteger result = YearConversions.toBigInteger(source, converter);
        // THEN
        assertEquals(BigInteger.valueOf(1999), result);
    }

    @Test
    void toBigInteger_fromLong_returnsCastedValue() {
        // GIVEN
        Long source = 123456789L;
        // WHEN
        BigInteger result = YearConversions.toBigInteger(source, converter);
        // THEN
        // The conversion goes through toInt, so the long is narrowed to int.
        // 123456789 fits into an int, so the value should be preserved.
        assertEquals(BigInteger.valueOf(123456789), result);
    }

    @Test
    void toBigInteger_fromNull_returnsZero() {
        // GIVEN
        Object source = null;
        // WHEN
        BigInteger result = YearConversions.toBigInteger(source, converter);
        // THEN
        // Converter returns 0 for numeric primitives when source is null.
        assertEquals(BigInteger.ZERO, result);
    }

    @Test
    void toBigInteger_fromNonNumericString_throwsNumberFormatException() {
        // GIVEN
        String source = "not-a-number";
        // WHEN / THEN
        // The underlying Converter will try to parse the string as an int and
        // should throw NumberFormatException.  We assert that the exception is
        // propagated.
        assertThrows(NumberFormatException.class, () -> YearConversions.toBigInteger(source, converter));
    }

    @Test
    void toBigInteger_fromUnsupportedType_throwsException() {
        // GIVEN
        // No conversion rule for plain Object -> int
        Object source = new Object();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> YearConversions.toBigInteger(source, converter));
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void toBigInteger_validConversions(Object from, BigInteger expected) {
        // WHEN
        BigInteger result = YearConversions.toBigInteger(from, converter);
        // THEN
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("boundaryConversionProvider")
    void toBigInteger_boundaryConversions(Object from, BigInteger expected) {
        // WHEN
        BigInteger result = YearConversions.toBigInteger(from, converter);
        // THEN
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("exceptionConversionProvider")
    void toBigInteger_invalidConversions(Object from, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> YearConversions.toBigInteger(from, converter), "Expected exception for input: " + from);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("customConverterProvider")
    void toBigInteger_withCustomConverter(Object from, BigInteger expected) {
        // Create a mock Converter – no stubbing needed because YearConversions
        // should handle the conversion itself for the supported types.
        Converter mockConverter = Mockito.mock(Converter.class);
        // WHEN
        BigInteger result = YearConversions.toBigInteger(from, mockConverter);
        // THEN
        assertEquals(expected, result);
    }
}