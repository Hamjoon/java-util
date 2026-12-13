package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.ZoneOffset;
import java.time.Instant;
import java.util.Date;

/**
 * Comprehensive JUnit‑4 tests for {@link DateUtilities}.
 */
public class DateUtilitiesTest {

    private static final ZoneId UTC = ZoneId.of("UTC");

    /*----------------------------------------------------------------------
     * Basic null / empty handling
     *----------------------------------------------------------------------*/
    @Test
    public void testParseDate_NullOrEmptyReturnsNull() {
        assertNull(DateUtilities.parseDate(null));
        assertNull(DateUtilities.parseDate(""));
        assertNull(DateUtilities.parseDate("   "));
    }

    /*----------------------------------------------------------------------
     * Epoch millisecond handling
     *----------------------------------------------------------------------*/
    @Test
    public void testParseDate_EpochMilliseconds() {
        // "0" should be the epoch instant irrespective of the default zone supplied
        ZonedDateTime zdt = DateUtilities.parseDate("0", UTC, true);
        assertEquals(Instant.ofEpochMilli(0L), zdt.toInstant());
        assertEquals(UTC, zdt.getZone());

        // a large number – 1,600,000,000,000 ms (2020‑09‑13T12:26:40Z)
        String epochStr = "1600000000000";
        ZonedDateTime zdt2 = DateUtilities.parseDate(epochStr, UTC, true);
        assertEquals(Instant.ofEpochMilli(1600000000000L), zdt2.toInstant());
        assertEquals(UTC, zdt2.getZone());
    }

    /*----------------------------------------------------------------------
     * ISO date formats – without time
     *----------------------------------------------------------------------*/
    @Test
    public void testParseDate_IsoDateWithoutTime() {
        ZonedDateTime zdt = DateUtilities.parseDate("2023-12-31", UTC, true);
        assertEquals(2023, zdt.getYear());
        assertEquals(12,   zdt.getMonthValue());
        assertEquals(31,   zdt.getDayOfMonth());
        assertEquals(0,    zdt.getHour());
        assertEquals(0,    zdt.getMinute());
        assertEquals(0,    zdt.getSecond());
        assertEquals(UTC,  zdt.getZone());
    }

    /*----------------------------------------------------------------------
     * ISO date with time and explicit offset
     *----------------------------------------------------------------------*/
    @Test
    public void testParseDate_IsoDateWithTimeAndOffset() {
        // note the space between date and time – both space and 'T' are accepted
        ZonedDateTime zdt = DateUtilities.parseDate("2024/01/15 13:45:30+02:00", UTC, true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1,    zdt.getMonthValue());
        assertEquals(15,   zdt.getDayOfMonth());
        assertEquals(13,   zdt.getHour());
        assertEquals(45,   zdt.getMinute());
        assertEquals(30,   zdt.getSecond());
        assertEquals(ZoneOffset.ofHours(2), zdt.getOffset());
    }

    /*----------------------------------------------------------------------
     * Alpha‑month patterns – three variations
     *----------------------------------------------------------------------*/
    @Test
    public void testParseDate_AlphaMonthFormats() {
        // 1) Month Day, Year
        ZonedDateTime a = DateUtilities.parseDate("Jan 5, 2024", UTC, true);
        assertEquals(2024, a.getYear());
        assertEquals(1,    a.getMonthValue());
        assertEquals(5,    a.getDayOfMonth());

        // 2) Day Month Year
        ZonedDateTime b = DateUtilities.parseDate("5 Jan 2024", UTC, true);
        assertEquals(2024, b.getYear());
        assertEquals(1,    b.getMonthValue());
        assertEquals(5,    b.getDayOfMonth());

        // 3) Year Month Day
        ZonedDateTime c = DateUtilities.parseDate("2024 Jan 5", UTC, true);
        assertEquals(2024, c.getYear());
        assertEquals(1,    c.getMonthValue());
        assertEquals(5,    c.getDayOfMonth());
    }

    /*----------------------------------------------------------------------
     * Unix‑style string with day‑of‑week and abbreviation time‑zone
     *----------------------------------------------------------------------*/
    @Test
    public void testParseDate_UnixStyleWithTimezoneAbbreviation() {
        // "Sat Jan 6 11:06:10 EST 2024"
        ZonedDateTime zdt = DateUtilities.parseDate("Sat Jan 6 11:06:10 EST 2024", UTC, true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1,    zdt.getMonthValue());
        assertEquals(6,    zdt.getDayOfMonth());
        assertEquals(11,   zdt.getHour());
        assertEquals(6,    zdt.getMinute());
        assertEquals(10,   zdt.getSecond());

        // EST is mapped to America/New_York → offset -05:00 in January
        ZoneId expectedZone = ZoneId.of("America/New_York");
        assertEquals(expectedZone, zdt.getZone());
        assertEquals(ZoneOffset.of("-05:00"), zdt.getOffset());
    }

    /*----------------------------------------------------------------------
     * Fractional seconds handling
     *----------------------------------------------------------------------*/
    @Test
    public void testParseDate_FractionalSeconds() {
        ZonedDateTime zdt = DateUtilities.parseDate("2023-12-31 12:00:01.123", UTC, true);
        assertEquals(2023, zdt.getYear());
        assertEquals(12,   zdt.getMonthValue());
        assertEquals(31,   zdt.getDayOfMonth());
        assertEquals(12,   zdt.getHour());
        assertEquals(0,    zdt.getMinute());
        assertEquals(1,    zdt.getSecond());

        // 0.123 seconds = 123_000_000 nanoseconds
        assertEquals(123_000_000, zdt.getNano());
    }

    /*----------------------------------------------------------------------
     * Named zone in brackets – e.g. "[America/New_York]"
     *----------------------------------------------------------------------*/
    @Test
    public void testParseDate_NamedZoneInBrackets() {
        ZonedDateTime zdt = DateUtilities.parseDate("2023-01-01 00:00[America/New_York]", UTC, true);
        assertEquals(2023, zdt.getYear());
        assertEquals(1,    zdt.getMonthValue());
        assertEquals(1,    zdt.getDayOfMonth());
        assertEquals(0,    zdt.getHour());

        ZoneId expected = ZoneId.of("America/New_York");
        assertEquals(expected, zdt.getZone());
    }

    /*----------------------------------------------------------------------
     * ensureDateTimeAlone = true should reject trailing garbage
     *----------------------------------------------------------------------*/
    @Test
    public void testParseDate_EnsureDateTimeAloneRejectsGarbage() {
        try {
            DateUtilities.parseDate("2023-01-01 abc", UTC, true);
            fail("Expected IllegalArgumentException because of extra characters");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Issue parsing date-time"));
        }
    }

    /*----------------------------------------------------------------------
     * ensureDateTimeAlone = false tolerates trailing commas / 'T'
     *----------------------------------------------------------------------*/
    @Test
    public void testParseDate_EnsureDateTimeAloneAllowsCommaAndT() {
        // trailing comma and a leading 'T' are ignored by verifyNoGarbageLeft
        ZonedDateTime zdt = DateUtilities.parseDate("2023-01-01,T", UTC, false);
        assertEquals(2023, zdt.getYear());
        assertEquals(1,    zdt.getMonthValue());
        assertEquals(1,    zdt.getDayOfMonth());
    }

    /*----------------------------------------------------------------------
     * Invalid month value – triggers IllegalArgumentException in getDate()
     *----------------------------------------------------------------------*/
    @Test
    public void testParseDate_InvalidMonthThrowsException() {
        try {
            DateUtilities.parseDate("2023-13-01", UTC, true);
            fail("Expected IllegalArgumentException for month out of range");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Month must be between 1 and 12"));
        }
    }

    /*----------------------------------------------------------------------
     * Offset parsing with short form "+05" and "+0530"
     *----------------------------------------------------------------------*/
    @Test
    public void testParseDate_ShortOffsetParsing() {
        ZonedDateTime zdt1 = DateUtilities.parseDate("2023-01-01 12:00+05", UTC, true);
        assertEquals(ZoneOffset.ofHours(5), zdt1.getOffset());

        ZonedDateTime zdt2 = DateUtilities.parseDate("2023-01-01 12:00+0530", UTC, true);
        assertEquals(ZoneOffset.ofHoursMinutes(5,30), zdt2.getOffset());
    }

    /*----------------------------------------------------------------------
     * Named abbreviation that is not a ZoneId – falls back to ABBREVIATION_TO_TIMEZONE
     *----------------------------------------------------------------------*/
    @Test
    public void testParseDate_AbbreviationFallbackToMapping() {
        // "PST" is not a built‑in ZoneId, but is mapped to America/Los_Angeles
        ZonedDateTime zdt = DateUtilities.parseDate("2023-01-01 00:00 PST", UTC, true);
        assertEquals(ZoneId.of("America/Los_Angeles"), zdt.getZone());

        // Verify that the offset matches standard time for January (UTC‑08:00)
        assertEquals(ZoneOffset.of("-08:00"), zdt.getOffset());
    }

    /*----------------------------------------------------------------------
     * parseDate(String) convenience method – uses system default zone.
     * We force the system default to UTC for deterministic testing by
     * temporarily resetting the property (available only for the duration
     * of the test JVM).  Here we simply verify that the method returns a
     * non‑null Date for a valid string.
     *----------------------------------------------------------------------*/
    @Test
    public void testParseDate_ConvenienceMethodReturnsDate() {
        Date date = DateUtilities.parseDate("2023-04-01");
        assertNotNull(date);
        // The instant should correspond to midnight UTC (system default is
        // typically UTC on CI; we only check that the conversion round‑trips).
        Instant instant = date.toInstant();
        ZonedDateTime zdt = instant.atZone(UTC);
        assertEquals(2023, zdt.getYear());
        assertEquals(4,    zdt.getMonthValue());
        assertEquals(1,    zdt.getDayOfMonth());
    }
}
