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

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toLocalTime_Test {

    /**
     * The Converter is not used by the method under test, but a mock is supplied to satisfy the signature.
     */
    @Mock
    private Converter converter;

    /**
     * Successful conversion test data.
     */
    static Stream<Arguments> successCases() {
        return Stream.of(// Zero seconds → start of day.
        Arguments.of(new BigDecimal("0"), LocalTime.MIDNIGHT, "Zero seconds should be converted to MIDNIGHT"), // Fractional seconds (1.5) → 00:00:01.500000000.
        Arguments.of(new BigDecimal("1.5"), LocalTime.of(0, 0, 1, 500_000_000), "1.5 seconds should produce 00:00:01.500000000"), // Maximum allowed value (one nanosecond before next day).
        Arguments.of(new BigDecimal("86399.999999999"), LocalTime.MAX, "Maximum valid value should map to 23:59:59.999999999"), // Typical value with many fractional digits.
        Arguments.of(new BigDecimal("12345.678901234"), LocalTime.of(3, 25, 45, 678_901_234), "Typical value with many fractional digits should be 03:25:45.678901234"), // One nanosecond expressed as scientific notation.
        Arguments.of(new BigDecimal("1E-9"), LocalTime.of(0, 0, 0, 1), "1E-9 seconds (one nanosecond) should be the earliest non‑zero time"), // Value smaller than one nanosecond truncates to zero.
        Arguments.of(new BigDecimal("0.0000000009"), LocalTime.MIDNIGHT, "Sub‑nanosecond value should be truncated to MIDNIGHT"), // Negative zero is numerically zero and therefore valid.
        Arguments.of(new BigDecimal("-0"), LocalTime.MIDNIGHT, "Negative zero should be accepted as MIDNIGHT"), // Exactly nine decimal places.
        Arguments.of(new BigDecimal("0.123456789"), LocalTime.of(0, 0, 0, 123_456_789), "Exact nine‑digit fractional part should map to 123,456,789 nanos"), // Whole‑second value without fractional part.
        Arguments.of(new BigDecimal("12345"), LocalTime.of(3, 25, 45, 0), "Integer seconds should be converted with zero nanoseconds"));
    }

    /**
     * Exception‑throwing test data.
     */
    static Stream<Arguments> exceptionCases() {
        return Stream.of(// Exactly 24 hours – out of range.
        Arguments.of(new BigDecimal("86400"), IllegalArgumentException.class, "Exactly one day (86400 seconds) exceeds the allowed range"), // Negative value – out of range.
        Arguments.of(new BigDecimal("-0.000001"), IllegalArgumentException.class, "Negative seconds must trigger IllegalArgumentException"), // Huge number causing nanoseconds overflow (> Long.MAX_VALUE).
        Arguments.of(new BigDecimal("1000000000000"), IllegalArgumentException.class, "Very large seconds cause overflow and must be wrapped in IllegalArgumentException"), // Slightly beyond the maximum (one tenth of a nanosecond too much).
        Arguments.of(new BigDecimal("86399.9999999999"), IllegalArgumentException.class, "Value just beyond the max should throw IllegalArgumentException"), // Null source value.
        Arguments.of(null, NullPointerException.class, "Null source should result in NullPointerException"), // Wrong type: String.
        Arguments.of("123", ClassCastException.class, "String instead of BigDecimal should cause ClassCastException"), // Wrong type: Integer.
        Arguments.of(Integer.valueOf(42), ClassCastException.class, "Integer instead of BigDecimal should cause ClassCastException"), // Wrong type: Date.
        Arguments.of(new java.util.Date(), ClassCastException.class, "Date instead of BigDecimal should cause ClassCastException"));
    }

    @Test
    void toLocalTime_zeroSeconds_returnsMidnight() {
        // given
        BigDecimal seconds = BigDecimal.ZERO;
        // when
        LocalTime result = BigDecimalConversions.toLocalTime(seconds, converter);
        // then
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    void toLocalTime_fractionalSeconds_returnsCorrectTime() {
        // given: 1.5 seconds = 1 second + 500,000,000 nanos
        BigDecimal seconds = new BigDecimal("1.5");
        // when
        LocalTime result = BigDecimalConversions.toLocalTime(seconds, converter);
        // then
        // 1.5 * 1_000_000_000
        long expectedNanos = 1_500_000_000L;
        assertEquals(LocalTime.ofNanoOfDay(expectedNanos), result);
    }

    @Test
    void toLocalTime_maximumValidValue_returnsLocalTimeMax() {
        // given: 86 399.999 999 999 seconds (the last nanosecond of the day)
        BigDecimal seconds = new BigDecimal("86399.999999999");
        // when
        LocalTime result = BigDecimalConversions.toLocalTime(seconds, converter);
        // then
        assertEquals(LocalTime.MAX, result);
    }

    @Test
    void toLocalTime_negativeValue_throwsIllegalArgumentException() {
        // given
        BigDecimal seconds = new BigDecimal("-0.1");
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toLocalTime(seconds, converter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399.999999999"));
    }

    @Test
    void toLocalTime_valueExceedingDay_throwsIllegalArgumentException() {
        // given: exactly 24 hours, which is out of the valid range
        BigDecimal seconds = new BigDecimal("86400");
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toLocalTime(seconds, converter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399.999999999"));
    }

    /**
     * Parameterized test that verifies correct {@link LocalTime} values are produced
     * for a variety of valid {@link BigDecimal} inputs.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("successCases")
    void toLocalTime_success(Object from, LocalTime expected, String description) {
        // when
        LocalTime result = BigDecimalConversions.toLocalTime(from, converter);
        // then
        assertEquals(expected, result, description);
    }

    /**
     * Parameterized test that checks the method throws the expected exception
     * for invalid inputs (out‑of‑range values, {@code null}, or wrong types).
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("exceptionCases")
    void toLocalTime_exceptions(Object from, Class<? extends Throwable> expectedException, String description) {
        // when / then
        Throwable thrown = assertThrows(expectedException, () -> BigDecimalConversions.toLocalTime(from, converter), description);
        // For IllegalArgumentException we also verify that the message mentions the valid range.
        if (expectedException == IllegalArgumentException.class) {
            assertTrue(thrown.getMessage().contains("must be >= 0 && <= 86399.999999999"), "Exception message should contain the valid range description");
        }
    }
}
