package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.math.BigInteger;
import java.time.Year;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

class YearConversions_toBigInteger_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter can be used for any internal conversion that YearConversions may delegate to.
        // The Converter class does not have a no‑arg constructor; it requires a ConverterOptions instance.
        // Using a fresh, default options object is sufficient for these tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test at the moment.
        converter = null;
    }

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Integer → BigInteger
        Arguments.of("Converts a plain Integer to BigInteger; should return the same numeric value.", Integer.valueOf(42), BigInteger.valueOf(42)), // Long within int range → BigInteger
        Arguments.of("Converts a Long whose value fits in an int; the result should be the same number.", Long.valueOf(123L), BigInteger.valueOf(123)), // Double (fractional part truncated) → BigInteger
        Arguments.of("Converts a Double; fractional part is truncated when casting to int, then wrapped in BigInteger.", Double.valueOf(12.9), BigInteger.valueOf(12)), // String numeric → BigInteger
        Arguments.of("String containing a valid integer representation should be parsed and converted.", "56", BigInteger.valueOf(56)), // Year instance → BigInteger
        Arguments.of("Year instance should be converted using its numeric value.", Year.of(1999), BigInteger.valueOf(1999)), // BigDecimal whole number → BigInteger
        Arguments.of("BigDecimal is converted via its intValue (exact for whole numbers).", BigDecimal.valueOf(777), BigInteger.valueOf(777)), // AtomicInteger → BigInteger
        Arguments.of("AtomicInteger's current value should be extracted and converted.", new AtomicInteger(-5), BigInteger.valueOf(-5)), // Null source → BigInteger.ZERO
        Arguments.of("Null source object should be treated as zero (BigInteger.ZERO).", null, BigInteger.ZERO));
    }

    private static Stream<Arguments> exceptionConversionsProvider() {
        return Stream.of(// Long overflow → ArithmeticException
        Arguments.of("Long value exceeds Integer.MAX_VALUE; toInt should detect overflow and throw an ArithmeticException.", Long.valueOf(2147483648L), ArithmeticException.class), // Non‑numeric String → NumberFormatException
        Arguments.of("Non‑numeric String cannot be parsed; toInt should throw NumberFormatException.", "abc", NumberFormatException.class), // Null source expecting NullPointerException (as per JSON, though implementation may differ)
        Arguments.of("Null source object should cause a NullPointerException (or be handled as per implementation).", null, NullPointerException.class), // Boolean (unsupported) → IllegalArgumentException
        Arguments.of("Boolean is not a supported source type; conversion should fail with IllegalArgumentException.", Boolean.TRUE, IllegalArgumentException.class), // Arbitrary Object (unsupported) → IllegalArgumentException
        Arguments.of("An arbitrary Object cannot be converted to an int; toInt should throw IllegalArgumentException.", new Object(), IllegalArgumentException.class));
    }

    @Test
    void toBigInteger_fromYear_returnsYearValue() {
        // GIVEN
        Year year = Year.of(2023);
        // WHEN
        BigInteger result = YearConversions.toBigInteger(year, converter);
        // THEN
        assertEquals(BigInteger.valueOf(2023), result, "BigInteger conversion of a Year should equal the year value");
    }

    @Test
    void toBigInteger_fromInteger_returnsSameValue() {
        // GIVEN
        Integer number = 42;
        // WHEN
        BigInteger result = YearConversions.toBigInteger(number, converter);
        // THEN
        assertEquals(BigInteger.valueOf(42), result, "BigInteger conversion of an Integer should equal the integer value");
    }

    @Test
    void toBigInteger_fromNull_returnsZero() {
        // GIVEN
        Object nullObj = null;
        // WHEN
        BigInteger result = YearConversions.toBigInteger(nullObj, converter);
        // THEN
        assertEquals(BigInteger.ZERO, result, "BigInteger conversion of null should return 0 (BigInteger.ZERO)");
    }

    /**
     * Valid conversion scenarios where a concrete {@link BigInteger} result is expected.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionsProvider")
    void toBigInteger_validConversions(String description, Object from, BigInteger expected) {
        // The original JSON uses a null converter; we pass null to stay faithful to the spec.
        // The method should still work for the supported source types.
        BigInteger result = YearConversions.toBigInteger(from, null);
        assertEquals(expected, result, () -> "Conversion failed for case: " + description);
    }

    /**
     * Scenarios that are expected to throw an exception.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionConversionsProvider")
    void toBigInteger_exceptionConversions(String description, Object from, Class<? extends Throwable> expectedException) {
        // Pass a null converter as per the JSON definition.
        assertThrows(expectedException, () -> YearConversions.toBigInteger(from, null), () -> "Expected exception not thrown for case: " + description);
    }
}