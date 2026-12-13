package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.LocalTime;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toLocalTime_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default constructor of ConverterOptions provides the standard configuration.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    private static Stream<Arguments> validConversions() {
        return Stream.of(// from JSON group "Valid conversions"
        Arguments.of("0", "00:00"), Arguments.of("12345.678901234", "03:25:45.678901234"), Arguments.of("86399.999999999", "23:59:59.999999999"));
    }

    private static Stream<Arguments> boundaryValues() {
        return Stream.of(// from JSON group "Boundary values"
        Arguments.of("0.000000001", "00:00:00.000000001"), Arguments.of("86399.999999998", "23:59:59.999999998"));
    }

    private static Stream<Arguments> wholeSecondConversions() {
        return Stream.of(// from JSON group "Whole‑second conversions"
        Arguments.of("3600", "01:00"), Arguments.of("43200", "12:00"));
    }

    private static Stream<Arguments> precisionTruncation() {
        return Stream.of(// from JSON group "Precision truncation"
        Arguments.of("1.999999999", "00:00:01.999999999"), Arguments.of("1.123456789123", "00:00:01.123456789"));
    }

    private static Stream<Arguments> rangeViolations() {
        return Stream.of(// from JSON group "Invalid inputs – range violations"
        Arguments.of("-0.1"), Arguments.of("86400"));
    }

    @Test
    void shouldConvertZeroSecondsToMidnight() {
        // given
        BigDecimal seconds = BigDecimal.ZERO;
        // when
        LocalTime result = BigDecimalConversions.toLocalTime(seconds, converter);
        // then
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    void shouldConvertWholeSeconds() {
        // given
        // 1 second after midnight
        BigDecimal seconds = BigDecimal.valueOf(1);
        // when
        LocalTime result = BigDecimalConversions.toLocalTime(seconds, converter);
        // then
        assertEquals(LocalTime.of(0, 0, 1), result);
    }

    @Test
    void shouldConvertFractionalSeconds() {
        // given
        // 1.5 seconds = 1 second + 500,000,000 nanoseconds
        BigDecimal seconds = new BigDecimal("1.5");
        // when
        LocalTime result = BigDecimalConversions.toLocalTime(seconds, converter);
        // then
        assertEquals(LocalTime.of(0, 0, 1, 500_000_000), result);
    }

    @Test
    void shouldConvertMaximumAllowedValue() {
        // given
        // 86 399.999 999 999 seconds is the last nanosecond of the day
        BigDecimal seconds = new BigDecimal("86399.999999999");
        // when
        LocalTime result = BigDecimalConversions.toLocalTime(seconds, converter);
        // then
        assertEquals(LocalTime.of(23, 59, 59, 999_999_999), result);
    }

    @Test
    void shouldThrowWhenNegativeSecondsProvided() {
        // given
        BigDecimal seconds = new BigDecimal("-0.001");
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toLocalTime(seconds, converter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399.999999999"));
    }

    @Test
    void shouldThrowWhenValueExceedsDayLength() {
        // given
        // 86 400 seconds is exactly one day, which is out of range for LocalTime
        BigDecimal seconds = new BigDecimal("86400");
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toLocalTime(seconds, converter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399.999999999"));
    }

    /**
     * Valid conversions – typical, fractional, and maximum value.
     */
    @ParameterizedTest(name = "[{index}] {0} seconds → {1}")
    @MethodSource("validConversions")
    void shouldConvertValidValues(String input, String expected) {
        BigDecimal from = new BigDecimal(input);
        LocalTime result = BigDecimalConversions.toLocalTime(from, converter);
        assertEquals(expected, result.toString(), () -> "Conversion of " + input + " seconds did not match expected LocalTime");
    }

    /**
     * Boundary values – smallest positive nanosecond and one‑nanosecond‑less than max.
     */
    @ParameterizedTest(name = "[{index}] {0} seconds → {1}")
    @MethodSource("boundaryValues")
    void shouldConvertBoundaryValues(String input, String expected) {
        BigDecimal from = new BigDecimal(input);
        LocalTime result = BigDecimalConversions.toLocalTime(from, converter);
        assertEquals(expected, result.toString(), () -> "Boundary conversion of " + input + " seconds failed");
    }

    /**
     * Whole‑second conversions – e.g., exactly one hour, twelve hours.
     */
    @ParameterizedTest(name = "[{index}] {0} seconds → {1}")
    @MethodSource("wholeSecondConversions")
    void shouldConvertWholeSecondValues(String input, String expected) {
        BigDecimal from = new BigDecimal(input);
        LocalTime result = BigDecimalConversions.toLocalTime(from, converter);
        assertEquals(expected, result.toString(), () -> "Whole‑second conversion of " + input + " seconds failed");
    }

    /**
     * Precision truncation – inputs with >9 fractional digits must be truncated to nanoseconds.
     */
    @ParameterizedTest(name = "[{index}] {0} seconds → {1}")
    @MethodSource("precisionTruncation")
    void shouldTruncateToNanoseconds(String input, String expected) {
        BigDecimal from = new BigDecimal(input);
        LocalTime result = BigDecimalConversions.toLocalTime(from, converter);
        assertEquals(expected, result.toString(), () -> "Precision truncation for " + input + " seconds failed");
    }

    /**
     * Invalid inputs – range violations (negative or > max).
     */
    @ParameterizedTest(name = "[{index}] {0} seconds → IllegalArgumentException")
    @MethodSource("rangeViolations")
    void shouldRejectOutOfRangeValues(String input) {
        BigDecimal from = new BigDecimal(input);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toLocalTime(from, converter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399.999999999"));
    }

    /**
     * Invalid inputs – type mismatch (non‑BigDecimal).
     */
    @Test
    void shouldThrowClassCastWhenInputIsNotBigDecimal() {
        Object notABigDecimal = "not a number";
        assertThrows(ClassCastException.class, () -> BigDecimalConversions.toLocalTime(notABigDecimal, converter));
    }

    /**
     * Invalid inputs – null source value.
     */
    @Test
    void shouldThrowNullPointerWhenInputIsNull() {
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toLocalTime(null, converter));
    }

    /**
     * Invalid inputs – overflow when converting to nanoseconds.
     */
    @Test
    void shouldThrowIllegalArgumentWhenNanosecondsOverflowLong() {
        // 9,223,372,037 seconds * 1_000_000_000 exceeds Long.MAX_VALUE
        BigDecimal overflow = new BigDecimal("9223372037");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toLocalTime(overflow, converter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399.999999999"));
    }
}