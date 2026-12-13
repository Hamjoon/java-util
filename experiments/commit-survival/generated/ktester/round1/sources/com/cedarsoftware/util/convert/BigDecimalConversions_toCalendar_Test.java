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
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Answers;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toCalendar_Test {

    // allows chaining: converter.getOptions().getTimeZone()
    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private Converter converter;

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    /**
     * Helper holder for parameterised test data
     */
    private static class CalendarTestCase {

        final String description;

        final BigDecimal from;

        // null means the mock returns null (fallback to JVM default)
        final TimeZone tz;

        // null when an exception is expected
        final Long expectedMillis;

        // null when not asserted
        final String expectedTzId;

        // null for successful cases
        final Class<? extends Throwable> expectedException;

        CalendarTestCase(String description, BigDecimal from, TimeZone tz, Long expectedMillis, String expectedTzId, Class<? extends Throwable> expectedException) {
            this.description = description;
            this.from = from;
            this.tz = tz;
            this.expectedMillis = expectedMillis;
            this.expectedTzId = expectedTzId;
            this.expectedException = expectedException;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default the mock returns UTC – individual tests override when needed.
        when(converter.getOptions().getTimeZone()).thenReturn(UTC);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock after each test.
        reset(converter);
    }

    private static Stream<CalendarTestCase> validConversionsProvider() {
        return Stream.of(new CalendarTestCase("Positive fractional seconds (1.5)", BigDecimal.valueOf(1.5), UTC, 1500L, UTC.getID(), null), new CalendarTestCase("Zero seconds", BigDecimal.ZERO, UTC, 0L, UTC.getID(), null), new CalendarTestCase("Negative seconds (-2.75)", new BigDecimal("-2.75"), UTC, -2750L, UTC.getID(), null), new CalendarTestCase("Very large seconds (1_000_000_000)", new BigDecimal("1000000000"), UTC, 1_000_000_000_000L, UTC.getID(), null));
    }

    private static Stream<CalendarTestCase> timeZoneHandlingProvider() {
        return Stream.of(new CalendarTestCase("UTC zone propagation", BigDecimal.ONE, TimeZone.getTimeZone("UTC"), 1000L, "UTC", null), new CalendarTestCase("America/Los_Angeles zone propagation", BigDecimal.ONE, TimeZone.getTimeZone("America/Los_Angeles"), 1000L, "America/Los_Angeles", null));
    }

    private static Stream<CalendarTestCase> fractionalTruncationProvider() {
        return Stream.of(new CalendarTestCase("Sub‑millisecond truncates to 0 (0.0004 sec)", new BigDecimal("0.0004"), UTC, 0L, UTC.getID(), null), new CalendarTestCase("Fractional ms truncates to 1 (0.0016 sec)", new BigDecimal("0.0016"), UTC, 1L, UTC.getID(), null));
    }

    private static Stream<CalendarTestCase> largeIntegerBoundaryProvider() {
        // safe multiplication by 1000
        long maxWholeSeconds = Long.MAX_VALUE / 1000L;
        return Stream.of(new CalendarTestCase("Maximum whole‑second value without overflow", new BigDecimal(Long.toString(maxWholeSeconds)), UTC, maxWholeSeconds * 1000L, UTC.getID(), null));
    }

    private static Stream<CalendarTestCase> scientificNotationProvider() {
        return Stream.of(new CalendarTestCase("Scientific notation 1E3 seconds", new BigDecimal("1E3"), UTC, 1_000_000L, UTC.getID(), null));
    }

    private static Stream<CalendarTestCase> customTimeZoneProvider() {
        return Stream.of(new CalendarTestCase("Non‑standard offset GMT+05:30", BigDecimal.ONE, TimeZone.getTimeZone("GMT+05:30"), 1000L, "GMT+05:30", null));
    }

    @Test
    void toCalendar_convertsSecondsBigDecimalToMillisUsingProvidedTimeZone() {
        // GIVEN
        // 12.345 seconds
        BigDecimal seconds = new BigDecimal("12.345");
        // 12345 ms
        long expectedMillis = seconds.multiply(BigDecimal.valueOf(1000)).longValue();
        // WHEN
        Calendar result = BigDecimalConversions.toCalendar(seconds, converter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(UTC, result.getTimeZone(), "Calendar should use the TimeZone from ConverterOptions");
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar time should be seconds converted to milliseconds");
    }

    @Test
    void toCalendar_handlesWholeNumberSeconds() {
        // GIVEN
        // 42 seconds
        BigDecimal seconds = BigDecimal.valueOf(42);
        long expectedMillis = 42_000L;
        // WHEN
        Calendar result = BigDecimalConversions.toCalendar(seconds, converter);
        // THEN
        assertEquals(expectedMillis, result.getTimeInMillis(), "Whole-number seconds should be correctly converted to milliseconds");
    }

    @Test
    void toCalendar_usesConverterTimeZoneEvenWhenSystemDefaultDiffers() {
        // GIVEN
        // Change the mock to return a non‑default time zone
        TimeZone pacific = TimeZone.getTimeZone("America/Los_Angeles");
        when(converter.getOptions().getTimeZone()).thenReturn(pacific);
        // 1 second => 1000 ms
        BigDecimal seconds = BigDecimal.ONE;
        // WHEN
        Calendar result = BigDecimalConversions.toCalendar(seconds, converter);
        // THEN
        assertEquals(pacific, result.getTimeZone(), "Calendar must reflect the TimeZone supplied by the Converter");
        assertEquals(1000L, result.getTimeInMillis(), "Conversion of 1 second should yield 1000 milliseconds");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionsProvider")
    void toCalendar_validConversions(CalendarTestCase tc) {
        // Arrange – configure the mock timezone (already defaults to UTC)
        if (tc.tz != null) {
            when(converter.getOptions().getTimeZone()).thenReturn(tc.tz);
        }
        // Act
        Calendar result = BigDecimalConversions.toCalendar(tc.from, converter);
        // Assert
        assertNotNull(result, "Calendar should not be null");
        assertEquals(tc.expectedMillis.longValue(), result.getTimeInMillis(), "Milliseconds conversion mismatch");
        assertEquals(tc.expectedTzId, result.getTimeZone().getID(), "TimeZone propagation mismatch");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("timeZoneHandlingProvider")
    void toCalendar_timeZonePropagation(CalendarTestCase tc) {
        when(converter.getOptions().getTimeZone()).thenReturn(tc.tz);
        Calendar result = BigDecimalConversions.toCalendar(tc.from, converter);
        assertEquals(tc.tz, result.getTimeZone(), "Calendar must use the TimeZone supplied by the Converter");
        assertEquals(tc.expectedMillis.longValue(), result.getTimeInMillis(), "Milliseconds conversion mismatch");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("fractionalTruncationProvider")
    void toCalendar_fractionalTruncation(CalendarTestCase tc) {
        when(converter.getOptions().getTimeZone()).thenReturn(tc.tz);
        Calendar result = BigDecimalConversions.toCalendar(tc.from, converter);
        assertEquals(tc.expectedMillis.longValue(), result.getTimeInMillis(), "Fractional milliseconds should be truncated toward zero");
        assertEquals(tc.tz.getID(), result.getTimeZone().getID(), "TimeZone should remain unchanged");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("largeIntegerBoundaryProvider")
    void toCalendar_largeIntegerBoundary(CalendarTestCase tc) {
        when(converter.getOptions().getTimeZone()).thenReturn(tc.tz);
        Calendar result = BigDecimalConversions.toCalendar(tc.from, converter);
        assertEquals(tc.expectedMillis.longValue(), result.getTimeInMillis(), "Boundary value should be converted without overflow");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("scientificNotationProvider")
    void toCalendar_scientificNotation(CalendarTestCase tc) {
        when(converter.getOptions().getTimeZone()).thenReturn(tc.tz);
        Calendar result = BigDecimalConversions.toCalendar(tc.from, converter);
        assertEquals(tc.expectedMillis.longValue(), result.getTimeInMillis(), "Scientific notation should be interpreted correctly");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("customTimeZoneProvider")
    void toCalendar_customTimeZonePropagation(CalendarTestCase tc) {
        when(converter.getOptions().getTimeZone()).thenReturn(tc.tz);
        Calendar result = BigDecimalConversions.toCalendar(tc.from, converter);
        assertEquals(tc.tz.getID(), result.getTimeZone().getID(), "Custom offset TimeZone must be used");
        assertEquals(tc.expectedMillis.longValue(), result.getTimeInMillis(), "Milliseconds conversion mismatch");
    }

    @Test
    void toCalendar_nullTimeZoneFallsBackToSystemDefault() {
        // GIVEN – mock returns null for the TimeZone
        when(converter.getOptions().getTimeZone()).thenReturn(null);
        // 10 seconds => 10_000 ms
        BigDecimal seconds = BigDecimal.TEN;
        // WHEN
        Calendar result = BigDecimalConversions.toCalendar(seconds, converter);
        // THEN
        // Calendar.getInstance(null) uses the JVM default timezone
        assertEquals(TimeZone.getDefault().getID(), result.getTimeZone().getID(), "When TimeZone is null the system default should be used");
        assertEquals(10_000L, result.getTimeInMillis(), "Milliseconds conversion should still be correct");
    }

    @Test
    void toCalendar_nullFromThrowsNullPointerException() {
        // GIVEN
        BigDecimal from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toCalendar(from, converter), "Passing null as 'from' should throw NullPointerException");
    }

    @Test
    void toCalendar_nonBigDecimalFromThrowsClassCastException() {
        // GIVEN
        Object from = "not a BigDecimal";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BigDecimalConversions.toCalendar(from, converter), "Passing an incompatible type should throw ClassCastException");
    }

    @Test
    void toCalendar_nullConverterThrowsNullPointerException() {
        // GIVEN
        BigDecimal from = BigDecimal.ONE;
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toCalendar(from, nullConverter), "Null converter should cause NullPointerException");
    }

    @Test
    void toCalendar_nullOptionsThrowsNullPointerException() {
        // GIVEN – make converter.getOptions() return null
        when(converter.getOptions()).thenReturn(null);
        BigDecimal from = BigDecimal.ONE;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toCalendar(from, converter), "Null Options should cause NullPointerException when getTimeZone() is accessed");
    }
}
