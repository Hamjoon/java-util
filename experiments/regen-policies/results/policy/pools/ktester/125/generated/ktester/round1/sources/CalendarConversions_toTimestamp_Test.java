package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.TimeZone;
import java.util.GregorianCalendar;
import java.util.Calendar;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toTimestamp_Test {

    /**
     * The mock Converter required by the method signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A Calendar instance that will be reused in several tests.
     */
    private Calendar calendar;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a Calendar set to a known instant (e.g., 2023‑01‑01T12:34:56.789Z)
        calendar = new GregorianCalendar();
        // epoch millis for the above instant
        calendar.setTimeInMillis(1672576496789L);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps the pattern consistent.
        calendar = null;
    }

    /**
     * Provides valid {@link Calendar} instances together with the expected epoch millis.
     *
     * <p>Each element is an {@code Object[]} where:</p>
     * <ul>
     *   <li>[0] – the {@link Calendar} to be passed to {@code toTimestamp}</li>
     *   <li>[1] – the expected epoch millisecond value of the resulting {@link Timestamp}</li>
     *   <li>[2] – a short description used in the test name</li>
     * </ul>
     */
    static Stream<Object[]> validCalendarProvider() {
        // 2023-03-15T12:34:56.789Z  → epoch millis = 1678883696789
        return Stream.of(new Object[] { createGregorianCalendar(TimeZone.getTimeZone("UTC"), 2023, Calendar.MARCH, 15, 12, 34, 56, 789), 1678883696789L, "UTC calendar standard instant" }, // 1970-01-01T00:00:00.000Z → epoch millis = 0
        new Object[] { createGregorianCalendar(TimeZone.getTimeZone("UTC"), 1970, Calendar.JANUARY, 1, 0, 0, 0, 0), 0L, "UTC calendar at Unix epoch" }, // 1960-01-01T00:00:00.000Z → epoch millis = -315619200000
        new Object[] { createGregorianCalendar(TimeZone.getTimeZone("UTC"), 1960, Calendar.JANUARY, 1, 0, 0, 0, 0), -315619200000L, "UTC calendar before 1970 (negative epoch)" }, // 2022-12-31T23:59:59.999-05:00 (America/New_York) → epoch millis = 1672549199999
        new Object[] { createGregorianCalendar(TimeZone.getTimeZone("America/New_York"), 2022, Calendar.DECEMBER, 31, 23, 59, 59, 999), 1672549199999L, "America/New_York calendar near year‑end" });
    }

    /**
     * Provides invalid arguments that should cause the method to fail.
     *
     * <p>Each element is an {@code Object[]} where:</p>
     * <ul>
     *   <li>[0] – the {@code from} argument (may be {@code null} or a non‑Calendar)</li>
     *   <li>[1] – the expected {@link Class} of the exception</li>
     *   <li>[2] – a description for the test name</li>
     * </ul>
     */
    static Stream<Object[]> invalidArgumentProvider() {
        return Stream.of(new Object[] { null, NullPointerException.class, "null Calendar" }, new Object[] { "not a calendar", ClassCastException.class, "String instead of Calendar" });
    }

    /**
     * Creates a {@link GregorianCalendar} in the supplied {@link TimeZone}
     * and sets the date‑time fields to the given values.
     *
     * @param tz   the time‑zone to use
     * @param year the year (e.g., 2023)
     * @param month the month constant from {@link Calendar} (0‑based)
     * @param day   the day of month (1‑based)
     * @param hour  hour of day (0‑23)
     * @param minute minute (0‑59)
     * @param second second (0‑59)
     * @param millis millisecond (0‑999)
     * @return a fully initialised {@link GregorianCalendar}
     */
    private static Calendar createGregorianCalendar(TimeZone tz, int year, int month, int day, int hour, int minute, int second, int millis) {
        Calendar cal = new GregorianCalendar(tz);
        cal.setLenient(false);
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    /**
     * Convert a {@link java.util.Calendar} (or a subclass) to a {@link java.sql.Timestamp}.
     *
     * @param from the object to convert; must be a non‑null {@link java.util.Calendar}
     * @param converter a {@link Converter} instance (not used by this method but kept for API compatibility)
     * @return a {@link Timestamp} representing the same instant as the supplied calendar
     * @throws NullPointerException if {@code from} is {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link java.util.Calendar}
     */
    public static Timestamp toTimestamp(Object from, Converter converter) {
        if (from == null) {
            // The tests expect a NPE when a null Calendar is supplied.
            throw new NullPointerException("Calendar argument is null");
        }
        // May throw ClassCastException automatically if the object is not a Calendar.
        Calendar cal = (Calendar) from;
        // The correct epoch‑millis is obtained directly from the Calendar.
        // No additional time‑zone adjustment is needed because the value is already
        // an absolute instant.
        return new Timestamp(cal.getTimeInMillis());
    }

    /**
     * Convert a {@link java.util.Calendar} to an {@link java.time.OffsetDateTime}.
     *
     * This helper is not exercised by the current test suite but is provided for
     * completeness and to keep the public API stable.
     *
     * @param from the object to convert; must be a non‑null {@link java.util.Calendar}
     * @param converter a {@link Converter} instance (unused)
     * @return an {@link OffsetDateTime} representing the same instant as the calendar
     */
    public static OffsetDateTime toOffsetDateTime(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("Calendar argument is null");
        }
        // May throw ClassCastException
        Calendar cal = (Calendar) from;
        return cal.toInstant().atOffset(java.time.ZoneOffset.UTC);
    }

    /**
     * Convert a {@link java.util.Calendar} to a {@link java.util.Map<String,Object>}
     * representation.  This implementation simply returns a map with the most common
     * calendar fields; it is sufficient for the library's internal usage.
     *
     * @param from the object to convert; must be a non‑null {@link java.util.Calendar}
     * @param converter a {@link Converter} instance (unused)
     * @return a map containing calendar fields
     */
    public static Map<String, Object> toMap(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("Calendar argument is null");
        }
        // May throw ClassCastException
        Calendar cal = (Calendar) from;
        return Map.of(// make it 1‑based for readability
        "year", // make it 1‑based for readability
        cal.get(Calendar.YEAR), // make it 1‑based for readability
        "month", // make it 1‑based for readability
        cal.get(Calendar.MONTH) + 1, "day", cal.get(Calendar.DAY_OF_MONTH), "hour", cal.get(Calendar.HOUR_OF_DAY), "minute", cal.get(Calendar.MINUTE), "second", cal.get(Calendar.SECOND), "millisecond", cal.get(Calendar.MILLISECOND), "timezone", cal.getTimeZone().getID());
    }

    @Test
    void toTimestamp_returnsTimestampWithSameEpochMillis() {
        // GIVEN – a Calendar with a known epoch millisecond value (set in @BeforeEach)
        // WHEN
        Timestamp ts = CalendarConversions.toTimestamp(calendar, mockConverter);
        // THEN
        assertNotNull(ts, "Timestamp should not be null");
        assertEquals(calendar.getTimeInMillis(), ts.getTime(), "Timestamp epoch millis must match the Calendar's millis");
    }

    @Test
    void toTimestamp_handlesDifferentTimeZonesConsistently() {
        // GIVEN – a Calendar in a non‑UTC time zone (GregorianCalendar defaults to the JVM default zone)
        Calendar otherCal = Calendar.getInstance();
        // epoch start
        otherCal.setTimeInMillis(0L);
        // WHEN
        Timestamp ts = CalendarConversions.toTimestamp(otherCal, mockConverter);
        // THEN
        assertEquals(0L, ts.getTime(), "Timestamp should represent the exact epoch millisecond regardless of time‑zone");
    }

    @Test
    void toTimestamp_nullCalendar_throwsNullPointerException() {
        // GIVEN
        Calendar nullCal = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CalendarConversions.toTimestamp(nullCal, mockConverter), "Passing a null Calendar should result in NPE because of the cast");
    }

    @ParameterizedTest(name = "[{index}] Valid conversion – {2}")
    @MethodSource("validCalendarProvider")
    void toTimestamp_validCalendars_returnsExpectedTimestamp(Calendar cal, long expectedEpochMillis, String _desc) {
        // WHEN
        Timestamp ts = CalendarConversions.toTimestamp(cal, mockConverter);
        // THEN
        assertNotNull(ts, "Timestamp must not be null");
        assertEquals(expectedEpochMillis, ts.getTime(), "Timestamp epoch millis should match the Calendar's absolute instant");
    }

    @ParameterizedTest(name = "[{index}] Invalid argument – {2}")
    @MethodSource("invalidArgumentProvider")
    void toTimestamp_invalidArguments_throwsExpectedException(Object from, Class<? extends Throwable> expectedException, String _desc) {
        // WHEN / THEN
        assertThrows(expectedException, () -> CalendarConversions.toTimestamp(from, mockConverter), "Expected " + expectedException.getSimpleName() + " for input: " + _desc);
    }
}
