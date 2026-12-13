package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DateTimeException;
import java.util.Objects;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toInstant_Test {

    /**
     * The Converter instance required by the method under test.
     */
    @Mock
    private Converter // not used by the implementation, but required by the signature
    converter;

    /**
     * Provider for successful conversions.
     */
    private static Stream<Arguments> successProvider() {
        return Stream.of(// Valid conversions – whole‑second value
        Arguments.of(new BigDecimal("1622548800"), "2021-06-01T12:00:00Z", "Whole‑second value – the fractional part is zero, so the resulting Instant has 0 nanos."), // Positive value with exactly 9 fractional digits
        Arguments.of(new BigDecimal("1622548800.123456789"), "2021-06-01T12:00:00.123456789Z", "Positive value with exactly 9 fractional digits – nanos are calculated as 123 456 789."), // Positive value with more than 9 fractional digits – extra digits are truncated
        Arguments.of(new BigDecimal("1622548800.123456789123"), "2021-06-01T12:00:00.123456789Z", "Positive value with more than 9 fractional digits – extra digits are truncated."), // Negative value with a fractional part – normalisation
        Arguments.of(new BigDecimal("-10.5"), "1969-12-31T23:59:49.500Z", "Negative value with a fractional part – Instant normalises the negative nanos."), // Zero seconds – epoch instant
        Arguments.of(new BigDecimal("0"), "1970-01-01T00:00:00Z", "Zero seconds – should produce the epoch Instant."), // Positive value with a single fractional digit
        Arguments.of(new BigDecimal("5.5"), "1970-01-01T00:00:05.500Z", "Positive value with a single fractional digit; verifies correct scaling of 0.5 seconds to 500 000 000 nanos."), // Negative whole‑second value
        Arguments.of(new BigDecimal("-1"), "1969-12-31T23:59:59Z", "Negative whole‑second value; ensures the sign is handled correctly without any nanos."), // Negative value with exactly one nanosecond
        Arguments.of(new BigDecimal("-0.000000001"), "1969-12-31T23:59:59.999999999Z", "Negative value with a fractional part of exactly one nanosecond; tests Instant normalisation of negative nanos."), // Maximum positive fractional part (9 digits)
        Arguments.of(new BigDecimal("0.999999999"), "1970-01-01T00:00:00.999999999Z", "Maximum positive fractional part (9 digits) without overflow; confirms nanos are set to 999 999 999."), // Negative value just shy of a full second
        Arguments.of(new BigDecimal("-0.999999999"), "1969-12-31T23:59:59.000000001Z", "Negative value with a fractional part just shy of a full second; checks that the result is -1 second + 1 nanosecond."), // Value with trailing zeros in the fractional part
        Arguments.of(new BigDecimal("123.4500"), "1970-01-01T00:02:03.450Z", "Value with trailing zeros in the fractional part; validates that trailing zeros are ignored and nanos are correctly calculated."), // Scientific‑notation input
        Arguments.of(new BigDecimal("1.23E3"), "1970-01-01T00:20:30Z", "Scientific‑notation input; confirms that BigDecimal parsing works and the conversion yields the proper instant."));
    }

    /**
     * Provider for inputs that should cause {@link DateTimeException}.
     */
    private static Stream<Arguments> dateTimeExceptionProvider() {
        return Stream.of(Arguments.of(new BigDecimal("9223372036854775807"), "Very large positive seconds exceed the range supported by java.time.Instant, causing a DateTimeException."), Arguments.of(new BigDecimal("-9223372036854775808"), "Very large negative seconds (Long.MIN_VALUE) exceed Instant range, causing a DateTimeException."), Arguments.of(new BigDecimal("31556889864403199.5"), "Seconds value just above Instant.MAX – should throw DateTimeException."), Arguments.of(new BigDecimal("-31556889864403199.5"), "Seconds value just below Instant.MIN – should throw DateTimeException."));
    }

    /**
     * Provider for inputs that are not {@link BigDecimal} and should cause {@link ClassCastException}.
     */
    private static Stream<Arguments> classCastExceptionProvider() {
        return Stream.of(Arguments.of("12345", "The method casts the input to BigDecimal; a String causes a ClassCastException."), Arguments.of(12345, "Input is an Integer, not a BigDecimal; the explicit cast triggers a ClassCastException."), Arguments.of(new Object(), "Input is a generic Object; casting to BigDecimal fails with ClassCastException."));
    }

    @Test
    void toInstant_withWholeSeconds_returnsCorrectInstant() {
        // GIVEN
        // 12 345 seconds, no fractional part
        BigDecimal from = new BigDecimal("12345");
        // WHEN
        Instant result = BigDecimalConversions.toInstant(from, converter);
        // THEN
        Instant expected = Instant.ofEpochSecond(12_345L, 0L);
        assertEquals(expected, result, "Instant should represent the exact whole‑second value");
    }

    @Test
    void toInstant_withFractionalSeconds_returnsCorrectInstant() {
        // GIVEN
        // 12 345.6789 seconds → 12 345 seconds + 0.6789 s
        // 0.6789 s = 678 900 000 ns
        BigDecimal from = new BigDecimal("12345.6789");
        // WHEN
        Instant result = BigDecimalConversions.toInstant(from, converter);
        // THEN
        Instant expected = Instant.ofEpochSecond(12_345L, 678_900_000L);
        assertEquals(expected, result, "Instant should correctly combine seconds and nanos");
    }

    @Test
    void toInstant_withNegativeFractionalSeconds_returnsCorrectInstant() {
        // GIVEN
        // -12 345.5 seconds → -12 345 seconds and -0.5 s
        // -0.5 s = -500 000 000 ns (Instant normalises this automatically)
        BigDecimal from = new BigDecimal("-12345.5");
        // WHEN
        Instant result = BigDecimalConversions.toInstant(from, converter);
        // THEN
        // Instant.ofEpochSecond will normalise the negative nanos, yielding
        // epochSecond = -12_346 and nano = 500_000_000
        Instant expected = Instant.ofEpochSecond(-12_346L, 500_000_000L);
        assertEquals(expected, result, "Instant should correctly handle negative fractional seconds");
    }

    @Test
    void toInstant_withNull_throwsNullPointerException() {
        // GIVEN
        BigDecimal from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toInstant(from, converter), "Passing null should result in a NullPointerException due to the cast");
    }

    /* -------------------------------------------------------------
     *  Successful conversions – the method should return the expected Instant.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("successProvider")
    void toInstant_returnsExpectedInstant(BigDecimal from, String expectedIso, String description) {
        // WHEN
        Instant result = BigDecimalConversions.toInstant(from, converter);
        // THEN
        Instant expected = Instant.parse(expectedIso);
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Conversions that exceed the Instant range – expect DateTimeException.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("dateTimeExceptionProvider")
    void toInstant_throwsDateTimeException(BigDecimal from, String description) {
        assertThrows(DateTimeException.class, () -> BigDecimalConversions.toInstant(from, converter), description);
    }

    /* -------------------------------------------------------------
     *  Invalid input types – expect ClassCastException.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("classCastExceptionProvider")
    void toInstant_throwsClassCastException(Object from, String description) {
        assertThrows(ClassCastException.class, () -> BigDecimalConversions.toInstant(from, converter), description);
    }
}
