package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.Calendar;
import java.util.TimeZone;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toDouble_Test {

    /**
     * Mocked {@link Converter} – the method under test does not use it, but it is required by the signature.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock before each test.
        converter = mock(Converter.class);
    }

    static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Epoch start
        Arguments.of(calendarFromInstant(Instant.EPOCH), 0.0, "Epoch start: Calendar set to 1970‑01‑01 00:00:00 UTC should return 0.0 seconds."), // Typical date
        Arguments.of(calendarFromInstant(Instant.parse("2023-01-01T12:34:56Z")), 1672576496.0, "Typical date: Calendar set to 2023‑01‑01 12:34:56 UTC should return the correct epoch seconds."), // Pre‑epoch
        Arguments.of(calendarFromInstant(Instant.parse("1969-12-31T23:59:59Z")), -1.0, "Pre‑epoch date: Calendar one second before the epoch should return -1.0 seconds."), // Calendar with a non‑UTC offset (+02:00)
        Arguments.of(calendarFromInstant(OffsetDateTime.parse("2024-02-29T00:00:00+02:00").toInstant()), OffsetDateTime.parse("2024-02-29T00:00:00+02:00").toInstant().toEpochMilli() / 1000.0, "Calendar with a non‑UTC time‑zone (+02:00). The method uses the absolute instant, so the result equals the epoch seconds for the corresponding UTC instant."));
    }

    static Stream<Arguments> fractionalSecondsProvider() {
        return Stream.of(// 500 ms after epoch
        Arguments.of(calendarFromInstant(Instant.ofEpochMilli(500)), 0.5, "Calendar exactly 500 ms after the epoch should yield 0.5 seconds."), // 750 ms before epoch
        Arguments.of(calendarFromInstant(Instant.ofEpochMilli(-750)), -0.75, "Calendar 750 ms before the epoch should produce a negative fractional value (-0.75)."));
    }

    static Stream<Arguments> timeZoneOffsetsProvider() {
        return Stream.of(// 2021‑01‑01 03:00:00+03:00 => 2021‑01‑01 00:00:00 UTC
        Arguments.of(calendarFromInstant(OffsetDateTime.parse("2021-01-01T03:00:00+03:00").toInstant()), OffsetDateTime.parse("2021-01-01T03:00:00+03:00").toInstant().toEpochMilli() / 1000.0, "Calendar set to 2021‑01‑01 03:00:00 with a +03:00 offset represents the same instant as 2021‑01‑01 00:00:00 UTC."), // 2022‑03‑13 02:30:00‑05:00 (US DST transition) => 2022‑03‑13 07:30:00 UTC
        Arguments.of(calendarFromInstant(OffsetDateTime.parse("2022-03-13T02:30:00-05:00").toInstant()), OffsetDateTime.parse("2022-03-13T02:30:00-05:00").toInstant().toEpochMilli() / 1000.0, "Calendar with a -05:00 offset during the US DST transition corresponds to 2022‑03‑13 07:30:00 UTC."));
    }

    /* -------------------------------------------------
     *  Helper method to create a Calendar (UTC) from an Instant
     * ------------------------------------------------- */
    private static Calendar calendarFromInstant(Instant instant) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(instant.toEpochMilli());
        return cal;
    }

    /**
     * Verify that a {@link Calendar} representing an exact second is converted to the correct double value.
     */
    @Test
    void toDouble_convertsExactSecondCalendar() {
        // GIVEN
        // 2020‑12‑01T00:00:00Z
        long epochMillis = 1_609_459_200_000L;
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        // WHEN
        double result = CalendarConversions.toDouble(cal, converter);
        // THEN
        double expected = epochMillis / 1000.0;
        assertEquals(expected, result, "The double value should represent epoch seconds.");
    }

    /**
     * Verify that a {@link Calendar} with millisecond precision yields a fractional part in the result.
     */
    @Test
    void toDouble_includesMillisecondFraction() {
        // GIVEN
        // 2020‑12‑01T00:00:00.123Z
        long epochMillis = 1_609_459_200_123L;
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        // WHEN
        double result = CalendarConversions.toDouble(cal, converter);
        // THEN
        double expected = epochMillis / 1000.0;
        assertEquals(expected, result, 1e-12, "The result should include the millisecond fraction.");
    }

    /**
     * Verify that passing {@code null} as the source object throws a {@link NullPointerException}.
     */
    @Test
    void toDouble_nullCalendar_throwsNPE() {
        // GIVEN
        Object nullCalendar = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CalendarConversions.toDouble(nullCalendar, converter), "Calling toDouble with a null Calendar should throw NullPointerException.");
    }

    /* -------------------------------------------------
     *  Parameterized tests for the "Valid Conversions" group
     * ------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionsProvider")
    void toDouble_validConversions(Calendar calendar, double expected, String description) {
        double result = CalendarConversions.toDouble(calendar, converter);
        assertEquals(expected, result, 1e-12, description);
    }

    /* -------------------------------------------------
     *  Parameterized tests for the "Fractional Seconds" group
     * ------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("fractionalSecondsProvider")
    void toDouble_fractionalSeconds(Calendar calendar, double expected, String description) {
        double result = CalendarConversions.toDouble(calendar, converter);
        assertEquals(expected, result, 1e-12, description);
    }

    /* -------------------------------------------------
     *  Parameterized tests for the "Time Zone Offsets" group
     * ------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("timeZoneOffsetsProvider")
    void toDouble_timeZoneOffsets(Calendar calendar, double expected, String description) {
        double result = CalendarConversions.toDouble(calendar, converter);
        assertEquals(expected, result, 1e-12, description);
    }

    /* -------------------------------------------------
     *  Parameterized tests for the "Large Dates" group
     * ------------------------------------------------- */
    @Test
    void toDouble_largeFutureDate() {
        // 3000‑01‑01T00:00:00Z
        Instant instant = Instant.parse("3000-01-01T00:00:00Z");
        Calendar cal = calendarFromInstant(instant);
        double expected = instant.toEpochMilli() / 1000.0;
        double result = CalendarConversions.toDouble(cal, converter);
        assertEquals(expected, result, 1e-3, "Far‑future date (year 3000) should be converted correctly.");
    }

    /* -------------------------------------------------
     *  Parameterized tests for the "Converter Ignored" group
     * ------------------------------------------------- */
    @Test
    void toDouble_converterIgnored() {
        Calendar cal = calendarFromInstant(Instant.parse("2023-01-01T12:34:56Z"));
        // Use a non‑null mock converter
        Converter mockConverter = mock(Converter.class);
        double result = CalendarConversions.toDouble(cal, mockConverter);
        assertEquals(1672576496.0, result, 1e-12, "The `converter` argument is not used; a non‑null mock should produce the same result.");
    }

    /* -------------------------------------------------
     *  Parameterized tests for the "Extreme Epoch Values" group
     * ------------------------------------------------- */
    @Test
    void toDouble_extremeEpochValue_LongMin() {
        Calendar cal = calendarFromInstant(Instant.ofEpochMilli(Long.MIN_VALUE));
        double expected = (double) Long.MIN_VALUE / 1000.0;
        double result = CalendarConversions.toDouble(cal, converter);
        assertEquals(expected, result, 1e-6, "Calendar constructed with Long.MIN_VALUE milliseconds should return the corresponding double value.");
    }

    @Test
    void toDouble_wrongType_throwsClassCastException() {
        String notACalendar = "I am not a Calendar";
        assertThrows(ClassCastException.class, () -> CalendarConversions.toDouble(notACalendar, converter), "Providing an object that is not a Calendar should trigger a ClassCastException.");
    }

    @Test
    void toDouble_calendarGetTimeReturnsNull_throwsNPE() {
        Calendar mockCal = mock(Calendar.class);
        when(mockCal.getTime()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> CalendarConversions.toDouble(mockCal, converter), "If Calendar#getTime() returns null, a NullPointerException should be thrown.");
    }

    @Test
    void toDouble_calendarGetTimeThrowsRuntimeException_propagates() {
        Calendar mockCal = mock(Calendar.class);
        RuntimeException boom = new RuntimeException("boom");
        when(mockCal.getTime()).thenThrow(boom);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> CalendarConversions.toDouble(mockCal, converter), "RuntimeException from Calendar#getTime() should propagate unchanged.");
        assertSame(boom, thrown, "The same RuntimeException instance should be propagated.");
    }
}
