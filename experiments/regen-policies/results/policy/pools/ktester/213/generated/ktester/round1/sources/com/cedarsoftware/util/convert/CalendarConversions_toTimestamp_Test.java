package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.TimeZone;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.GregorianCalendar;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toTimestamp_Test {

    private Converter converter;

    /**
     * Simple subclass of {@link GregorianCalendar} that does not add any behaviour.
     * Used for the leap‑year test to prove that any Calendar subclass is accepted.
     */
    private static class MyCalendar extends GregorianCalendar {

        MyCalendar(int year, int month, int day, int hour, int minute, int second, int millis, TimeZone tz) {
            super(tz);
            clear();
            // month is 1‑based for readability; Calendar expects 0‑based.
            set(year, month - 1, day, hour, minute, second);
            set(Calendar.MILLISECOND, millis);
        }
    }

    /**
     * Calendar that deliberately throws a {@link RuntimeException}
     * from {@link Calendar#getTimeInMillis()}.
     */
    private static class RuntimeExceptionCalendar extends GregorianCalendar {

        @Override
        public long getTimeInMillis() {
            throw new RuntimeException("boom");
        }
    }

    /**
     * Calendar that throws an {@link AssertionError} (or any {@link Error})
     * from {@link Calendar#getTimeInMillis()}.
     */
    private static class ErrorThrowingCalendar extends GregorianCalendar {

        @Override
        public long getTimeInMillis() {
            throw new AssertionError("error");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter is not used by the implementation, but the method signature requires it.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Helper to create a Calendar with the given fields and time‑zone.
     */
    private static Calendar createCalendar(int year, int month, int day, int hour, int minute, int second, int millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        // clear all fields first
        cal.clear();
        // Calendar months are zero‑based, hence (month‑1)
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    /**
     * Provides all the valid/edge test cases described in the JSON specification.
     * The expected epoch milliseconds are calculated with {@link ZonedDateTime}
     * to avoid hard‑coded mistakes.
     */
    private static Stream<Arguments> validAndEdgeCasesProvider() {
        return Stream.of(// ----- toTimestamp_valid -----
        Arguments.of("GregorianCalendar UTC 2023‑01‑01T00:00:00Z", createCalendar(2023, 1, 1, 0, 0, 0, 0, TimeZone.getTimeZone("UTC")), ZonedDateTime.ofInstant(Instant.parse("2023-01-01T00:00:00Z"), ZoneOffset.UTC).toInstant().toEpochMilli()), Arguments.of("GregorianCalendar America/New_York 2023‑01‑01T00:00:00 (local)", createCalendar(2023, 1, 1, 0, 0, 0, 0, TimeZone.getTimeZone("America/New_York")), ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneId.of("America/New_York")).toInstant().toEpochMilli()), // ----- toTimestamp_edgeCases -----
        Arguments.of("UTC epoch start (1970‑01‑01T00:00:00Z)", createCalendar(1970, 1, 1, 0, 0, 0, 0, TimeZone.getTimeZone("UTC")), 0L), Arguments.of("Pre‑1970 millisecond (1969‑12‑31T23:59:59.999Z)", createCalendar(1969, 12, 31, 23, 59, 59, 999, TimeZone.getTimeZone("UTC")), -1L), Arguments.of("Asia/Kolkata (UTC+05:30) 2023‑03‑25T12:34:56.789 local", createCalendar(2023, 3, 25, 12, 34, 56, 789, TimeZone.getTimeZone("Asia/Kolkata")), ZonedDateTime.of(2023, 3, 25, 12, 34, 56, 789_000_000, ZoneId.of("Asia/Kolkata")).toInstant().toEpochMilli()), Arguments.of("America/New_York DST spring‑forward gap (2023‑03‑12T02:30 nonexistent)", // Calendar will normalise the illegal 02:30 to 03:30 EDT (UTC‑4)
        createCalendar(2023, 3, 12, 2, 30, 0, 0, TimeZone.getTimeZone("America/New_York")), ZonedDateTime.of(2023, 3, 12, 3, 30, 0, 0, ZoneId.of("America/New_York")).toInstant().toEpochMilli()), Arguments.of("Leap‑year date UTC 2024‑02‑29T12:00:00Z (custom subclass)", new MyCalendar(2024, 2, 29, 12, 0, 0, 0, TimeZone.getTimeZone("UTC")), ZonedDateTime.of(2024, 2, 29, 12, 0, 0, 0, ZoneOffset.UTC).toInstant().toEpochMilli()));
    }

    @Test
    void testToTimestampBasicConversion() {
        Calendar cal = createCalendar(2023, 3, 15, 10, 20, 30, 123, TimeZone.getTimeZone("UTC"));
        Timestamp ts = CalendarConversions.toTimestamp(cal, converter);
        assertNotNull(ts);
        assertEquals(cal.getTimeInMillis(), ts.getTime());
    }

    @Test
    void testToTimestampWithDifferentTimeZones() {
        // Tokyo (UTC+9)
        Calendar tokyo = createCalendar(2022, 12, 31, 23, 59, 59, 999, TimeZone.getTimeZone("Asia/Tokyo"));
        Timestamp tsTokyo = CalendarConversions.toTimestamp(tokyo, converter);
        assertEquals(tokyo.getTimeInMillis(), tsTokyo.getTime());
        // New York (UTC‑5/‑4)
        Calendar ny = createCalendar(2022, 12, 31, 15, 0, 0, 0, TimeZone.getTimeZone("America/New_York"));
        Timestamp tsNy = CalendarConversions.toTimestamp(ny, converter);
        assertEquals(ny.getTimeInMillis(), tsNy.getTime());
        // Paris (UTC+1/+2)
        Calendar paris = createCalendar(2022, 12, 31, 18, 30, 45, 250, TimeZone.getTimeZone("Europe/Paris"));
        Timestamp tsParis = CalendarConversions.toTimestamp(paris, converter);
        assertEquals(paris.getTimeInMillis(), tsParis.getTime());
    }

    @Test
    void testToTimestampNullInput() {
        assertThrows(NullPointerException.class, () -> CalendarConversions.toTimestamp(null, converter), "Null input should result in NullPointerException");
    }

    @Test
    void testToTimestampInvalidType() {
        // Passing a non‑Calendar object should result in a ClassCastException
        assertThrows(ClassCastException.class, () -> CalendarConversions.toTimestamp("not a calendar", converter), "Non‑Calendar argument must cause ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validAndEdgeCasesProvider")
    void testToTimestampValidAndEdgeCases(String description, Calendar input, long expectedEpochMillis) {
        Timestamp ts = CalendarConversions.toTimestamp(input, converter);
        assertNotNull(ts, "Timestamp should never be null");
        assertEquals(expectedEpochMillis, ts.getTime(), () -> "Unexpected epoch millis for case: " + description);
    }

    @Test
    void testToTimestampRuntimeExceptionFromCalendar() {
        Calendar bad = new RuntimeExceptionCalendar();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CalendarConversions.toTimestamp(bad, converter));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void testToTimestampErrorFromCalendar() {
        Calendar bad = new ErrorThrowingCalendar();
        AssertionError err = assertThrows(AssertionError.class, () -> CalendarConversions.toTimestamp(bad, converter));
        assertEquals("error", err.getMessage());
    }
}
