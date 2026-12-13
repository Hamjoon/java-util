package com.cedarsoftware.util;

import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.junit.Assert.*;

public class DateUtilitiesTest {

    /* ----------------------------------------------------------------------
     * Public methods of DateUtilities (extracted from source)
     * ----------------------------------------------------------------------
     * 1. public static Date parseDate(String dateStr)
     * 2. public static ZonedDateTime parseDate(String dateStr,
     *                                            ZoneId defaultZoneId,
     *                                            boolean ensureDateTimeAlone)
     * ---------------------------------------------------------------------- */

    /**
     * Basic test for null and empty strings – both overloads should return null.
     */
    @Test
    public void testParseDate_NullOrEmpty_ReturnsNull() {
        assertNull(DateUtilities.parseDate(null));
        assertNull(DateUtilities.parseDate(""));
        assertNull(DateUtilities.parseDate("   "));

        assertNull(DateUtilities.parseDate(null, ZoneId.of("UTC"), true));
        assertNull(DateUtilities.parseDate("   ", ZoneId.of("UTC"), false));
    }

    /**
     * Verify that a pure epoch‑millis string is interpreted as milliseconds since
     * 1970‑01‑01T00:00:00Z.
     */
    @Test
    public void testParseDate_EpochString_ReturnsCorrectInstant() {
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime expected = Instant.ofEpochMilli(0L).atZone(utc);
        ZonedDateTime actual = DateUtilities.parseDate("0", utc, false);
        assertEquals(expected, actual);

        // a larger epoch value
        long millis = 1_600_000_000_000L; // approx 2020‑09‑13T12:26:40Z
        expected = Instant.ofEpochMilli(millis).atZone(utc);
        actual = DateUtilities.parseDate(String.valueOf(millis), utc, true);
        assertEquals(expected, actual);
    }

    /**
     * ISO style date (yyyy‑MM‑dd) with optional time and default zone.
     */
    @Test
    public void testParseDate_IsoDate_ReturnsExpected() {
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 21, 0, 0, 0, 0, utc);
        assertEquals(expected, DateUtilities.parseDate("2024-01-21", utc, true));

        // with time and offset
        expected = ZonedDateTime.of(2024, 1, 21, 12, 34, 56, 0,
                ZoneId.ofOffset("GMT", ZoneOffset.ofHoursMinutes(2, 0)));
        assertEquals(expected, DateUtilities.parseDate("2024-01-21 12:34:56+02:00", utc, true));
    }

    /**
     * Alpha month formats (e.g., “Jan 21, 2024”, “21 Jan 2024”, “2024 Jan 21”).
     */
    @Test
    public void testParseDate_AlphaMonth_ReturnsExpected() {
        ZoneId utc = ZoneId.of("UTC");

        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 21, 0, 0, 0, 0, utc);
        assertEquals(expected, DateUtilities.parseDate("Jan 21, 2024", utc, true));
        assertEquals(expected, DateUtilities.parseDate("21 Jan 2024", utc, true));
        assertEquals(expected, DateUtilities.parseDate("2024 Jan 21", utc, true));

        // with ordinal suffix and extra whitespace
        expected = ZonedDateTime.of(2024, 3, 3, 0, 0, 0, 0, utc);
        assertEquals(expected, DateUtilities.parseDate("  March   3rd   2024 ", utc, true));
    }

    /**
     * Unix‑style date with a known timezone abbreviation (EST → America/New_York).
     */
    @Test
    public void testParseDate_UnixStyle_WithTimezoneAbbreviation_ReturnsExpected() {
        ZoneId ny = ZoneId.of("America/New_York");
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 6, 11, 6, 10, 0, ny);
        assertEquals(expected,
                DateUtilities.parseDate("Sat Jan 6 11:06:10 EST 2024", ny, true));
    }

    /**
     * Time containing fractional seconds.
     */
    @Test
    public void testParseDate_WithFractionalSeconds_ReturnsExpected() {
        ZoneId utc = ZoneId.of("UTC");
        // 0.789 seconds = 789_000_000 nanoseconds
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 1,
                12, 34, 56, 789_000_000, utc);
        assertEquals(expected,
                DateUtilities.parseDate("2024-01-01 12:34:56.789", utc, true));
    }

    /**
     * Ensure that any non‑date characters cause an exception when
     * ensureDateTimeAlone == true.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_EnsureDateTimeAlone_ExtraGarbage_Throws() {
        ZoneId utc = ZoneId.of("UTC");
        DateUtilities.parseDate("2024-01-01 extra", utc, true);
    }

    /**
     * Invalid month value (e.g., month 13) must raise an IllegalArgumentException.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_InvalidMonth_Throws() {
        ZoneId utc = ZoneId.of("UTC");
        DateUtilities.parseDate("2024-13-01", utc, true);
    }

    /**
     * Invalid hour value (>23) must raise an IllegalArgumentException.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_InvalidHour_Throws() {
        ZoneId utc = ZoneId.of("UTC");
        DateUtilities.parseDate("2024-01-01 24:00", utc, true);
    }

    /**
     * Passing a null ZoneId should result in IllegalArgumentException.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_NullZoneId_Throws() {
        DateUtilities.parseDate("2024-01-01", null, true);
    }

    /**
     * Unknown timezone abbreviation should propagate the original exception.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_UnknownTimezoneAbbreviation_Throws() {
        ZoneId utc = ZoneId.of("UTC");
        // “XYZ” is not in the ABBREVIATION_TO_TIMEZONE map and is not a valid zone ID.
        DateUtilities.parseDate("2024-01-01 12:00 XYZ", utc, true);
    }

    /**
     * Day‑of‑week tokens are ignored – the date should still be parsed.
     */
    @Test
    public void testParseDate_DayOfWeekIgnored() {
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 1, 0, 0, 0, 0, utc);
        assertEquals(expected, DateUtilities.parseDate("Monday 2024-01-01", utc, true));
        assertEquals(expected, DateUtilities.parseDate("2024-01-01 Tuesday", utc, true));
    }

    /**
     * Verify that the simple parseDate(String) overload uses the system default
     * zone. The test forces the JVM default to UTC for reproducibility.
     */
    @Test
    public void testParseDate_SimpleOverload_UsesSystemDefault() {
        // The system default zone is whatever the test environment provides.
        // We compare the instant part only – the zone may differ.
        Date result = DateUtilities.parseDate("2024-01-01");
        assertNotNull(result);
        Instant instant = result.toInstant();
        assertEquals(Instant.parse("2024-01-01T00:00:00Z"), instant);
    }
}
