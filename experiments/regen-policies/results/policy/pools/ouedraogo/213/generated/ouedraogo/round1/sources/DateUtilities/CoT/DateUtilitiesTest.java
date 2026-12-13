package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.junit.Assert.*;

public class DateUtilitiesTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from DateUtilities
     * ---------------------------------------------------------------------- */
    // public static Date parseDate(String dateStr)
    // public static ZonedDateTime parseDate(String dateStr, ZoneId defaultZoneId, boolean ensureDateTimeAlone)

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testParseDate_NullOrEmpty_ReturnsNull() {
        assertNull(DateUtilities.parseDate((String) null));
        assertNull(DateUtilities.parseDate(""));
        assertNull(DateUtilities.parseDate("   "));
        assertNull(DateUtilities.parseDate(" \t \n "));
        // overload with explicit zone
        assertNull(DateUtilities.parseDate(null, ZoneId.of("UTC"), true));
        assertNull(DateUtilities.parseDate("", ZoneId.of("UTC"), true));
    }

    @Test
    public void testParseDate_EpochMillis() {
        // 1,600,000,000,000 ms = 2020-09-13T12:26:40Z
        String epochStr = "1600000000000";
        ZonedDateTime zdt = DateUtilities.parseDate(epochStr, ZoneId.of("UTC"), true);
        assertEquals(2020, zdt.getYear());
        assertEquals(9, zdt.getMonthValue());
        assertEquals(13, zdt.getDayOfMonth());
        assertEquals(12, zdt.getHour());
        assertEquals(26, zdt.getMinute());
        assertEquals(40, zdt.getSecond());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());

        // also test the Date overload (system default may differ, so use UTC zone for comparison)
        Date date = DateUtilities.parseDate(epochStr);
        assertEquals(zdt.toInstant().toEpochMilli(), date.getTime());
    }

    @Test
    public void testParseDate_ISODateWithoutTime() {
        ZonedDateTime zdt = DateUtilities.parseDate("2023-12-31", ZoneId.of("UTC"), true);
        assertEquals(2023, zdt.getYear());
        assertEquals(12, zdt.getMonthValue());
        assertEquals(31, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    @Test
    public void testParseDate_ISODateWithTimeAndOffset() {
        // 2023-12-31T15:45:30+02:00 should be 13:45:30 UTC
        ZonedDateTime zdt = DateUtilities.parseDate("2023-12-31T15:45:30+02:00", ZoneId.of("UTC"), true);
        assertEquals(2023, zdt.getYear());
        assertEquals(12, zdt.getMonthValue());
        assertEquals(31, zdt.getDayOfMonth());
        assertEquals(15, zdt.getHour());
        assertEquals(45, zdt.getMinute());
        assertEquals(30, zdt.getSecond());
        assertEquals(ZoneId.of("GMT+02:00"), zdt.getZone()); // offset zone
    }

    @Test
    public void testParseDate_AlphaMonthFormat() {
        // "Jan 5th, 2024 08:30"
        ZonedDateTime zdt = DateUtilities.parseDate("Jan 5th, 2024 08:30", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(5, zdt.getDayOfMonth());
        assertEquals(8, zdt.getHour());
        assertEquals(30, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    @Test
    public void testParseDate_UnixStyle() {
        // "Tue Jan 15 14:30:00 EST 2024"
        ZonedDateTime zdt = DateUtilities.parseDate("Tue Jan 15 14:30:00 EST 2024", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(14, zdt.getHour());
        assertEquals(30, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        // EST maps to America/New_York (UTC‑05:00 in winter)
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
    }

    @Test
    public void testParseDate_TimeZoneAbbreviation() {
        // "2024-03-10 12:00 PST" -> PST maps to America/Los_Angeles (UTC‑08:00)
        ZonedDateTime zdt = DateUtilities.parseDate("2024-03-10 12:00 PST", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(3, zdt.getMonthValue());
        assertEquals(10, zdt.getDayOfMonth());
        assertEquals(12, zdt.getHour());
        assertEquals(ZoneId.of("America/Los_Angeles"), zdt.getZone());
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_InvalidTimeZoneStrictThrows() {
        // "2024-01-01 10:00 XYZ" – XYZ is unknown; strict mode should re‑throw
        DateUtilities.parseDate("2024-01-01 10:00 XYZ", ZoneId.of("UTC"), true);
    }

    @Test
    public void testParseDate_InvalidTimeZoneNonStrictIgnores() {
        // Same unknown TZ but non‑strict – should fall back to default zone (UTC)
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01 10:00 XYZ", ZoneId.of("UTC"), false);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(10, zdt.getHour());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_HourOutOfRangeThrows() {
        // Hour 25 is invalid
        DateUtilities.parseDate("2024-01-01 25:00", ZoneId.of("UTC"), true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_MinuteOutOfRangeThrows() {
        // Minute 61 is invalid
        DateUtilities.parseDate("2024-01-01 12:61", ZoneId.of("UTC"), true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_SecondOutOfRangeThrows() {
        // Second 70 is invalid
        DateUtilities.parseDate("2024-01-01 12:30:70", ZoneId.of("UTC"), true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_MonthOutOfRangeThrows() {
        // Month 13 (numeric style)
        DateUtilities.parseDate("2024-13-01", ZoneId.of("UTC"), true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_DayOutOfRangeThrows() {
        // Day 32
        DateUtilities.parseDate("2024-12-32", ZoneId.of("UTC"), true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_TimeZoneWithoutTimeThrows() {
        // Date followed by a zone but no time component – should be rejected
        DateUtilities.parseDate("2024-12-01GMT", ZoneId.of("UTC"), true);
    }

    @Test
    public void testParseDate_EnsureDateTimeAloneDetectsGarbage() {
        try {
            DateUtilities.parseDate("2024-01-01 extra", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException due to extra garbage");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Issue parsing date-time"));
        }
    }

    @Test
    public void testParseDate_NonStrictIgnoresGarbage() {
        // Non‑strict mode should ignore trailing garbage and still parse the date
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01 extra", ZoneId.of("UTC"), false);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
    }

    /* ----------------------------------------------------------------------
     *  Additional sanity checks for internal helpers via public API
     * ---------------------------------------------------------------------- */

    @Test
    public void testParseDate_FractionalSeconds() {
        // "2024-01-01 12:34:56.123" – fraction should be converted to nanos
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01 12:34:56.123", ZoneId.of("UTC"), true);
        assertEquals(12, zdt.getHour());
        assertEquals(34, zdt.getMinute());
        assertEquals(56, zdt.getSecond());
        // 0.123 seconds = 123,000,000 nanos
        assertEquals(123_000_000, zdt.getNano());
    }

    @Test
    public void testParseDate_OffsetWithoutColon() {
        // Offset in +HHmm format
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01T10:00+0200", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("GMT+02:00"), zdt.getZone());
        assertEquals(10, zdt.getHour());
    }

    @Test
    public void testParseDate_GMTExplicit() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01 GMT", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("Etc/GMT"), zdt.getZone());
    }
}
