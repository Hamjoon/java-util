package com.cedarsoftware.util;

import org.junit.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Date;

import static org.junit.Assert.*;

public class DateUtilitiesTest {

    /* ----------------------------------------------------------------------
     *  Basic null / empty handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testParseDate_NullOrEmpty_returnsNull() {
        assertNull(DateUtilities.parseDate((String) null));
        assertNull(DateUtilities.parseDate(""));
        assertNull(DateUtilities.parseDate("   "));
        assertNull(DateUtilities.parseDate(null, ZoneId.of("UTC"), true));
        assertNull(DateUtilities.parseDate("   ", ZoneId.of("UTC"), true));
    }

    /* ----------------------------------------------------------------------
     *  Unix epoch milliseconds handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testParseDate_EpochMillis_parsesCorrectly() {
        long epochMillis = 1_640_995_200_000L; // 2022-01-01T00:00:00Z
        ZonedDateTime zdt = DateUtilities.parseDate(String.valueOf(epochMillis),
                                                    ZoneId.of("America/New_York"),
                                                    true);
        // The epoch is interpreted first, then the default zone is applied.
        assertEquals(2022, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());

        // The Date version should give the same instant.
        Date date = DateUtilities.parseDate(String.valueOf(epochMillis));
        assertEquals(Instant.ofEpochMilli(epochMillis), date.toInstant());
    }

    /* ----------------------------------------------------------------------
     *  ISO style date (yyyy/MM/dd) with optional time and default zone
     * ---------------------------------------------------------------------- */
    @Test
    public void testParseDate_ISODate_withTimeAndDefaultZone() {
        String input = "2024-02-15 13:45:30";
        ZoneId defaultZone = ZoneId.of("Europe/London");
        ZonedDateTime zdt = DateUtilities.parseDate(input, defaultZone, true);

        assertEquals(2024, zdt.getYear());
        assertEquals(2, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(13, zdt.getHour());
        assertEquals(45, zdt.getMinute());
        assertEquals(30, zdt.getSecond());
        assertEquals(defaultZone, zdt.getZone());
    }

    /* ----------------------------------------------------------------------
     *  Alpha month formats (e.g., "Jan 21st, 2024")
     * ---------------------------------------------------------------------- */
    @Test
    public void testParseDate_AlphaMonthFormats() {
        // Month first
        ZonedDateTime z1 = DateUtilities.parseDate("Jan 21st, 2024", ZoneId.of("UTC"), true);
        assertEquals(2024, z1.getYear());
        assertEquals(1, z1.getMonthValue());
        assertEquals(21, z1.getDayOfMonth());

        // Day first
        ZonedDateTime z2 = DateUtilities.parseDate("21st Jan 2024", ZoneId.of("UTC"), true);
        assertEquals(2024, z2.getYear());
        assertEquals(1, z2.getMonthValue());
        assertEquals(21, z2.getDayOfMonth());

        // Year first
        ZonedDateTime z3 = DateUtilities.parseDate("2024 Jan 21st", ZoneId.of("UTC"), true);
        assertEquals(2024, z3.getYear());
        assertEquals(1, z3.getMonthValue());
        assertEquals(21, z3.getDayOfMonth());
    }

    /* ----------------------------------------------------------------------
     *  Unix style date (e.g., "Tue Jan 15 14:30:00 EST 2024")
     * ---------------------------------------------------------------------- */
    @Test
    public void testParseDate_UnixStyle_withAbbreviation() {
        String input = "Tue Jan 15 14:30:00 EST 2024";
        ZonedDateTime zdt = DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
        // EST maps to America/New_York per the static map.
        ZoneId expectedZone = ZoneId.of("America/New_York");
        assertEquals(expectedZone, zdt.getZone());
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(14, zdt.getHour());
        assertEquals(30, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
    }

    /* ----------------------------------------------------------------------
     *  Time with offset (+02:00) and with named zone ([Europe/Paris])
     * ---------------------------------------------------------------------- */
    @Test
    public void testParseDate_TimeWithOffsetAndNamedZone() {
        // Offset
        ZonedDateTime offsetZdt = DateUtilities.parseDate("2024-03-01 12:00+02:00", ZoneId.of("UTC"), true);
        assertEquals(ZoneOffset.ofHours(2), offsetZdt.getOffset());

        // Named zone with brackets
        ZonedDateTime namedZdt = DateUtilities.parseDate("2024-03-01 12:00 [Europe/Paris]",
                                                          ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("Europe/Paris"), namedZdt.getZone());
    }

    /* ----------------------------------------------------------------------
     *  Fractional seconds handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testParseDate_FractionalSeconds() {
        String input = "2024-04-05 10:15:30.123456";
        ZonedDateTime zdt = DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
        assertEquals(10, zdt.getHour());
        assertEquals(15, zdt.getMinute());
        assertEquals(30, zdt.getSecond());
        // 0.123456 seconds = 123456000 nanoseconds
        assertEquals(123_456_000, zdt.getNano());
    }

    /* ----------------------------------------------------------------------
     *  ensureDateTimeAlone = true should reject extra garbage
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_EnsureAlone_RejectsGarbage() {
        // Extra text after a valid date/time should cause an exception when ensureDateTimeAlone=true
        DateUtilities.parseDate("2024-01-01 00:00:00 extra", ZoneId.of("UTC"), true);
    }

    /* ----------------------------------------------------------------------
     *  Invalid month (e.g., month = 13) should throw IllegalArgumentException
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_InvalidMonth_throws() {
        DateUtilities.parseDate("2024-13-01", ZoneId.of("UTC"), true);
    }

    /* ----------------------------------------------------------------------
     *  Invalid hour (e.g., 25) should throw IllegalArgumentException
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_InvalidHour_throws() {
        DateUtilities.parseDate("2024-01-01 25:00", ZoneId.of("UTC"), true);
    }

    /* ----------------------------------------------------------------------
     *  When no timezone is supplied, defaultZoneId is used
     * ---------------------------------------------------------------------- */
    @Test
    public void testParseDate_DefaultZoneWhenNoTZ() {
        ZoneId defaultZone = ZoneId.of("Asia/Tokyo");
        ZonedDateTime zdt = DateUtilities.parseDate("2024-06-01", defaultZone, true);
        assertEquals(defaultZone, zdt.getZone());
    }

    /* ----------------------------------------------------------------------
     *  parseDate(String) (original API) uses system default zone
     * ---------------------------------------------------------------------- */
    @Test
    public void testParseDate_originalApi_usesSystemDefault() {
        // Capture system default zone at test start
        ZoneId systemDefault = ZoneId.systemDefault();

        Date date = DateUtilities.parseDate("2024-07-04");
        Instant instant = date.toInstant();

        // Convert back using system default to verify zone was system default
        ZonedDateTime reconstructed = ZonedDateTime.ofInstant(instant, systemDefault);
        assertEquals(2024, reconstructed.getYear());
        assertEquals(7, reconstructed.getMonthValue());
        assertEquals(4, reconstructed.getDayOfMonth());
        assertEquals(0, reconstructed.getHour()); // no time supplied -> midnight
        assertEquals(systemDefault, reconstructed.getZone());
    }

    /* ----------------------------------------------------------------------
     *  Verify that ambiguous abbreviation mapping follows the class's rules
     * ---------------------------------------------------------------------- */
    @Test
    public void testParseDate_AbbreviationMapping() {
        // IST should map to Asia/Kolkata per the static map
        ZonedDateTime ist = DateUtilities.parseDate("2024-01-01 12:00 IST", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("Asia/Kolkata"), ist.getZone());

        // CST should map to America/Chicago
        ZonedDateTime cst = DateUtilities.parseDate("2024-01-01 12:00 CST", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("America/Chicago"), cst.getZone());

        // MST was mapped to America/Denver in the static block
        ZonedDateTime mst = DateUtilities.parseDate("2024-01-01 12:00 MST", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("America/Denver"), mst.getZone());
    }

    /* ----------------------------------------------------------------------
     *  Verify that a time zone offset without colon (e.g., +0500) works
     * ---------------------------------------------------------------------- */
    @Test
    public void testParseDate_OffsetWithoutColon() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-08-15 09:30+0500", ZoneId.of("UTC"), true);
        assertEquals(ZoneOffset.ofHoursMinutes(5, 0), zdt.getOffset());
        assertEquals(9, zdt.getHour());
        assertEquals(30, zdt.getMinute());
    }

    /* ----------------------------------------------------------------------
     *  Verify that day-of-week tokens are ignored but do not cause errors
     * ---------------------------------------------------------------------- */
    @Test
    public void testParseDate_DayOfWeekIgnored() {
        ZonedDateTime zdt = DateUtilities.parseDate("Monday 2024-09-10", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(9, zdt.getMonthValue());
        assertEquals(10, zdt.getDayOfMonth());
    }

    /* ----------------------------------------------------------------------
     *  Verify that a trailing comma or 'T' is tolerated when ensureDateTimeAlone=true
     * ---------------------------------------------------------------------- */
    @Test
    public void testParseDate_ToleratesTrailingCommaOrT() {
        ZonedDateTime z1 = DateUtilities.parseDate("2024-10-01T", ZoneId.of("UTC"), true);
        assertEquals(2024, z1.getYear());
        assertEquals(10, z1.getMonthValue());
        assertEquals(1, z1.getDayOfMonth());

        ZonedDateTime z2 = DateUtilities.parseDate("2024-10-01,", ZoneId.of("UTC"), true);
        assertEquals(2024, z2.getYear());
        assertEquals(10, z2.getMonthValue());
        assertEquals(1, z2.getDayOfMonth());
    }
}
