package com.cedarsoftware.util;

import org.junit.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;

public class DateUtilitiesTest {

    // ------------------------------------------------------------------------
    // Public methods in DateUtilities
    // ------------------------------------------------------------------------
    // 1. public static Date parseDate(String dateStr)
    // 2. public static ZonedDateTime parseDate(String dateStr, ZoneId defaultZoneId, boolean ensureDateTimeAlone)
    // ------------------------------------------------------------------------

    // ------------------------------
    // Basic functionality tests
    // ------------------------------

    @Test
    public void testParseDate_NullOrEmpty_ReturnsNull() {
        assertNull(DateUtilities.parseDate((String) null));
        assertNull(DateUtilities.parseDate(""));
        assertNull(DateUtilities.parseDate("   "));
    }

    @Test
    public void testParseDate_IsoDate_NoTime_DefaultZone() {
        // Use a known default zone to avoid system‑dependent results
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15", utc, true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals(utc, zdt.getZone());
    }

    @Test
    public void testParseDate_IsoDate_WithTime_Offset() {
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15 13:45:30+02:00", utc, true);
        // The offset +02:00 should be respected, not the default zone
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(13, zdt.getHour());
        assertEquals(45, zdt.getMinute());
        assertEquals(30, zdt.getSecond());
        assertEquals(ZoneId.of("GMT+02:00"), zdt.getZone());
    }

    @Test
    public void testParseDate_IsoDate_WithTime_Abbreviation() {
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15 08:00 EST", utc, true);
        // EST maps to America/New_York (UTC‑5 in winter)
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
        assertEquals(8, zdt.getHour());
    }

    @Test
    public void testParseDate_UnixEpochMilliseconds() {
        ZoneId utc = ZoneId.of("UTC");
        // 2022‑01‑01T00:00:00Z = 1640995200000 ms
        ZonedDateTime zdt = DateUtilities.parseDate("1640995200000", utc, true);
        assertEquals(2022, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals(utc, zdt.getZone());
    }

    @Test
    public void testParseDate_AlphaMonth_DayFirst() {
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime zdt = DateUtilities.parseDate("17th January 2024", utc, true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(17, zdt.getDayOfMonth());
    }

    @Test
    public void testParseDate_UnixStyle_WithDayOfWeek() {
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime zdt = DateUtilities.parseDate("Tue Jan 15 14:30:00 EST 2024", utc, true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(14, zdt.getHour());
        assertEquals(30, zdt.getMinute());
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
    }

    @Test
    public void testParseDate_ReturnsDate_FromStringVersion() {
        // Verify that the Date overload delegates correctly
        ZoneId utc = ZoneId.of("UTC");
        Date date = DateUtilities.parseDate("2024-01-15");
        // The Date should represent midnight UTC of that day
        Instant expected = ZonedDateTime.of(2024, 1, 15, 0, 0, 0, 0, utc).toInstant();
        assertEquals(Date.from(expected), date);
    }

    // ------------------------------
    // Edge case & exception tests
    // ------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_InvalidFormat_ThrowsException() {
        ZoneId utc = ZoneId.of("UTC");
        DateUtilities.parseDate("not-a-date", utc, true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_ExtraGarbage_WithEnsureTrue() {
        ZoneId utc = ZoneId.of("UTC");
        // Valid date followed by stray characters
        DateUtilities.parseDate("2024-01-15 abc", utc, true);
    }

    @Test
    public void testParseDate_ExtraGarbage_WithEnsureFalse() {
        ZoneId utc = ZoneId.of("UTC");
        // ensureDateTimeAlone = false should ignore trailing garbage
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15 abc", utc, false);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_MonthOutOfRange() {
        ZoneId utc = ZoneId.of("UTC");
        DateUtilities.parseDate("2024-13-01", utc, true); // month 13 invalid
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_DayOutOfRange() {
        ZoneId utc = ZoneId.of("UTC");
        DateUtilities.parseDate("2024-02-30", utc, true); // Feb 30 invalid
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_HourOutOfRange() {
        ZoneId utc = ZoneId.of("UTC");
        DateUtilities.parseDate("2024-01-01 25:00", utc, true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_MinuteOutOfRange() {
        ZoneId utc = ZoneId.of("UTC");
        DateUtilities.parseDate("2024-01-01 23:60", utc, true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_SecondOutOfRange() {
        ZoneId utc = ZoneId.of("UTC");
        DateUtilities.parseDate("2024-01-01 23:59:60", utc, true);
    }

    @Test
    public void testParseDate_TimezoneOffset_Z() {
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01 12:00:00Z", utc, true);
        assertEquals(ZoneId.of("GMT+00:00"), zdt.getZone());
        assertEquals(12, zdt.getHour());
    }

    @Test
    public void testParseDate_FractionalSeconds() {
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01 12:00:00.123456789", utc, true);
        // Fractional seconds are converted to nanoseconds
        assertEquals(123456789, zdt.getNano());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_NullDefaultZoneId() {
        // The API explicitly checks for null defaultZoneId
        DateUtilities.parseDate("2024-01-01", null, true);
    }

    // ------------------------------------------------------------------------
    // Helper method to compare two ZonedDateTime objects ignoring nanosecond differences
    // ------------------------------------------------------------------------
    private static void assertZonedDateTimeEquals(ZonedDateTime expected, ZonedDateTime actual) {
        assertEquals(expected.toInstant(), actual.toInstant());
        assertEquals(expected.getZone(), actual.getZone());
    }
}
