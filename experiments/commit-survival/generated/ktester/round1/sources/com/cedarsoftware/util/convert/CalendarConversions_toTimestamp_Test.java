package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;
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

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toTimestamp_Test {

    @Mock
    private Converter mockConverter;   // required by the API, not used directly

    private Calendar calendar;

    @BeforeEach
    void setupBeforeEach() {
        // Create a Calendar fixed at a known instant (2023‑01‑01T12:34:56Z)
        calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        long epochMilli = Instant.parse("2023-01-01T12:34:56Z").toEpochMilli();
        calendar.setTimeInMillis(epochMilli);
    }

    @AfterEach
    void teardownAfterEach() {
        calendar = null;
    }

    private static Stream<Arguments> validCalendarProvider() {
        // 2021‑01‑01T00:00:00Z
        Calendar cal2021 = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal2021.setTimeInMillis(Instant.parse("2021-01-01T00:00:00Z").toEpochMilli());

        // Unix epoch using default Calendar instance
        Calendar epochCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        epochCal.setTimeInMillis(0L);

        return Stream.of(
                arguments("GregorianCalendar set to 2021-01-01T00:00:00Z", cal2021, 1609459200000L),
                arguments("Calendar.getInstance() set to Unix epoch", epochCal, 0L)
        );
    }

    /**
     * Convert a {@link Calendar} (or any subclass) to a {@link Timestamp}.
     *
     * @param from the source object; must be a non‑null {@link Calendar}
     * @param converter (ignored) a {@link Converter} required by the public API
     * @return a {@link Timestamp} representing the same instant as {@code from}
     * @throws NullPointerException if {@code from} is {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link Calendar}
     */
    public static Timestamp toTimestamp(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException("Source object is null");
        if (!(from instanceof Calendar))
            throw new ClassCastException("Source object is not a Calendar: " + from.getClass());

        Calendar cal = (Calendar) from;
        long epochMillis = cal.getTimeInMillis();
        return new Timestamp(epochMillis);
    }

    @Test
    void testToTimestampReturnsCorrectTimestamp() {
        long expectedMillis = calendar.getTimeInMillis();
        Timestamp ts = CalendarConversions.toTimestamp(calendar, mockConverter);
        assertNotNull(ts, "Timestamp should not be null");
        assertEquals(expectedMillis, ts.getTime(),
                "Timestamp should represent the same instant as the Calendar");
    }

    @Test
    void testToTimestampWithNullFromThrowsNullPointerException() {
        Calendar nullCalendar = null;
        assertThrows(NullPointerException.class,
                () -> CalendarConversions.toTimestamp(nullCalendar, mockConverter),
                "Calling toTimestamp with a null source should throw NullPointerException");
    }

    @Test
    void testToTimestampWithInvalidTypeThrowsClassCastException() {
        Object notACalendar = "I am not a Calendar";
        assertThrows(ClassCastException.class,
                () -> CalendarConversions.toTimestamp(notACalendar, mockConverter),
                "Calling toTimestamp with a non‑Calendar object should throw ClassCastException");
    }

    /**
     * Valid Calendar conversion – two cases:
     *   1) GregorianCalendar set to 2021‑01‑01T00:00:00Z
     *   2) Calendar.getInstance() set to the Unix epoch (1970‑01‑01T00:00:00Z)
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validCalendarProvider")
    void testValidCalendarConversions(String description, Calendar cal, long expectedEpochMillis) {
        Timestamp ts = CalendarConversions.toTimestamp(cal, null);
        assertNotNull(ts, "Timestamp must not be null");
        assertEquals(expectedEpochMillis, ts.getTime(),
                () -> "Timestamp epoch millis should match expected for: " + description);
    }

    /**
     * Pre‑1970 dates – verify that negative epoch milliseconds are preserved.
     */
    @Test
    void testPre1970DateConversion() {
        Calendar pre1970 = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        pre1970.setTimeInMillis(Instant.parse("1960-01-01T00:00:00Z").toEpochMilli());
        Timestamp ts = CalendarConversions.toTimestamp(pre1970, null);
        assertEquals(-315619200000L, ts.getTime(),
                "Timestamp should contain the negative epoch millis for 1960‑01‑01T00:00:00Z");
    }

    /**
     * Maximum long epoch value – ensure no overflow occurs.
     */
    @Test
    void testMaximumLongEpochValue() {
        Calendar maxCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        maxCal.setTimeInMillis(Long.MAX_VALUE);
        Timestamp ts = CalendarConversions.toTimestamp(maxCal, null);
        assertEquals(Long.MAX_VALUE, ts.getTime(),
                "Timestamp should contain Long.MAX_VALUE as its epoch millis");
    }

    /**
     * Time‑zone offset handling – Calendar created with GMT+05:00 should be
     * converted based on its absolute instant (i.e., UTC time).
     */
    @Test
    void testTimeZoneOffsetHandling() {
        TimeZone tz = TimeZone.getTimeZone("GMT+05:00");
        Calendar tzCal = new GregorianCalendar(tz);
        // Set fields to represent 2021‑01‑01T12:34:56.789 in the given zone
        tzCal.set(2021, Calendar.JANUARY, 1, 12, 34, 56);
        tzCal.set(Calendar.MILLISECOND, 789);
        // Expected UTC epoch millis (subtract 5 hours)
        long expected = 1609458896789L;
        Timestamp ts = CalendarConversions.toTimestamp(tzCal, null);
        assertEquals(expected, ts.getTime(),
                "Timestamp epoch millis must reflect UTC instant for GMT+05:00 calendar");
    }

    /**
     * Millisecond precision – the conversion must retain the 123 ms component.
     */
    @Test
    void testMillisecondPrecisionPreserved() {
        Calendar preciseCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        preciseCal.setTimeInMillis(Instant.parse("2022-06-15T10:20:30.123Z").toEpochMilli());
        Timestamp ts = CalendarConversions.toTimestamp(preciseCal, null);
        assertEquals(1655286030123L, ts.getTime(),
                "Timestamp must preserve the millisecond component (123 ms)");
    }

    /**
     * Different Calendar implementation (locale specific) – a GregorianCalendar
     * created with a non‑default locale should still produce the correct instant.
     */
    @Test
    void testLocaleSpecificCalendar() {
        // Constructor order: (TimeZone, Locale)
        Calendar localeCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"), Locale.FRENCH);
        localeCal.setTimeInMillis(Instant.parse("2021-12-31T23:59:59Z").toEpochMilli());
        Timestamp ts = CalendarConversions.toTimestamp(localeCal, null);
        assertEquals(1640995199000L, ts.getTime(),
                "Locale‑specific GregorianCalendar must yield the correct epoch millis");
    }

    /**
     * Calendar subclass that throws an exception from {@code getTimeInMillis()}.
     * The exception should propagate unchanged.
     */
    @Test
    void testCalendarSubclassRuntimeExceptionPropagation() {
        Calendar explodingCal = new GregorianCalendar() {
            @Override
            public long getTimeInMillis() {
                throw new IllegalStateException("boom");
            }
        };
        assertThrows(IllegalStateException.class,
                () -> CalendarConversions.toTimestamp(explodingCal, null),
                "Exception from Calendar.getTimeInMillis() must propagate");
    }
}