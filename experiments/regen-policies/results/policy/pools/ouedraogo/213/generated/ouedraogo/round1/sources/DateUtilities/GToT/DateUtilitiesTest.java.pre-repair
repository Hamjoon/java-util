package com.cedarsoftware.util;

import org.junit.BeforeClass;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class DateUtilitiesTest {

    /** Ensure a deterministic default time‑zone for tests that call the
     *  single‑argument {@code parseDate(String)} method. */
    @BeforeClass
    public static void setUpClass() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    /* --------------------------------------------------------------------- */
    /*  Public API list (for reference)                                      */
    /* --------------------------------------------------------------------- */
    // public static Date parseDate(String dateStr)
    // public static ZonedDateTime parseDate(String dateStr, ZoneId defaultZoneId, boolean ensureDateTimeAlone)

    /* --------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void parseDate_nullOrEmpty_returnsNull() {
        assertNull(DateUtilities.parseDate(null));
        assertNull(DateUtilities.parseDate(""));
        assertNull(DateUtilities.parseDate("   "));
    }

    @Test
    public void parseDate_epochMillis_returnsCorrectInstant() {
        long epoch = 1_640_995_200_000L; // 2022‑01‑01T00:00:00Z
        ZonedDateTime zdt = DateUtilities.parseDate(String.valueOf(epoch),
                ZoneId.of("UTC"), true);
        assertEquals(2022, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    @Test
    public void parseDate_isoDateWithoutTime_returnsMidnight() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-03-15",
                ZoneId.of("America/New_York"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(3, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
    }

    @Test
    public void parseDate_isoDateWithTimeAndOffset() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-03-15T13:45:30+02:00",
                ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(3, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(13, zdt.getHour());
        assertEquals(45, zdt.getMinute());
        assertEquals(30, zdt.getSecond());
        assertEquals(ZoneId.of("GMT+02:00"), zdt.getZone());
    }

    @Test
    public void parseDate_alphaMonthPattern_returnsCorrectDate() {
        ZonedDateTime zdt = DateUtilities.parseDate("Jan 5th, 2024 09:15",
                ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(5, zdt.getDayOfMonth());
        assertEquals(9, zdt.getHour());
        assertEquals(15, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
    }

    @Test
    public void parseDate_unixStyleWithAbbreviation() {
        ZonedDateTime zdt = DateUtilities.parseDate(
                "Sat Jan 6 11:06:10 EST 2024",
                ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(6, zdt.getDayOfMonth());
        assertEquals(11, zdt.getHour());
        assertEquals(6, zdt.getMinute());
        assertEquals(10, zdt.getSecond());
        // EST maps to America/New_York (UTC‑05:00 in winter)
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
    }

    @Test
    public void parseDate_fractionalSeconds_convertedToNanos() {
        ZonedDateTime zdt = DateUtilities.parseDate(
                "2024-04-01T12:30:45.123456",
                ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(4, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(12, zdt.getHour());
        assertEquals(30, zdt.getMinute());
        assertEquals(45, zdt.getSecond());
        // 0.123456 seconds = 123_456_000 nanoseconds
        assertEquals(123_456_000, zdt.getNano());
    }

    @Test
    public void parseDate_singleArgumentUsesSystemDefaultZone() {
        // System default was set to UTC in @BeforeClass
        Date date = DateUtilities.parseDate("2024-01-01T00:00:00");
        assertNotNull(date);
        // Convert back to instant for easy comparison
        ZonedDateTime zdt = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case & exception tests                                          */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void parseDate_timeZoneWithoutTime_throws() {
        // Time zone appears but no time component – should trigger exception
        DateUtilities.parseDate("2024-01-01+02:00", ZoneId.of("UTC"), true);
    }

    @Test
    public void parseDate_invalidMonth_throws() {
        try {
            DateUtilities.parseDate("2024-13-01", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for month 13");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Month must be between 1 and 12"));
        }
    }

    @Test
    public void parseDate_invalidDay_throws() {
        try {
            DateUtilities.parseDate("2024-02-30", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for day 30 in February");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Day must be between 1 and 31"));
        }
    }

    @Test
    public void parseDate_invalidHour_throws() {
        try {
            DateUtilities.parseDate("2024-01-01T25:00", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for hour 25");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Hour must be between 0 and 23"));
        }
    }

    @Test
    public void parseDate_invalidMinute_throws() {
        try {
            DateUtilities.parseDate("2024-01-01T23:60", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for minute 60");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Minute must be between 0 and 59"));
        }
    }

    @Test
    public void parseDate_invalidSecond_throws() {
        try {
            DateUtilities.parseDate("2024-01-01T23:59:60", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for second 60");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Second must be between 0 and 59"));
        }
    }

    @Test
    public void parseDate_unknownAbbreviation_strictMode_throws() {
        try {
            DateUtilities.parseDate("2024-01-01 12:00 XYZ", ZoneId.of("UTC"), true);
            fail("Expected exception for unknown timezone abbreviation");
        } catch (Exception e) {
            // The underlying exception is from ZoneId.of when abbreviation is not mapped.
            assertTrue(e.getMessage().contains("XYZ"));
        }
    }

    @Test
    public void parseDate_unknownAbbreviation_lenientMode_defaults() {
        ZonedDateTime zdt = DateUtilities.parseDate(
                "2024-01-01 12:00 XYZ",
                ZoneId.of("America/New_York"), false);
        // Should fall back to the supplied default zone
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
        assertEquals(12, zdt.getHour());
    }

    @Test
    public void parseDate_extraGarbage_strictMode_throws() {
        try {
            DateUtilities.parseDate("2024-01-01 12:00 extra", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for extra garbage");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("other characters present"));
        }
    }

    @Test
    public void parseDate_extraGarbage_lenientMode_ignoresGarbage() {
        ZonedDateTime zdt = DateUtilities.parseDate(
                "2024-01-01 12:00 extra",
                ZoneId.of("UTC"), false);
        // Garbage is ignored; date & time are parsed correctly.
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(12, zdt.getHour());
        assertEquals(0, zdt.getMinute());
    }

    @Test
    public void getTimeZone_gmtKeyword_mapsToEtcGmt() {
        // Directly exercising the private static method via reflection is unnecessary.
        // Instead we verify the public behaviour that uses it.
        ZonedDateTime zdt = DateUtilities.parseDate(
                "2024-01-01 00:00 GMT",
                ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("Etc/GMT"), zdt.getZone());
    }

    @Test
    public void getTimeZone_offsetParsing() {
        ZonedDateTime zdt = DateUtilities.parseDate(
                "2024-01-01T10:00-05:00",
                ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("GMT-05:00"), zdt.getZone());
    }

    @Test
    public void getTimeZone_bracketedNamedZone() {
        ZonedDateTime zdt = DateUtilities.parseDate(
                "2024-01-01T10:00[Europe/Paris]",
                ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("Europe/Paris"), zdt.getZone());
    }

    @Test
    public void parseDate_withBracketedZoneAndOffset() {
        ZonedDateTime zdt = DateUtilities.parseDate(
                "2024-01-01T10:00+01:00[Europe/Paris]",
                ZoneId.of("UTC"), true);
        // Offset part wins because it is parsed first; zone name is ignored afterwards.
        assertEquals(ZoneId.of("GMT+01:00"), zdt.getZone());
    }
}
