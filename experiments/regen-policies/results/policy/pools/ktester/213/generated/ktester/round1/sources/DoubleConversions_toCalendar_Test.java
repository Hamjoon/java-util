package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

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
        return Stream.of(// Standard positive whole‑second value
        arguments(1609459200.0, UTC, 1609459200_000L, "Standard positive whole‑second value (2021‑01‑01T00:00:00Z)"), // Zero seconds (epoch start)
        arguments(0.0, UTC, 0L, "Zero seconds should map to the Unix epoch start"), // Negative one day
        arguments(-86400.0, UTC, -86_400_000L, "Negative seconds – one day before the epoch"), // Fractional seconds (1.5 → 1500 ms)
        arguments(1.5, UTC, 1_500L, "Fractional seconds – 1.5s becomes 1500ms"), // Very large double – overflows to Long.MAX_VALUE
        arguments(1e+20, UTC, Long.MAX_VALUE, "Very large double value exceeds Long.MAX_VALUE, should cap at Long.MAX_VALUE"), // NaN – casting yields 0
        arguments(Double.NaN, UTC, 0L, "NaN input – casting to long yields 0"), // Positive infinity – caps at Long.MAX_VALUE
        arguments(Double.POSITIVE_INFINITY, UTC, Long.MAX_VALUE, "Positive infinity – caps at Long.MAX_VALUE"), // Negative infinity – caps at Long.MIN_VALUE
        arguments(Double.NEGATIVE_INFINITY, UTC, Long.MIN_VALUE, "Negative infinity – caps at Long.MIN_VALUE"), // Time‑zone GMT+02:00
        arguments(3600.0, TimeZone.getTimeZone("GMT+02:00"), 3_600_000L, "Uses GMT+02:00 time‑zone, epoch millis stay correct"), // One millisecond (0.001s)
        arguments(0.001, UTC, 1L, "One millisecond should be preserved"), // Half‑millisecond (0.0005s) – truncates to 0
        arguments(0.0005, UTC, 0L, "Half‑millisecond truncates to 0"), // Typical fractional value
        arguments(12345.6789, UTC, 12_345_678L, "Typical fractional value, fractional part truncated after *1000"), // GMT‑05:00 zone with zero seconds
        arguments(0.0, TimeZone.getTimeZone("GMT-05:00"), 0L, "Zero seconds with GMT‑05:00 zone"), // One full day after epoch
        arguments(86400.0, UTC, 86_400_000L, "One full day after epoch"), // Negative fractional seconds
        arguments(-0.5, UTC, -500L, "Negative fractional seconds – 0.5s before epoch"), // Just below Long.MAX_VALUE overflow threshold
        arguments(9223372036854.775, UTC, Long.MAX_VALUE - 1_000L, "Double just below overflow – results in Long.MAX_VALUE‑1000"), // Just above overflow threshold
        arguments(9223372036854.777, UTC, Long.MAX_VALUE, "Double just above overflow – caps at Long.MAX_VALUE"));
    }

    @Test
    void toCalendar_withPositiveDoubleSeconds_returnsCorrectCalendar() {
        // GIVEN
        // corresponds to 2021‑06‑01T12:00:00.123Z
        double seconds = 1622548800.123;
        long expectedMillis = (long) (seconds * 1000L);
        // WHEN
        Calendar result = DoubleConversions.toCalendar(seconds, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(UTC, result.getTimeZone(), "Calendar should use the UTC time zone from ConverterOptions");
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar time in milliseconds should match seconds * 1000 (truncated)");
    }

    @Test
    void toCalendar_withZeroSeconds_returnsEpochStart() {
        // GIVEN
        double seconds = 0.0;
        long expectedMillis = 0L;
        // WHEN
        Calendar result = DoubleConversions.toCalendar(seconds, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(UTC, result.getTimeZone());
        assertEquals(expectedMillis, result.getTimeInMillis(), "Zero seconds should produce epoch start (0 ms).");
    }

    @Test
    void toCalendar_withNegativeSeconds_returnsCorrectNegativeEpoch() {
        // GIVEN
        // negative epoch time
        double seconds = -12345.678;
        long expectedMillis = (long) (seconds * 1000L);
        // WHEN
        Calendar result = DoubleConversions.toCalendar(seconds, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(UTC, result.getTimeZone());
        assertEquals(expectedMillis, result.getTimeInMillis(), "Negative seconds should be correctly converted to negative epoch milliseconds.");
    }

    @Test
    void toCalendar_usesConverterProvidedTimeZone() {
        // GIVEN
        TimeZone pacific = TimeZone.getTimeZone("America/Los_Angeles");
        when(mockOptions.getTimeZone()).thenReturn(pacific);
        // 1 second after epoch
        double seconds = 1.0;
        // WHEN
        Calendar result = DoubleConversions.toCalendar(seconds, mockConverter);
        // THEN
        assertEquals(pacific, result.getTimeZone(), "Calendar must be created with the TimeZone supplied by ConverterOptions.");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validConversionsProvider")
    void toCalendar_validConversions(double from, TimeZone tz, long expectedMillis, String description) {
        // Configure the mock to return the requested time‑zone.
        when(mockOptions.getTimeZone()).thenReturn(tz);
        Calendar cal = DoubleConversions.toCalendar(from, mockConverter);
        assertNotNull(cal, "Calendar should never be null");
        assertEquals(tz, cal.getTimeZone(), "Calendar must use the TimeZone supplied by the ConverterOptions");
        assertEquals(expectedMillis, cal.getTimeInMillis(), "Incorrect epoch milliseconds for input: " + from);
    }

    @Test
    void toCalendar_nullTimeZoneFallsBackToSystemDefault() {
        // Configure the mock Options to return null for the TimeZone.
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
        // Converter itself is non‑null but its getOptions() returns null.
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
