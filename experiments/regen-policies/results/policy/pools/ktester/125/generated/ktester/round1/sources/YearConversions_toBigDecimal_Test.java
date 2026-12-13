package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.time.Year;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class YearConversions_toBigDecimal_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter requires a ConverterOptions instance; using the default options.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        converter = null;
    }

    private static Stream<Arguments> validNumericConversions() {
        return Stream.of(arguments("Integer literal should be converted to a BigDecimal with the same numeric value.", 123, BigDecimal.valueOf(123)), arguments("Long value should be converted to a BigDecimal via toInt (truncates to int) and then wrapped.", 123L, BigDecimal.valueOf(123)), arguments("Floating‑point value is first converted to int (dropping the fractional part) and then to BigDecimal.", 123.45, BigDecimal.valueOf(123)), arguments("String containing a decimal integer should be parsed, converted to int and wrapped as BigDecimal.", "456", BigDecimal.valueOf(456)));
    }

    private static Stream<Arguments> validYearAndAtomicConversions() {
        return Stream.of(arguments("A java.time.Year instance should be converted to its int value (2023) and wrapped in a BigDecimal.", Year.of(2023), BigDecimal.valueOf(2023)), arguments("AtomicInteger should be unwrapped to its int value and converted to BigDecimal.", new AtomicInteger(42), BigDecimal.valueOf(42)), arguments("AtomicLong is converted via toInt (truncates to int) and then to BigDecimal.", new AtomicLong(99L), BigDecimal.valueOf(99)), arguments("AtomicBoolean true maps to int 1, false would map to 0.", new AtomicBoolean(true), BigDecimal.valueOf(1)), arguments("BigInteger within int range is converted to int then to BigDecimal.", new BigInteger("12345"), BigDecimal.valueOf(12345)));
    }

    private static Stream<Arguments> boundaryIntValues() {
        return Stream.of(arguments("Maximum int value should be preserved in the resulting BigDecimal.", Integer.MAX_VALUE, BigDecimal.valueOf(2147483647L)), arguments("Minimum int value should be preserved in the resulting BigDecimal.", Integer.MIN_VALUE, BigDecimal.valueOf(-2147483648L)), arguments("String representation of Integer.MAX_VALUE should be parsed correctly.", String.valueOf(Integer.MAX_VALUE), BigDecimal.valueOf(2147483647L)), arguments("String representation of Integer.MIN_VALUE should be parsed correctly.", String.valueOf(Integer.MIN_VALUE), BigDecimal.valueOf(-2147483648L)));
    }

    private static Stream<Arguments> validStringVariations() {
        return Stream.of(arguments("String with leading/trailing whitespace should be trimmed and parsed.", "   77   ", BigDecimal.valueOf(77)), arguments("String with explicit plus sign should be parsed as positive integer.", "+88", BigDecimal.valueOf(88)), arguments("Negative numeric string should be parsed to a negative BigDecimal.", "-99", BigDecimal.valueOf(-99)));
    }

    private static Stream<Arguments> invalidInputs() {
        return Stream.of(arguments("Non‑numeric string cannot be parsed to int; toInt should throw NumberFormatException.", "abc123", NumberFormatException.class), arguments("Unsupported object type should cause toInt to throw IllegalArgumentException.", new Object(), IllegalArgumentException.class));
    }

    private static Stream<Arguments> overflowScenarios() {
        return Stream.of(arguments("String representing a value larger than Integer.MAX_VALUE should cause toInt to overflow and throw NumberFormatException.", "2147483648", NumberFormatException.class), arguments("String representing a value smaller than Integer.MIN_VALUE should cause toInt to overflow and throw NumberFormatException.", "-2147483649", NumberFormatException.class), arguments("BigInteger value outside the int range cannot be converted to int; toInt should throw ArithmeticException.", new BigInteger("999999999999999999"), ArithmeticException.class), arguments("AtomicLong holding a value larger than Integer.MAX_VALUE overflows when converted to int, resulting in ArithmeticException.", new AtomicLong(Long.MAX_VALUE), ArithmeticException.class));
    }

    @Test
    void toBigDecimal_fromYear_returnsCorrectBigDecimal() {
        // GIVEN
        Year year = Year.of(2023);
        // WHEN
        BigDecimal result = YearConversions.toBigDecimal(year, converter);
        // THEN
        assertEquals(BigDecimal.valueOf(2023), result, "BigDecimal value should match the integer value of the Year instance");
    }

    @Test
    void toBigDecimal_fromNull_returnsZeroBigDecimal() {
        // GIVEN
        Object nullValue = null;
        // WHEN
        BigDecimal result = YearConversions.toBigDecimal(nullValue, converter);
        // THEN
        assertEquals(BigDecimal.ZERO, result, "Null input should be converted to a BigDecimal representing 0");
    }

    @Test
    void toBigDecimal_fromStringRepresentingYear_isConvertedViaConverter() {
        // GIVEN
        // The Converter can turn a numeric String into an Integer, which YearConversions
        // will then treat as a year number.
        String yearString = "1999";
        // WHEN
        BigDecimal result = YearConversions.toBigDecimal(yearString, converter);
        // THEN
        assertEquals(BigDecimal.valueOf(1999), result, "String containing a numeric year should be converted to the corresponding BigDecimal");
    }

    @Test
    void toBigDecimal_fromMapContainingYearKey_isHandledByConverter() {
        // GIVEN
        // The MapConversions class defines a constant key for year values.
        // Using that key ensures the Converter extracts the correct value.
        Map<String, Object> map = Map.of(MapConversions.YEAR, 2015);
        // WHEN
        BigDecimal result = YearConversions.toBigDecimal(map, converter);
        // THEN
        assertEquals(BigDecimal.valueOf(2015), result, "Map with YEAR key should be converted to the corresponding BigDecimal");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validNumericConversions")
    void toBigDecimal_validNumericConversions(String description, Object from, BigDecimal expected) {
        BigDecimal result = YearConversions.toBigDecimal(from, converter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validYearAndAtomicConversions")
    void toBigDecimal_validYearAndAtomicConversions(String description, Object from, BigDecimal expected) {
        BigDecimal result = YearConversions.toBigDecimal(from, converter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryIntValues")
    void toBigDecimal_boundaryIntValues(String description, Object from, BigDecimal expected) {
        BigDecimal result = YearConversions.toBigDecimal(from, converter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validStringVariations")
    void toBigDecimal_validStringVariations(String description, Object from, BigDecimal expected) {
        BigDecimal result = YearConversions.toBigDecimal(from, converter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidInputs")
    void toBigDecimal_invalidInputs(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> YearConversions.toBigDecimal(from, converter), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("overflowScenarios")
    void toBigDecimal_overflowScenarios(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> YearConversions.toBigDecimal(from, converter), description);
    }
}