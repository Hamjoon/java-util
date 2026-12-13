package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class DoubleConversionsTest {

    /**
     * Helper that creates a {@link Converter} mock whose {@link Converter#getOptions()}
     * returns a {@link ConverterOptions} mock configured with the supplied {@link ZoneId}
     * and {@link TimeZone}.  All other interactions with the mock are irrelevant for the
     * {@code DoubleConversions} methods under test.
     */
    private static Converter mockConverter(ZoneId zoneId, TimeZone timeZone) {
        ConverterOptions optionsMock = Mockito.mock(ConverterOptions.class);
        Mockito.when(optionsMock.getZoneId()).thenReturn(zoneId);
        Mockito.when(optionsMock.getTimeZone()).thenReturn(timeZone);

        Converter converterMock = Mockito.mock(Converter.class);
        Mockito.when(converterMock.getOptions()).thenReturn(optionsMock);
        return converterMock;
    }

    /* --------------------------------------------------------------------- *
     *  toInstant
     * --------------------------------------------------------------------- */
    @Test
    public void testToInstantTypicalValue() {
        // 1622548800.123456789 seconds = 2021‑06‑01T12:00:00.123456789Z
        Double d = 1622548800.123456789;
        Converter conv = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        Instant instant = DoubleConversions.toInstant(d, conv);
        assertEquals(1622548800L, instant.getEpochSecond());
        // The fractional part should be rounded to the nearest nanosecond
        assertEquals(123_456_789L, instant.getNano());
    }

    @Test
    public void testToInstantNegativeSeconds() {
        Double d = -10.75; // -10 seconds and 750ms before epoch
        Converter conv = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        Instant instant = DoubleConversions.toInstant(d, conv);
        assertEquals(-10L, instant.getEpochSecond());
        // -0.75 seconds => 250,000,000 nanoseconds (because Instant normalises the sign)
        assertEquals(250_000_000L, instant.getNano());
    }

    /* --------------------------------------------------------------------- *
     *  toDate
     * --------------------------------------------------------------------- */
    @Test
    public void testToDateTruncatesFractionalMillis() {
        Double d = 1622548800.999; // 999 ms should be truncated when cast to long
        Converter conv = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        Date date = DoubleConversions.toDate(d, conv);
        // 1622548800.999 * 1000 = 1622548800999.0 --> cast to long => 1622548800999
        assertEquals(1622548800999L, date.getTime());
    }

    /* --------------------------------------------------------------------- *
     *  toSqlDate
     * --------------------------------------------------------------------- */
    @Test
    public void testToSqlDateUsesZoneId() {
        // 2022‑01‑01T00:00:00Z = 1640995200 epoch seconds
        Double d = 1640995200.0;
        Converter conv = mockConverter(ZoneId.of("America/New_York"), TimeZone.getTimeZone("America/New_York"));

        java.sql.Date sqlDate = DoubleConversions.toSqlDate(d, conv);
        // In New York (UTC‑05:00) the instant corresponds to 2021‑12‑31 local date
        assertEquals(java.sql.Date.valueOf("2021-12-31"), sqlDate);
    }

    /* --------------------------------------------------------------------- *
     *  toCalendar
     * --------------------------------------------------------------------- */
    @Test
    public void testToCalendarRespectsTimeZone() {
        Double seconds = 0.0; // epoch start
        Converter conv = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        Calendar cal = DoubleConversions.toCalendar(seconds, conv);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(0L, cal.getTimeInMillis());
    }

    @Test
    public void testToCalendarWithFractionalSeconds() {
        // 1.5 seconds => 1500 ms
        Double seconds = 1.5;
        Converter conv = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        Calendar cal = DoubleConversions.toCalendar(seconds, conv);
        assertEquals(1500L, cal.getTimeInMillis());
    }

    /* --------------------------------------------------------------------- *
     *  toLocalTime
     * --------------------------------------------------------------------- */
    @Test
    public void testToLocalTimeTypical() {
        // 13:45:30.123456789 = 13*3600 + 45*60 + 30.123456789 seconds
        double seconds = 13 * 3600 + 45 * 60 + 30.123456789;
        Converter conv = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        LocalTime lt = DoubleConversions.toLocalTime(seconds, conv);
        assertEquals(13, lt.getHour());
        assertEquals(45, lt.getMinute());
        assertEquals(30, lt.getSecond());
        assertEquals(123_456_789, lt.getNano());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTimeAboveMaxThrows() {
        // 86400 seconds is exactly 24:00:00 which is invalid (must be < 86400)
        double seconds = 86400.0;
        Converter conv = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        DoubleConversions.toLocalTime(seconds, conv);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTimeNegativeThrows() {
        double seconds = -1.0;
        Converter conv = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));
        DoubleConversions.toLocalTime(seconds, conv);
    }

    /* --------------------------------------------------------------------- *
     *  toLocalDate
     * --------------------------------------------------------------------- */
    @Test
    public void testToLocalDateFromInstant() {
        // 2022‑03‑15T12:34:56Z => epoch seconds 1647359696
        Double d = 1647359696.0;
        Converter conv = mockConverter(ZoneId.of("Europe/Paris"), TimeZone.getTimeZone("Europe/Paris"));

        LocalDate ld = DoubleConversions.toLocalDate(d, conv);
        // Paris is UTC+1 (or +2 in DST). On 2022‑03‑15 it is CET (UTC+1)
        assertEquals(LocalDate.of(2022, 3, 15), ld);
    }

    /* --------------------------------------------------------------------- *
     *  toLocalDateTime
     * --------------------------------------------------------------------- */
    @Test
    public void testToLocalDateTimeFromInstant() {
        // 2021‑12‑31T23:00:00Z = 1640991600 seconds
        Double d = 1640991600.0;
        Converter conv = mockConverter(ZoneId.of("America/New_York"), TimeZone.getTimeZone("America/New_York"));

        LocalDateTime ldt = DoubleConversions.toLocalDateTime(d, conv);
        // New York is UTC‑05:00 (standard time) => 2021‑12‑31 18:00
        assertEquals(LocalDateTime.of(2021, 12, 31, 18, 0), ldt);
    }

    /* --------------------------------------------------------------------- *
     *  toZonedDateTime
     * --------------------------------------------------------------------- */
    @Test
    public void testToZonedDateTimeRespectsZoneId() {
        Double d = 0.0; // epoch start
        Converter conv = mockConverter(ZoneId.of("Asia/Tokyo"), TimeZone.getTimeZone("Asia/Tokyo"));

        ZonedDateTime zdt = DoubleConversions.toZonedDateTime(d, conv);
        assertEquals(ZoneId.of("Asia/Tokyo"), zdt.getZone());
        // 1970‑01‑01T09:00+09:00 in Tokyo
        assertEquals(LocalDateTime.of(1970, 1, 1, 9, 0), zdt.toLocalDateTime());
    }

    /* --------------------------------------------------------------------- *
     *  toOffsetTime
     * --------------------------------------------------------------------- */
    @Test
    public void testToOffsetTimeTypical() {
        // 10:15:30.500 = 10*3600 + 15*60 + 30.5 seconds
        double seconds = 10 * 3600 + 15 * 60 + 30.5;
        Converter conv = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));

        OffsetTime ot = DoubleConversions.toOffsetTime(seconds, conv);
        assertEquals(10, ot.getHour());
        assertEquals(15, ot.getMinute());
        assertEquals(30, ot.getSecond());
        assertEquals(500_000_000, ot.getNano());
        assertEquals(ZoneOffset.UTC, ot.getOffset());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTimeInvalidValueThrows() {
        double seconds = -0.1; // negative not allowed for LocalTime conversion inside
        Converter conv = mockConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));
        DoubleConversions.toOffsetTime(seconds, conv);
    }

    /* --------------------------------------------------------------------- *
     *  toOffsetDateTime
     * --------------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTimeMatchesInstantAndZone() {
        // 2020‑02‑29T12:00:00Z = 1582977600 seconds (leap day)
        Double d = 1582977600.0;
        Converter conv = mockConverter(ZoneId.of("Europe/London"), TimeZone.getTimeZone("Europe/London"));

        OffsetDateTime odt = DoubleConversions.toOffsetDateTime(d, conv);
        // London is UTC+0 in February 2020
        assertEquals(OffsetDateTime.of(2020, 2, 29, 12, 0, 0, 0, ZoneOffset.UTC), odt);
    }

    /* --------------------------------------------------------------------- *
     *  toTimestamp
     * --------------------------------------------------------------------- */
    @Test
    public void testToTimestampFromInstant() {
        Double d = 1609459200.123; // 2021‑01‑01T00:00:00.123Z
        Converter conv = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        Timestamp ts = DoubleConversions.toTimestamp(d, conv);
        assertEquals(Instant.ofEpochSecond(1609459200, 123_000_000), ts.toInstant());
    }

    /* --------------------------------------------------------------------- *
     *  toDuration
     * --------------------------------------------------------------------- */
    @Test
    public void testToDurationTypical() {
        // 90.5 seconds => 1 minute 30.5 seconds
        Double d = 90.5;
        Converter conv = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        Duration dur = DoubleConversions.toDuration(d, conv);
        assertEquals(90L, dur.getSeconds());
        assertEquals(500_000_000L, dur.getNano());
    }

    @Test
    public void testToDurationNegativeValue() {
        Double d = -30.25;
        Converter conv = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        Duration dur = DoubleConversions.toDuration(d, conv);
        // Duration can represent negative values
        assertEquals(-30L, dur.getSeconds());
        assertEquals(-250_000_000L, dur.getNano());
    }

    /* --------------------------------------------------------------------- *
     *  Helper assertions for nanosecond rounding edge cases
     * --------------------------------------------------------------------- */
    @Test
    public void testToInstantRoundingEdge() {
        // 1.9999999995 seconds should round up to 2 seconds, 0 nanos
        Double d = 1.9999999995;
        Converter conv = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        Instant instant = DoubleConversions.toInstant(d, conv);
        assertEquals(2L, instant.getEpochSecond());
        assertEquals(0L, instant.getNano());
    }

    @Test
    public void testToInstantRoundingDownEdge() {
        // 1.0000000004 seconds should round down to 1 second, 0 nanos
        Double d = 1.0000000004;
        Converter conv = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        Instant instant = DoubleConversions.toInstant(d, conv);
        assertEquals(1L, instant.getEpochSecond());
        assertEquals(0L, instant.getNano());
    }
}
