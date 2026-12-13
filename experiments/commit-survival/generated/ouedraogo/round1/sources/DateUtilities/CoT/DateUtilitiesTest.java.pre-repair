package com.cedarsoftware.util;

import org.junit.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DateUtilitiesTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from DateUtilities
     * ----------------------------------------------------------------------
     *  public static Date parseDate(String dateStr)
     *  public static ZonedDateTime parseDate(String dateStr, ZoneId defaultZoneId, boolean ensureDateTimeAlone)
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testParseDate_NullOrEmpty_ReturnsNull() {
        assertNull(DateUtilities.parseDate(null));
        assertNull(DateUtilities.parseDate(""));
        assertNull(DateUtilities.parseDate("   "));
    }

    @Test
    public void testParseDate_EpochMillis_ReturnsCorrectInstant() {
        // 0 milliseconds = epoch start
        Date epoch = DateUtilities.parseDate("0");
        assertEquals(0L, epoch.getTime());

        // A known timestamp: 2023-01-01T00:00:00Z = 1672531200000 ms
        Date known = DateUtilities.parseDate("1672531200000");
        assertEquals(1672531200000L, known.getTime());
    }

    @Test
    public void testParseDate_IsoDate_yyyyMMdd_NoTime() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-03-15", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(3, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    @Test
    public void testParseDate_IsoDate_mmddyyyy_WithTimeAndOffset() {
        // Format: 03/15/2024 13:45:30+02:00
        String input = "03/15/2024 13:45:30+02:00";
        ZonedDateTime zdt = DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(3, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(13, zdt.getHour());
        assertEquals(45, zdt.getMinute());
        assertEquals(30, zdt.getSecond());
        assertEquals(ZoneId.ofOffset("GMT", java.time.ZoneOffset.ofHours(2)), zdt.getZone());
    }

    @Test
    public void testParseDate_AlphaMonth_WithOrdinalAndComma() {
        // "January 6th, 2024"
        ZonedDateTime zdt = DateUtilities.parseDate("January 6th, 2024", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(6, zdt.getDayOfMonth());
    }

    @Test
    public void testParseDate_UnixStyle_WithDayOfWeekAndZoneAbbreviation() {
        // "Sat Jan 6 11:06:10 EST 2024"
        ZonedDateTime zdt = DateUtilities.parseDate("Sat Jan 6 11:06:10 EST 2024", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(6, zdt.getDayOfMonth());
        assertEquals(11, zdt.getHour());
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone()); // EST maps to America/New_York
    }

    @Test
    public void testParseDate_TimeOnly_UsesDefaultZone() {
        // Time appears before date: "13:30 2024-04-01"
        ZonedDateTime zdt = DateUtilities.parseDate("13:30 2024-04-01", ZoneId.of("Europe/Paris"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(4, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(13, zdt.getHour());
        assertEquals(30, zdt.getMinute());
        assertEquals(ZoneId.of("Europe/Paris"), zdt.getZone());
    }

    @Test
    public void testParseDate_NamedZone_WithBrackets() {
        // Zone name in brackets: "2024-01-01T00:00[America/New_York]"
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01T00:00[America/New_York]", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
    }

    /* ----------------------------------------------------------------------
     *  Edge case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_InvalidFormat_ThrowsException() {
        DateUtilities.parseDate("not-a-date", ZoneId.of("UTC"), true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_MonthOutOfRange_ThrowsException() {
        // month 13 is invalid
        DateUtilities.parseDate("2024-13-01", ZoneId.of("UTC"), true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_DayOutOfRange_ThrowsException() {
        // day 0 is invalid
        DateUtilities.parseDate("2024-04-00", ZoneId.of("UTC"), true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_HourOutOfRange_ThrowsException() {
        // hour 24 is invalid
        DateUtilities.parseDate("2024-04-01 24:00", ZoneId.of("UTC"), true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_MinuteOutOfRange_ThrowsException() {
        // minute 60 is invalid
        DateUtilities.parseDate("2024-04-01 23:60", ZoneId.of("UTC"), true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_SecondOutOfRange_ThrowsException() {
        // second 60 is invalid
        DateUtilities.parseDate("2024-04-01 23:59:60", ZoneId.of("UTC"), true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_UnknownZoneAbbreviation_ThrowsException() {
        // "XYZ" is not a known abbreviation nor a valid ZoneId
        DateUtilities.parseDate("2024-01-01 XYZ", ZoneId.of("UTC"), true);
    }

    @Test
    public void testParseDate_EnsureDateTimeAlone_WithExtraGarbage_ThrowsException() {
        try {
            DateUtilities.parseDate("2024-01-01 extra", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException due to extra garbage");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Issue parsing date-time"));
        }
    }

    @Test
    public void testParseDate_EnsureDateTimeAlone_WithGarbageAllowed() {
        // ensureDateTimeAlone = false should ignore trailing garbage
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01 extra", ZoneId.of("UTC"), false);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
    }

    @Test
    public void testParseDate_TimezoneOffset_WithShortForm() {
        // Short offset "+02"
        ZonedDateTime zdt = DateUtilities.parseDate("2024-05-10 12:00+02", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.ofOffset("GMT", java.time.ZoneOffset.ofHours(2)), zdt.getZone());
    }

    @Test
    public void testParseDate_TimezoneOffset_WithZ() {
        // Z stands for UTC
        ZonedDateTime zdt = DateUtilities.parseDate("2024-05-10T12:00Z", ZoneId.of("Europe/Paris"), true);
        assertEquals(ZoneId.of("Z"), zdt.getZone()); // ZoneId.of("Z") resolves to UTC
    }

    @Test
    public void testParseDate_FractionalSeconds_ConvertedToNanos() {
        // 12:34:56.789 => 789,000,000 nanos
        ZonedDateTime zdt = DateUtilities.parseDate("2024-06-01 12:34:56.789", ZoneId.of("UTC"), true);
        assertEquals(12, zdt.getHour());
        assertEquals(34, zdt.getMinute());
        assertEquals(56, zdt.getSecond());
        assertEquals(789_000_000, zdt.getNano());
    }

    @Test
    public void testParseDate_DefaultZoneUsedWhenNoTZ() {
        // No timezone supplied, default should be used
        ZoneId defaultZone = ZoneId.of("America/Los_Angeles");
        ZonedDateTime zdt = DateUtilities.parseDate("2024-07-04 08:00", defaultZone, true);
        assertEquals(defaultZone, zdt.getZone());
    }

    @Test
    public void testParseDate_ParseDate_StringVersionMatchesDateVersion() {
        // Ensure that parseDate(String) and parseDate(String, ZoneId, true) give equivalent instant
        String input = "2024-08-15 14:30";
        Date date = DateUtilities.parseDate(input);
        ZonedDateTime zdt = DateUtilities.parseDate(input, ZoneId.systemDefault(), true);
        assertEquals(date.toInstant(), zdt.toInstant());
    }
}
