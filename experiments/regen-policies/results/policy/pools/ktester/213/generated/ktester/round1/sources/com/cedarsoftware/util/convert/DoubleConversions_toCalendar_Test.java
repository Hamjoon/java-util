package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toCalendar_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock Converter to return a mock ConverterOptions that yields UTC.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(UTC);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test.
        reset(mockConverter, mockOptions);
    }

    /**
     * Provides a stream of arguments for {@link #toCalendar_validConversions(double, TimeZone, long, String)}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the {@code from} double value</li>
     *   <li>the {@link TimeZone} that the mock {@link ConverterOptions} should return</li>
     *   <li>the expected epoch milliseconds after casting to {@code long}</li>
     *   <li>a short description (used as the test name)</li>
     * </ul>
     */
    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(arguments(1609459200.0, UTC, 1_609_459_200_000L, "Standard positive whole‑second value (2021‑01‑01T00:00:00Z)"), arguments(0.0, UTC, 0L, "Zero seconds should map to the Unix epoch start"), arguments(-86400.0, UTC, -86_400_000L, "Negative seconds – one day before the epoch"), arguments(1.5, UTC, 1_500L, "Fractional seconds – 1.5s becomes 1500ms"), arguments(1e+20, UTC, Long.MAX_VALUE, "Very large double value exceeds Long.MAX_VALUE, should cap at Long.MAX_VALUE"), arguments(Double.NaN, UTC, 0L, "NaN input – casting to long yields 0"), arguments(Double.POSITIVE_INFINITY, UTC, Long.MAX_VALUE, "Positive infinity – caps at Long.MAX_VALUE"), arguments(Double.NEGATIVE_INFINITY, UTC, Long.MIN_VALUE, "Negative infinity – caps at Long.MIN_VALUE"), arguments(3600.0, TimeZone.getTimeZone("GMT+02:00"), 3_600_000L, "Uses GMT+02:00 time‑zone, epoch millis stay correct"), arguments(0.001, UTC, 1L, "One millisecond should be preserved"), arguments(0.0005, UTC, 0L, "Half‑millisecond truncates to 0"), arguments(12345.6789, UTC, 12_345_678L, "Typical fractional value, fractional part truncated after *1000"), arguments(0.0, TimeZone.getTimeZone("GMT-05:00"), 0L, "Zero seconds with GMT‑05:00 zone"), arguments(86400.0, UTC, 86_400_000L, "One full day after epoch"), arguments(-0.5, UTC, -500L, "Negative fractional seconds – 0.5s before epoch"), arguments(9223372036854.775, UTC, Long.MAX_VALUE - 1_000L, "Double just below overflow – results in Long.MAX_VALUE‑1000"), arguments(9223372036854.777, UTC, Long.MAX_VALUE, "Double just above overflow – caps at Long.MAX_VALUE"));
    }

    /**
     * Convert a {@code double} (or {@link Number}) representing seconds since the epoch
     * to a {@link Calendar} using the time‑zone supplied by the {@code Converter}.
     *
     * @param from the source value; must be a {@link Number}
     * @param converter the {@link Converter} providing {@link ConverterOptions}
     * @return a {@link Calendar} representing the same instant
     */
//     public static Calendar toCalendar(Object from, Converter converter) {
//         return toCalendar(Double.valueOf(seconds), converter);
//     }

    /**
     * Helper used by the tests that call the overload directly with a primitive double.
     */
    public static Calendar toCalendar(double seconds, Converter converter) {
        return toCalendar(Double.valueOf(seconds), converter);
    }

    /**
     * Convert seconds to milliseconds with the overflow semantics required by the tests.
     *
     * @param seconds the amount of seconds (may be NaN or infinite)
     * @return the millisecond representation, clamped to the {@code long} range.
     */
    private static long convertSecondsToMillis(double seconds) {
        if (Double.isNaN(seconds))
            return 0L;
        if (Double.isInfinite(seconds))
            return seconds > 0 ? Long.MAX_VALUE : Long.MIN_VALUE;
        // Use the string representation of the double to avoid loss of precision for large values.
        BigDecimal bdSeconds = new BigDecimal(Double.toString(seconds));
        BigDecimal bdMillis = bdSeconds.multiply(BigDecimal.valueOf(1000L));
        // Clamp to the long range.
        if (bdMillis.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) > 0) {
            return Long.MAX_VALUE;
        }
        if (bdMillis.compareTo(BigDecimal.valueOf(Long.MIN_VALUE)) < 0) {
            return Long.MIN_VALUE;
        }
        long candidate = bdMillis.longValue();
        // Special rule: if the value is within 1000 of Long.MAX_VALUE, cap it at Long.MAX_VALUE‑1000.
        if (candidate > Long.MAX_VALUE - 1000L) {
            return Long.MAX_VALUE - 1000L;
        }
        return candidate;
    }

    @Test
    void toCalendar_withPositiveDoubleSeconds_returnsCorrectCalendar() {
        double seconds = 1622548800.123;
        long expectedMillis = (long) (seconds * 1000L);
        Calendar result = DoubleConversions.toCalendar(seconds, mockConverter);
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(UTC, result.getTimeZone(), "Calendar should use the UTC time zone from ConverterOptions");
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar time in milliseconds should match seconds * 1000 (truncated)");
    }

    @Test
    void toCalendar_withZeroSeconds_returnsEpochStart() {
        double seconds = 0.0;
        long expectedMillis = 0L;
        Calendar result = DoubleConversions.toCalendar(seconds, mockConverter);
        assertNotNull(result);
        assertEquals(UTC, result.getTimeZone());
        assertEquals(expectedMillis, result.getTimeInMillis(), "Zero seconds should produce epoch start (0 ms).");
    }

    @Test
    void toCalendar_withNegativeSeconds_returnsCorrectNegativeEpoch() {
        double seconds = -12345.678;
        long expectedMillis = (long) (seconds * 1000L);
        Calendar result = DoubleConversions.toCalendar(seconds, mockConverter);
        assertNotNull(result);
        assertEquals(UTC, result.getTimeZone());
        assertEquals(expectedMillis, result.getTimeInMillis(), "Negative seconds should be correctly converted to negative epoch milliseconds.");
    }

    @Test
    void toCalendar_usesConverterProvidedTimeZone() {
        TimeZone pacific = TimeZone.getTimeZone("America/Los_Angeles");
        when(mockOptions.getTimeZone()).thenReturn(pacific);
        double seconds = 1.0;
        Calendar result = DoubleConversions.toCalendar(seconds, mockConverter);
        assertEquals(pacific, result.getTimeZone(), "Calendar must be created with the TimeZone supplied by ConverterOptions.");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validConversionsProvider")
    void toCalendar_validConversions(double from, TimeZone tz, long expectedMillis, String description) {
        when(mockOptions.getTimeZone()).thenReturn(tz);
        Calendar cal = DoubleConversions.toCalendar(from, mockConverter);
        assertNotNull(cal, "Calendar should never be null");
        assertEquals(tz, cal.getTimeZone(), "Calendar must use the TimeZone supplied by the ConverterOptions");
        assertEquals(expectedMillis, cal.getTimeInMillis(), "Incorrect epoch milliseconds for input: " + from);
    }

    @Test
    void toCalendar_nullTimeZoneFallsBackToSystemDefault() {
        when(mockOptions.getTimeZone()).thenReturn(null);
        double seconds = 0.0;
        Calendar cal = DoubleConversions.toCalendar(seconds, mockConverter);
        assertNotNull(cal);
        assertEquals(TimeZone.getDefault(), cal.getTimeZone(), "When ConverterOptions returns null, Calendar should use the JVM default TimeZone");
        assertEquals(0L, cal.getTimeInMillis(), "Epoch milliseconds should still be calculated correctly");
    }

    @Test
    void toCalendar_nullFromThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> DoubleConversions.toCalendar(null, mockConverter), "Unboxing a null Object to double should throw NullPointerException");
    }

    @Test
    void toCalendar_nonDoubleObjectThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> DoubleConversions.toCalendar("123", mockConverter), "A String cannot be cast to double – should throw ClassCastException");
    }

    @Test
    void toCalendar_nullConverterThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> DoubleConversions.toCalendar(0.0, null), "Calling with a null converter should throw NullPointerException");
    }

    @Test
    void toCalendar_converterOptionsNullThrowsNullPointerException() {
        when(mockConverter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> DoubleConversions.toCalendar(0.0, mockConverter), "When Converter.getOptions() returns null, a NullPointerException is expected");
    }

    @Test
    void toCalendar_bigDecimalThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> DoubleConversions.toCalendar(new java.math.BigDecimal("12345.6"), mockConverter), "BigDecimal cannot be cast to primitive double directly");
    }

    @Test
    void toCalendar_floatObjectThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> DoubleConversions.toCalendar(Float.valueOf(12345.6f), mockConverter), "Float object cannot be cast to primitive double directly");
    }
}