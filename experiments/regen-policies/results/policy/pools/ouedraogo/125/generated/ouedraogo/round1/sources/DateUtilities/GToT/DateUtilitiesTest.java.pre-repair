package com.cedarsoftware.util;

import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;

public class DateUtilitiesTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from DateUtilities
     * ----------------------------------------------------------------------
     *   public static Date parseDate(String dateStr)
     *   public static ZonedDateTime parseDate(String dateStr, ZoneId defaultZoneId, boolean ensureDateTimeAlone)
     * ---------------------------------------------------------------------- */

    /*** Basic functional tests ***/

    @Test
    public void testParseDate_NullInput_ReturnsNull() {
        assertNull(DateUtilities.parseDate(null));
    }

    @Test
    public void testParseDate_EmptyString_ReturnsNull() {
        assertNull(DateUtilities.parseDate(""));
        assertNull(DateUtilities.parseDate("   "));
    }

    @Test
    public void testParseDate_EpochMillis_String() {
        // "0" = 1970‑01‑01T00:00:00Z
        ZonedDateTime zdt = DateUtilities.parseDate("0", ZoneId.of("UTC"), true);
        assertEquals(1970, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    @Test
    public void testParseDate_IsoDate_NoTime() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    @Test
    public void testParseDate_IsoDate_WithTime() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15 13:45:30", ZoneId.of("UTC"), true);
        assertEquals(13, zdt.getHour());
        assertEquals(45, zdt.getMinute());
        assertEquals(30, zdt.getSecond());
        assertEquals(0, zdt.getNano());
    }

    @Test
    public void testParseDate_WithOffset() {
        // Offset +02:00 should produce a zone with offset +02:00
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15 12:00 +02:00", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.ofOffset("GMT", java.time.ZoneOffset.ofHours(2)), zdt.getZone());
        assertEquals(12, zdt.getHour());
    }

    @Test
    public void testParseDate_WithAbbreviation_EST() {
        // EST maps to America/New_York (UTC‑05:00 in winter)
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15 12:00 EST", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
        assertEquals(12, zdt.getHour());
        // Verify the offset is -05:00
        assertEquals(java.time.ZoneOffset.ofHours(-5), zdt.getOffset());
    }

    @Test
    public void testParseDate_FractionalSeconds() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15 12:00:00.123", ZoneId.of("UTC"), true);
        assertEquals(0, zdt.getSecond());
        assertEquals(123_000_000, zdt.getNano());
    }

    @Test
    public void testParseDate_EnsureDateTimeAlone_ExtraGarbage_Throws() {
        try {
            DateUtilities.parseDate("2024-01-15 abc", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException due to extra garbage");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Issue parsing date-time"));
        }
    }

    @Test
    public void testParseDate_EnsureDateTimeAlone_False_IgnoresGarbage() {
        // When ensureDateTimeAlone is false, extra text should be ignored
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15 abc", ZoneId.of("UTC"), false);
        assertNotNull(zdt);
        assertEquals(2024, zdt.getYear());
    }

    /*** Edge‑case & exception tests ***/

    @Test
    public void testParseDate_InvalidMonth_Throws() {
        try {
            DateUtilities.parseDate("2024-13-01", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for month out of range");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Month must be between 1 and 12"));
        }
    }

    @Test
    public void testParseDate_InvalidDay_Throws() {
        try {
            DateUtilities.parseDate("2024-02-30", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for day out of range");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Day must be between 1 and 31"));
        }
    }

    @Test
    public void testParseDate_HourOutOfRange_Throws() {
        try {
            DateUtilities.parseDate("2024-01-15 24:00", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for hour out of range");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Hour must be between 0 and 23"));
        }
    }

    @Test
    public void testParseDate_MinuteOutOfRange_Throws() {
        try {
            DateUtilities.parseDate("2024-01-15 23:60", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for minute out of range");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Minute must be between 0 and 59"));
        }
    }

    @Test
    public void testParseDate_SecondOutOfRange_Throws() {
        try {
            DateUtilities.parseDate("2024-01-15 23:59:60", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for second out of range");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Second must be between 0 and 59"));
        }
    }

    @Test
    public void testParseDate_NullZoneId_Throws() {
        try {
            DateUtilities.parseDate("2024-01-15", null, true);
            fail("Expected IllegalArgumentException for null ZoneId");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("ZoneId cannot be null"));
        }
    }

    @Test
    public void testParseDate_UnixStyle_WithDayOfWeek() {
        // Example: "Tue Jan 15 12:00:00 EST 2024"
        ZonedDateTime zdt = DateUtilities.parseDate("Tue Jan 15 12:00:00 EST 2024", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(12, zdt.getHour());
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
    }

    @Test
    public void testParseDate_AlphaMonth_DayFirst() {
        ZonedDateTime zdt = DateUtilities.parseDate("15th January 2024", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
    }

    @Test
    public void testParseDate_AlphaMonth_YearFirst() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024 January 15th", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
    }

    @Test
    public void testParseDate_AlphaMonth_MonthFirst_WithComma() {
        ZonedDateTime zdt = DateUtilities.parseDate("January 15, 2024", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
    }

    @Test
    public void testParseDate_EpochMillis_LongValue() {
        // 1,640,995,200,000 ms = 2022‑01‑01T00:00:00Z
        ZonedDateTime zdt = DateUtilities.parseDate("1640995200000", ZoneId.of("UTC"), true);
        assertEquals(2022, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
    }

    @Test
    public void testParseDate_UsingOriginalParseDate(String ignored) {
        // Verify that the convenience overload returning java.util.Date works and matches the ZonedDateTime version.
        ZoneId utc = ZoneId.of("UTC");
        String src = "2024-03-10 08:20:15";
        Date date = DateUtilities.parseDate(src);
        ZonedDateTime zdt = DateUtilities.parseDate(src, utc, true);
        assertEquals(Instant.ofEpochMilli(date.getTime()), zdt.toInstant());
    }
}
