package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toCalendar_Test {

    @Mock
    private Converter // mocked Converter
    converter;

    @Mock
    private ConverterOptions // mocked ConverterOptions
    options;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy so that converter.getOptions().getTimeZone()
        // returns a known TimeZone (UTC in this case).
        when(converter.getOptions()).thenReturn(options);
        when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// zero seconds
        Arguments.of(new BigDecimal("0"), 0L, "Converts zero seconds to the epoch start (0 ms)."), // fractional seconds
        Arguments.of(new BigDecimal("1.5"), 1500L, "Converts a fractional number of seconds (1.5 s) to 1500 ms."), // negative seconds
        Arguments.of(new BigDecimal("-2"), -2000L, "Converts a negative number of seconds to a negative epoch offset."), // large decimal with fraction
        Arguments.of(new BigDecimal("123456789.123"), 123456789123L, "Converts a large decimal value (including fraction) to milliseconds."), // sub‑millisecond (0.001 s → 1 ms after truncation)
        Arguments.of(new BigDecimal("0.001"), 1L, "Converts a sub‑millisecond value (0.001 s) which should round down to 1 ms after multiplication."), // scientific notation positive
        Arguments.of(new BigDecimal("1E3"), 1_000_000L, "Scientific notation representing 1 000 seconds → 1 000 000 ms."), // scientific notation negative
        Arguments.of(new BigDecimal("-2.5E2"), -250_000L, "Negative exponent notation: -250 seconds → -250 000 ms."), // fractional rounding edge: just below 1 ms
        Arguments.of(new BigDecimal("0.0009"), 0L, "Sub‑millisecond value that yields 0.9 ms → truncated to 0 ms."), // fractional rounding edge: just below 1 s
        Arguments.of(new BigDecimal("0.999"), 999L, "Value just below 1 s; after multiplication the result is 999 ms."), // negative sub‑millisecond
        Arguments.of(new BigDecimal("-0.001"), -1L, "Negative sub‑millisecond value → -1 ms after truncation."));
    }

    private static Stream<Arguments> timeZoneProvider() {
        return Stream.of(// GMT+02:00
        Arguments.of(new BigDecimal("10"), TimeZone.getTimeZone("GMT+02:00"), 10_000L, "Ensures the Calendar is created with GMT+02:00 while epoch ms stay unchanged."), // GMT-05:00
        Arguments.of(new BigDecimal("5"), TimeZone.getTimeZone("GMT-05:00"), 5_000L, "Verify that a GMT‑5 time‑zone creates a Calendar with that zone while preserving epoch ms."), // null time‑zone → default JVM zone
        Arguments.of(BigDecimal.ZERO, null, 0L, "When the converter returns a null TimeZone, Calendar.getInstance(null) falls back to the JVM default time‑zone."));
    }

    @Test
    void toCalendar_positiveWholeSeconds() {
        // given
        // 42 seconds
        BigDecimal seconds = new BigDecimal("42");
        // when
        Calendar result = BigDecimalConversions.toCalendar(seconds, converter);
        // then
        long expectedMillis = seconds.multiply(BigDecimal.valueOf(1000)).longValue();
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar should contain the correct millisecond value");
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone(), "Calendar should use the TimeZone supplied by ConverterOptions");
    }

    @Test
    void toCalendar_fractionalSeconds() {
        // given
        // 1.999 seconds
        BigDecimal seconds = new BigDecimal("1.999");
        // when
        Calendar result = BigDecimalConversions.toCalendar(seconds, converter);
        // then
        // truncates fraction of ms
        long expectedMillis = seconds.multiply(BigDecimal.valueOf(1000)).longValue();
        assertEquals(expectedMillis, result.getTimeInMillis(), "Fractional seconds should be converted to milliseconds and truncated to long");
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone(), "Calendar should use the TimeZone supplied by ConverterOptions");
    }

    @Test
    void toCalendar_negativeSeconds() {
        // given
        // -5.5 seconds
        BigDecimal seconds = new BigDecimal("-5.5");
        // when
        Calendar result = BigDecimalConversions.toCalendar(seconds, converter);
        // then
        long expectedMillis = seconds.multiply(BigDecimal.valueOf(1000)).longValue();
        assertEquals(expectedMillis, result.getTimeInMillis(), "Negative seconds should be correctly converted to a negative millisecond epoch");
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone(), "Calendar should use the TimeZone supplied by ConverterOptions");
    }

    @Test
    void toCalendar_zeroSeconds() {
        // given
        BigDecimal seconds = BigDecimal.ZERO;
        // when
        Calendar result = BigDecimalConversions.toCalendar(seconds, converter);
        // then
        assertEquals(0L, result.getTimeInMillis(), "Zero seconds must result in epoch time 0 milliseconds");
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone(), "Calendar should use the TimeZone supplied by ConverterOptions");
    }

    /* -------------------------------------------------------------
     *  Normal conversion scenarios (including fractional, large,
     *  scientific notation and sub‑millisecond values)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("normalConversionProvider")
    void toCalendar_normalConversions(BigDecimal input, long expectedMillis, String description) {
        // when
        Calendar result = BigDecimalConversions.toCalendar(input, converter);
        // then
        assertEquals(expectedMillis, result.getTimeInMillis(), "Milliseconds value does not match expected");
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone(), "Time‑zone should be UTC as supplied by the mocked ConverterOptions");
    }

    /* -------------------------------------------------------------
     *  Time‑zone handling scenarios
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("timeZoneProvider")
    void toCalendar_timeZoneHandling(BigDecimal input, TimeZone tz, long expectedMillis, String description) {
        // re‑configure the mock hierarchy for this test
        when(converter.getOptions()).thenReturn(options);
        when(options.getTimeZone()).thenReturn(tz);
        // when
        Calendar result = BigDecimalConversions.toCalendar(input, converter);
        // then
        assertEquals(expectedMillis, result.getTimeInMillis(), "Milliseconds value should be unaffected by the time‑zone");
        assertEquals(tz, result.getTimeZone(), "Calendar must be created with the supplied time‑zone");
    }

    @Test
    void toCalendar_nullTimeZoneFallsBackToDefault() {
        // given: a converter that returns null for the time‑zone
        when(converter.getOptions()).thenReturn(options);
        when(options.getTimeZone()).thenReturn(null);
        TimeZone defaultTZ = TimeZone.getDefault();
        // when
        Calendar result = BigDecimalConversions.toCalendar(BigDecimal.ZERO, converter);
        // then
        assertEquals(0L, result.getTimeInMillis(), "Zero seconds must result in epoch time 0 ms");
        assertEquals(defaultTZ, result.getTimeZone(), "Calendar should fall back to the JVM default time‑zone when null is supplied");
    }

    /* -------------------------------------------------------------
     *  Overflow / underflow handling
     * ------------------------------------------------------------- */
    @Test
    void toCalendar_overflowCappedToLongMax() {
        // given: a value that overflows Long.MAX_VALUE after multiplication
        // seconds
        BigDecimal overflow = new BigDecimal(Long.MAX_VALUE).add(BigDecimal.ONE);
        // when
        Calendar result = BigDecimalConversions.toCalendar(overflow, converter);
        // then
        assertEquals(Long.MAX_VALUE, result.getTimeInMillis(), "Overflow should be capped to Long.MAX_VALUE");
    }

    @Test
    void toCalendar_underflowCappedToLongMin() {
        // given: a value that underflows Long.MIN_VALUE after multiplication
        // seconds
        BigDecimal underflow = new BigDecimal(Long.MIN_VALUE).subtract(BigDecimal.ONE);
        // when
        Calendar result = BigDecimalConversions.toCalendar(underflow, converter);
        // then
        assertEquals(Long.MIN_VALUE, result.getTimeInMillis(), "Underflow should be capped to Long.MIN_VALUE");
    }

    /* -------------------------------------------------------------
     *  Error handling – invalid arguments and nulls
     * ------------------------------------------------------------- */
    @Test
    void toCalendar_nullFromThrowsNPE() {
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toCalendar(null, converter), "Passing a null `from` argument should result in NPE");
    }

    @Test
    void toCalendar_nonBigDecimalFromThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> BigDecimalConversions.toCalendar("not a BigDecimal", converter), "Passing an object that is not a BigDecimal should trigger a ClassCastException");
    }

    @Test
    void toCalendar_nullConverterThrowsNPE() {
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toCalendar(new BigDecimal("10"), null), "Passing a null `converter` should cause NPE when the method attempts to call `converter.getOptions()`");
    }

    @Test
    void toCalendar_converterOptionsNullThrowsNPE() {
        // given: converter.getOptions() returns null
        when(converter.getOptions()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toCalendar(new BigDecimal("5"), converter), "`converter.getOptions()` returns null; subsequent call to `.getTimeZone()` triggers NPE");
    }

    @Test
    void toCalendar_converterOptionsTimeZoneThrowsRuntimeException() {
        // given: options.getTimeZone() throws a RuntimeException
        when(converter.getOptions()).thenReturn(options);
        when(options.getTimeZone()).thenThrow(new RuntimeException("boom"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> BigDecimalConversions.toCalendar(new BigDecimal("1"), converter), "Exception from options.getTimeZone() should propagate");
        assertEquals("boom", ex.getMessage());
    }
}
