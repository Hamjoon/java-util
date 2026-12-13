package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toLocalTime_Test {

    @Mock
    Converter // not used by the method but required by signature
    converter;

    @Mock
    Converter // not used by the method but required by the signature
    mockConverter;

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Zero seconds → midnight
        arguments(BigDecimal.ZERO, "00:00", "Zero seconds should convert to midnight (00:00)."), // Whole seconds → 00:00:01
        arguments(BigDecimal.ONE, "00:00:01", "One whole second should convert to 00:00:01."), // One nanosecond (1e‑9 seconds)
        arguments(new BigDecimal("0.000000001"), "00:00:00.000000001", "One nanosecond (1e-9 seconds) should produce 00:00:00.000000001."), // Maximum allowed value
        arguments(new BigDecimal("86399.999999999"), "23:59:59.999999999", "Maximum allowed value (one nanosecond before next day) should convert to 23:59:59.999999999."), // Mid‑day (43200 seconds)
        arguments(new BigDecimal("43200"), "12:00", "Mid‑day (43200 seconds) should convert to 12:00."));
    }

    private static Stream<Arguments> fractionalSecondsProvider() {
        return Stream.of(arguments(new BigDecimal("0.5"), "00:00:00.500000000", "Half a second should be represented as 00:00:00.500000000 (500 000 000 ns)."), arguments(new BigDecimal("0.123456789"), "00:00:00.123456789", "A fractional value with exactly nine decimal places should map directly to nanoseconds without rounding."));
    }

    private static Stream<Arguments> truncationProvider() {
        return Stream.of(// Less than one nanosecond → midnight
        arguments(new BigDecimal("0.0000000005"), "00:00", "Value less than one nanosecond is truncated to zero nanoseconds, yielding midnight."), // More than nine decimal places – extra digits dropped
        arguments(new BigDecimal("0.9999999999"), "00:00:00.999999999", "More than nine decimal places are truncated after conversion; the extra 0.0000000009 s is dropped."));
    }

    private static Stream<Arguments> upperBoundProvider() {
        return Stream.of(arguments(new BigDecimal("86399.999999998"), "23:59:59.999999998", "One nanosecond less than the documented maximum should still be accepted."));
    }

    private static Stream<Arguments> invalidConversionsProvider() {
        return Stream.of(// Negative seconds
        arguments(BigDecimal.valueOf(-0.1), IllegalArgumentException.class, "Negative seconds must cause IllegalArgumentException."), // Exactly one day (86400 seconds) – out of range
        arguments(BigDecimal.valueOf(86400), IllegalArgumentException.class, "Exactly one day (86400 seconds) exceeds the allowed range and should throw IllegalArgumentException."), // Very large number – overflow during multiplication
        arguments(new BigDecimal("1000000000000"), IllegalArgumentException.class, "A very large number of seconds causes overflow when multiplied to nanoseconds, leading to IllegalArgumentException."), // Null input – cast succeeds (null) then NPE on multiply
        arguments(null, NullPointerException.class, "When `from` is null the cast yields null and the subsequent `multiply` call throws a NullPointerException."), // Wrong type – String instead of BigDecimal
        arguments("not a BigDecimal", ClassCastException.class, "Passing an object of type String instead of BigDecimal should cause a ClassCastException during the cast."), // Overflow that exceeds Long.MAX_VALUE, wrapped as IllegalArgumentException
        arguments(new BigDecimal("9223372037"), IllegalArgumentException.class, "A value whose nanosecond representation overflows a long triggers IllegalArgumentException."));
    }

    @Test
    void shouldConvertZeroSecondsToMidnight() {
        BigDecimal seconds = BigDecimal.ZERO;
        LocalTime result = BigDecimalConversions.toLocalTime(seconds, converter);
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    void shouldConvertWholeSecondsCorrectly() {
        // 12 hours = 12 * 3600 = 43200 seconds
        BigDecimal seconds = BigDecimal.valueOf(43200);
        LocalTime result = BigDecimalConversions.toLocalTime(seconds, converter);
        assertEquals(LocalTime.of(12, 0), result);
    }

    @Test
    void shouldConvertFractionalSecondsToNanos() {
        // 1.5 seconds = 1 second + 500,000,000 nanos
        BigDecimal seconds = new BigDecimal("1.5");
        LocalTime result = BigDecimalConversions.toLocalTime(seconds, converter);
        assertEquals(LocalTime.of(0, 0, 1, 500_000_000), result);
    }

    @Test
    void shouldConvertMaximumAllowedValue() {
        // 86 399.999 999 999 seconds = one nanosecond before next day
        BigDecimal seconds = new BigDecimal("86399.999999999");
        LocalTime result = BigDecimalConversions.toLocalTime(seconds, converter);
        assertEquals(LocalTime.of(23, 59, 59, 999_999_999), result);
    }

    @Test
    void shouldThrowWhenNegativeValueProvided() {
        BigDecimal seconds = BigDecimal.valueOf(-1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toLocalTime(seconds, converter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399.999999999"));
    }

    @Test
    void shouldThrowWhenValueExceedsDayLength() {
        // 86 400 seconds = exactly 24 hours, which is out of range for LocalTime
        BigDecimal seconds = BigDecimal.valueOf(86400);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toLocalTime(seconds, converter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399.999999999"));
    }

    /* -------------------------------------------------------------
     *  Valid conversions – expected result is a LocalTime instance.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionsProvider")
    void validConversions(BigDecimal from, String expectedString, String description) {
        LocalTime expected = LocalTime.parse(expectedString);
        LocalTime result = BigDecimalConversions.toLocalTime(from, mockConverter);
        assertEquals(expected, result, "Conversion did not match expected LocalTime");
    }

    /* -------------------------------------------------------------
     *  Fractional seconds conversion – still expected LocalTime.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("fractionalSecondsProvider")
    void fractionalSecondsConversion(BigDecimal from, String expectedString, String description) {
        LocalTime expected = LocalTime.parse(expectedString);
        LocalTime result = BigDecimalConversions.toLocalTime(from, mockConverter);
        assertEquals(expected, result, "Fractional seconds conversion failed");
    }

    /* -------------------------------------------------------------
     *  Truncation of sub‑nanosecond values – results may be zero.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("truncationProvider")
    void truncationOfSubNanosecondValues(BigDecimal from, String expectedString, String description) {
        LocalTime expected = LocalTime.parse(expectedString);
        LocalTime result = BigDecimalConversions.toLocalTime(from, mockConverter);
        assertEquals(expected, result, "Sub‑nanosecond truncation did not behave as expected");
    }

    /* -------------------------------------------------------------
     *  Upper bound just below maximum – still valid.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("upperBoundProvider")
    void upperBoundJustBelowMaximum(BigDecimal from, String expectedString, String description) {
        LocalTime expected = LocalTime.parse(expectedString);
        LocalTime result = BigDecimalConversions.toLocalTime(from, mockConverter);
        assertEquals(expected, result, "Upper‑bound conversion failed");
    }

    /* -------------------------------------------------------------
     *  Non‑null converter argument – method should ignore it.
     * ------------------------------------------------------------- */
    @Test
    void nonNullConverterArgumentIsIgnored() {
        // The converter mock is non‑null; the method does not use it.
        BigDecimal from = BigDecimal.ONE;
        LocalTime result = BigDecimalConversions.toLocalTime(from, mockConverter);
        assertEquals(LocalTime.of(0, 0, 1), result, "Converter argument should be ignored and not affect the result");
    }

    /* -------------------------------------------------------------
     *  Exponential notation handling – BigDecimal created with exponent.
     * ------------------------------------------------------------- */
    @Test
    void exponentialNotationHandling() {
        // 1000 seconds
        BigDecimal from = new BigDecimal("1E3");
        LocalTime result = BigDecimalConversions.toLocalTime(from, mockConverter);
        assertEquals(LocalTime.of(0, 16, 40), result, "Exponential notation (1E3) should convert to 00:16:40");
    }

    /* -------------------------------------------------------------
     *  Invalid conversions – expecting various exceptions.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidConversionsProvider")
    void invalidConversions(Object from, Class<? extends Throwable> expectedException, String description) {
        // The converter argument is irrelevant for exception cases; we pass null when appropriate.
        assertThrows(expectedException, () -> BigDecimalConversions.toLocalTime(from, null), description);
    }
}
