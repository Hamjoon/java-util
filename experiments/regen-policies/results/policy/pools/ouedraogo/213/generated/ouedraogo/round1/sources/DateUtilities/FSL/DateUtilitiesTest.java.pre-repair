package com.cedarsoftware.util;

import org.junit.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DateUtilitiesTest {

    /* --------------------------------------------------------------
     *  Basic null / empty handling
     * -------------------------------------------------------------- */
    @Test
    public void testParseDate_NullOrEmpty_ReturnsNull() {
        assertNull(DateUtilities.parseDate(null));
        assertNull(DateUtilities.parseDate(""));
        assertNull(DateUtilities.parseDate("   "));
        // overload with explicit zone / strict flag
        assertNull(DateUtilities.parseDate(null, ZoneId.of("UTC"), true));
        assertNull(DateUtilities.parseDate("   ", ZoneId.of("UTC"), false));
    }

    /* --------------------------------------------------------------
     *  Epoch milliseconds (all‑digits path)
     * -------------------------------------------------------------- */
    @Test
    public void testParseDate_EpochMillis() {
        long now = System.currentTimeMillis();
        ZonedDateTime zdt = DateUtilities.parseDate(Long.toString(now), ZoneId.of("UTC"), true);
        assertEquals(Instant.ofEpochMilli(now), zdt.toInstant());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());

        // using the Date‑returning overload (system default zone)
        Date date = DateUtilities.parseDate(Long.toString(now));
        assertEquals(Instant.ofEpochMilli(now), date.toInstant());
    }

    /* --------------------------------------------------------------
     *  ISO style dates with optional time and offset
     * -------------------------------------------------------------- */
    @Test
    public void testParseDate_IsoDate_NoTime() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15", ZoneId.of("America/New_York"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
    }

    @Test
    public void testParseDate_IsoDate_WithTimeAndOffset() {
        // 2024-01-15T14:30:45+02:00
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15T14:30:45+02:00", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(14, zdt.getHour());
        assertEquals(30, zdt.getMinute());
        assertEquals(45, zdt.getSecond());
        assertEquals(ZoneId.of("GMT+02:00"), zdt.getZone());
    }

    @Test
    public void testParseDate_IsoDate_WithFractionalSeconds() {
        // 2024-01-15 12:34:56.123
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15 12:34:56.123", ZoneId.of("UTC"), true);
        assertEquals(12, zdt.getHour());
        assertEquals(34, zdt.getMinute());
        assertEquals(56, zdt.getSecond());
        // 0.123 seconds = 123_000_000 nanos
        assertEquals(123_000_000, zdt.getNano());
    }

    /* --------------------------------------------------------------
     *  Alpha month patterns (different ordering, ordinal suffixes)
     * -------------------------------------------------------------- */
    @Test
    public void testParseDate_AlphaMonth_MonthFirst_WithOrdinal() {
        ZonedDateTime zdt = DateUtilities.parseDate("January 6th, 2024", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(6, zdt.getDayOfMonth());
    }

    @Test
    public void testParseDate_AlphaMonth_DayFirst_NoComma() {
        ZonedDateTime zdt = DateUtilities.parseDate("6 Jan 2024", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(6, zdt.getDayOfMonth());
    }

    @Test
    public void testParseDate_AlphaMonth_YearFirst_WithAbbreviation() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024 Feb 29", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(2, zdt.getMonthValue());
        assertEquals(29, zdt.getDayOfMonth());
    }

    /* --------------------------------------------------------------
     *  Unix‑style date with day‑of‑week and timezone abbreviation
     * -------------------------------------------------------------- */
    @Test
    public void testParseDate_UnixStyle_WithAbbreviation() {
        ZonedDateTime zdt = DateUtilities.parseDate("Tue Jan 6 11:06:10 EST 2024", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(6, zdt.getDayOfMonth());
        assertEquals(11, zdt.getHour());
        assertEquals(6, zdt.getMinute());
        assertEquals(10, zdt.getSecond());
        // EST maps to America/New_York (standard offset -05:00)
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
    }

    /* --------------------------------------------------------------
     *  Time‑zone handling – abbreviations, offsets, and bracketed zones
     * -------------------------------------------------------------- */
    @Test
    public void testParseDate_TimeZone_AbbreviationMapping() {
        // CST should resolve to America/Chicago per the static map
        ZonedDateTime zdt = DateUtilities.parseDate("2024-03-01 12:00 CST", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("America/Chicago"), zdt.getZone());
    }

    @Test
    public void testParseDate_TimeZone_OffsetPositive() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-03-01 12:00+05:30", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("GMT+05:30"), zdt.getZone());
    }

    @Test
    public void testParseDate_TimeZone_OffsetNegative_NoColon() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-03-01 12:00-0400", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("GMT-04:00"), zdt.getZone());
    }

    @Test
    public void testParseDate_TimeZone_BracketedNamedZone() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01 12:00[Europe/Paris]", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("Europe/Paris"), zdt.getZone());
    }

    /* --------------------------------------------------------------
     *  Strict mode (ensureDateTimeAlone = true) – garbage detection
     * -------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_StrictMode_ExtraGarbageThrows() {
        // trailing "ABC" should cause an exception in strict mode
        DateUtilities.parseDate("2024-01-01 12:00 ABC", ZoneId.of("UTC"), true);
    }

    @Test
    public void testParseDate_NonStrictMode_IgnoresGarbage() {
        // Same string as above but non‑strict – should parse the date part and ignore "ABC"
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01 12:00 ABC", ZoneId.of("UTC"), false);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(12, zdt.getHour());
        // Zone defaults to supplied default because no valid zone was found
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    /* --------------------------------------------------------------
     *  Invalid timezone handling – ensure exception only in strict mode
     * -------------------------------------------------------------- */
    @Test(expected = Exception.class)
    public void testParseDate_StrictMode_InvalidZoneThrows() {
        DateUtilities.parseDate("2024-01-01 12:00 XYZ", ZoneId.of("UTC"), true);
    }

    @Test
    public void testParseDate_NonStrictMode_InvalidZoneFallsBackToDefault() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01 12:00 XYZ", ZoneId.of("UTC"), false);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    /* --------------------------------------------------------------
     *  Internal helper: convertFractionToNanos via public API
     * -------------------------------------------------------------- */
    @Test
    public void testParseDate_FractionalSeconds_ConversionAccuracy() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01 00:00:00.000000001", ZoneId.of("UTC"), true);
        // 1 nanosecond = 1 nanosecond
        assertEquals(1, zdt.getNano());
    }

    /* --------------------------------------------------------------
     *  Edge cases – month out of range, day out of range, hour out of range
     * -------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_InvalidMonth_Throws() {
        DateUtilities.parseDate("2024-13-01", ZoneId.of("UTC"), true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_InvalidDay_Throws() {
        DateUtilities.parseDate("2024-02-30", ZoneId.of("UTC"), true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseDate_InvalidHour_Throws() {
        DateUtilities.parseDate("2024-01-01 25:00", ZoneId.of("UTC"), true);
    }

    /* --------------------------------------------------------------
     *  Verify that getTimeZone correctly handles GMT literal and unknown IDs
     * -------------------------------------------------------------- */
    @Test
    public void testGetTimeZone_GmtLiteral() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01 00:00 GMT", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("Etc/GMT"), zdt.getZone());
    }

    @Test(expected = Exception.class)
    public void testGetTimeZone_UnknownId_Strict() {
        // Directly exercising the private method via the public API with strict mode
        DateUtilities.parseDate("2024-01-01 00:00 Unknown/Zone", ZoneId.of("UTC"), true);
    }

    @Test
    public void testGetTimeZone_UnknownId_NonStrictFallsBack() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01 00:00 Unknown/Zone", ZoneId.of("UTC"), false);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    /* --------------------------------------------------------------
     *  Verify that stripBrackets works for bracketed zone strings
     * -------------------------------------------------------------- */
    @Test
    public void testParseDate_TimeZone_WithBracketsAndOffset() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-01 12:00[+03:00]", ZoneId.of("UTC"), true);
        assertEquals(ZoneId.of("GMT+03:00"), zdt.getZone());
    }

    /* --------------------------------------------------------------
     *  Verify that day‑of‑week tokens are ignored correctly
     * -------------------------------------------------------------- */
    @Test
    public void testParseDate_IgnoresDayOfWeek() {
        ZonedDateTime zdt = DateUtilities.parseDate("Friday, 2024-01-01 00:00", ZoneId.of("UTC"), true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
    }
}
