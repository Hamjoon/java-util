package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;
import java.util.Calendar;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toZonedDateTime_Test {

    @Mock
    private Converter // the method does not use the converter, a mock is sufficient
    mockConverter;

    /**
     * A Calendar whose {@code getTimeZone()} method deliberately returns {@code null}.
     * All other abstract methods are given trivial implementations sufficient for the test.
     */
    private static class NullTimeZoneCalendar extends GregorianCalendar {

        @Override
        public TimeZone getTimeZone() {
            // force a null TimeZone
            return null;
        }

        // Ensure the calendar has a defined time in milliseconds.
        NullTimeZoneCalendar() {
            setTimeInMillis(0L);
        }
    }

    /**
     * A Calendar that throws a {@link DateTimeException} when {@code toInstant()} is called.
     * This is achieved by overriding {@code getTimeInMillis()}, which {@code Calendar#toInstant()}
     * uses internally.
     */
    private static class BadInstantCalendar extends GregorianCalendar {

        @Override
        public long getTimeInMillis() {
            throw new DateTimeException("Deliberate exception from getTimeInMillis()");
        }

        BadInstantCalendar() {
            // No need to set a time; the overridden method will always throw.
        }
    }

    /**
     * Supplies the valid conversion test data.
     *
     * @return a stream of arguments: expected ISO‑8601 string, calendar instance,
     *         expected zone, and epoch milliseconds used to initialise the calendar.
     */
    private static Stream<Arguments> validCalendarProvider() {
        // UTC at epoch 0
        ZoneId utc = ZoneId.of("UTC");
        GregorianCalendar utcCal = new GregorianCalendar(TimeZone.getTimeZone(utc));
        utcCal.setTimeInMillis(0L);
        String utcExpected = "1970-01-01T00:00Z[UTC]";
        // America/New_York at epoch 0 (offset -05:00 at that instant)
        ZoneId ny = ZoneId.of("America/New_York");
        GregorianCalendar nyCal = new GregorianCalendar(TimeZone.getTimeZone(ny));
        nyCal.setTimeInMillis(0L);
        String nyExpected = "1969-12-31T19:00-05:00[America/New_York]";
        // Asia/Tokyo at epoch 1609459200000L (2021‑01‑01T00:00:00Z)
        ZoneId tokyo = ZoneId.of("Asia/Tokyo");
        GregorianCalendar tokyoCal = new GregorianCalendar(TimeZone.getTimeZone(tokyo));
        long tokyoEpoch = 1_609_459_200_000L;
        tokyoCal.setTimeInMillis(tokyoEpoch);
        String tokyoExpected = "2021-01-01T09:00+09:00[Asia/Tokyo]";
        return Stream.of(Arguments.of(utcExpected, utcCal, utc, 0L), Arguments.of(nyExpected, nyCal, ny, 0L), Arguments.of(tokyoExpected, tokyoCal, tokyo, tokyoEpoch));
    }

    /**
     * Verify that a Calendar instance is correctly converted to a ZonedDateTime
     * preserving both the instant (epoch milliseconds) and the Calendar's time‑zone.
     */
    @Test
    void toZonedDateTime_convertsCalendarCorrectly() {
        // given
        // 2022‑01‑01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        ZoneId zoneId = ZoneId.of("America/New_York");
        GregorianCalendar calendar = new GregorianCalendar(TimeZone.getTimeZone(zoneId));
        calendar.setTimeInMillis(epochMilli);
        // when
        ZonedDateTime result = CalendarConversions.toZonedDateTime(calendar, mockConverter);
        // then
        assertNotNull(result, "Resulting ZonedDateTime should not be null");
        assertEquals(epochMilli, result.toInstant().toEpochMilli(), "Instant part of ZonedDateTime must match the Calendar's epoch milli");
        assertEquals(zoneId, result.getZone(), "Zone of ZonedDateTime must match the Calendar's time zone");
    }

    /**
     * Verify that passing a non‑Calendar object results in a {@link ClassCastException}.
     */
    @Test
    void toZonedDateTime_nonCalendarThrowsClassCastException() {
        // given
        Object notACalendar = new Object();
        // when / then
        assertThrows(ClassCastException.class, () -> CalendarConversions.toZonedDateTime(notACalendar, mockConverter), "Calling toZonedDateTime with a non‑Calendar should throw ClassCastException");
    }

    /**
     * Verify that passing {@code null} as the source object throws a {@link NullPointerException}.
     */
    @Test
    void toZonedDateTime_nullSourceThrowsNullPointerException() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CalendarConversions.toZonedDateTime(nullSource, mockConverter), "Calling toZonedDateTime with a null source should throw NullPointerException");
    }

    /**
     * Verify that a {@link Calendar} instance is correctly converted to a {@link ZonedDateTime}
     * preserving both the instant (epoch milliseconds) and the Calendar's time‑zone.
     *
     * The test data are derived from the JSON test cases:
     *   - UTC at epoch 0
     *   - America/New_York at epoch 0
     *   - Asia/Tokyo at a specific epoch
     */
    @ParameterizedTest(name = "{index} => zone={1}, epochMilli={2}, expected={0}")
    @MethodSource("validCalendarProvider")
    void toZonedDateTime_validCalendars(String expectedIso, Calendar calendar, ZoneId zoneId, long epochMilli) {
        // when
        ZonedDateTime result = CalendarConversions.toZonedDateTime(calendar, mockConverter);
        // then
        assertNotNull(result, "Resulting ZonedDateTime should not be null");
        ZonedDateTime expected = ZonedDateTime.parse(expectedIso);
        assertEquals(expected, result, () -> "Converted ZonedDateTime does not match expected value for zone " + zoneId);
        assertEquals(epochMilli, result.toInstant().toEpochMilli(), "Instant part of ZonedDateTime must match the Calendar's epoch milli");
        assertEquals(zoneId, result.getZone(), "Zone of ZonedDateTime must match the Calendar's time zone");
    }

    /**
     * Verify that a {@link Calendar} implementation returning {@code null} from
     * {@code getTimeZone()} causes a {@link NullPointerException} when the method
     * attempts to call {@code toZoneId()} on the null value.
     */
    @Test
    void toZonedDateTime_nullTimeZoneThrowsNullPointerException() {
        // given
        Calendar calendarWithNullTZ = new NullTimeZoneCalendar();
        // when / then
        assertThrows(NullPointerException.class, () -> CalendarConversions.toZonedDateTime(calendarWithNullTZ, mockConverter), "Calendar with null TimeZone should cause NullPointerException");
    }

    /**
     * Verify that if {@code Calendar#toInstant()} throws a {@link DateTimeException},
     * the exception is propagated unchanged.
     */
    @Test
    void toZonedDateTime_toInstantExceptionPropagates() {
        // given
        Calendar badInstantCalendar = new BadInstantCalendar();
        // when / then
        assertThrows(DateTimeException.class, () -> CalendarConversions.toZonedDateTime(badInstantCalendar, mockConverter), "Exception from Calendar#toInstant() should propagate");
    }
}
