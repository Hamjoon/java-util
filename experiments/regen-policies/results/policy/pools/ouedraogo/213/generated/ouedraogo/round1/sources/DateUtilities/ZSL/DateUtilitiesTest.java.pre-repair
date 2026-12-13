package com.cedarsoftware.util;

import org.junit.BeforeClass;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DateUtilitiesTest {

    private static final ZoneId UTC = ZoneId.of("UTC");

    @BeforeClass
    public static void setUpClass() {
        // Ensure deterministic behaviour for tests that rely on the system default zone
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @Test
    public void testParseNullOrEmptyReturnsNull() {
        assertNull(DateUtilities.parseDate(null));
        assertNull(DateUtilities.parseDate(""));
        assertNull(DateUtilities.parseDate("   "));
    }

    @Test
    public void testParseEpochMillis() {
        // 0 milliseconds since epoch = 1970-01-01T00:00:00Z
        ZonedDateTime zdt = DateUtilities.parseDate("0", UTC, true);
        assertEquals(1970, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals(UTC, zdt.getZone());

        // a non‑zero epoch value
        long epochMillis = 1_640_995_200_000L; // 2022-01-01T00:00:00Z
        ZonedDateTime zdt2 = DateUtilities.parseDate(Long.toString(epochMillis), UTC, true);
        assertEquals(2022, zdt2.getYear());
        assertEquals(1, zdt2.getMonthValue());
        assertEquals(1, zdt2.getDayOfMonth());
        assertEquals(0, zdt2.getHour());
        assertEquals(0, zdt2.getMinute());
        assertEquals(0, zdt2.getSecond());
        assertEquals(UTC, zdt2.getZone());
    }

    @Test
    public void testParseIsoDateWithoutTime() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15", UTC, true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals(UTC, zdt.getZone());
    }

    @Test
    public void testParseIsoDateWithTimeAndOffset() {
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15T13:30+02:00", UTC, true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(13, zdt.getHour());
        assertEquals(30, zdt.getMinute());
        // ZoneId created by getTimeZone for an offset is of the form "GMT+02:00"
        assertEquals("GMT+02:00", zdt.getZone().getId());
    }

    @Test
    public void testParseIsoDateWithAbbreviation() {
        // EST is mapped to America/New_York (UTC‑05:00 in winter)
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15 13:30 EST", UTC, true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(13, zdt.getHour());
        assertEquals(30, zdt.getMinute());
        assertEquals("America/New_York", zdt.getZone().getId());
    }

    @Test
    public void testParseAlphaMonthFormats() {
        // 1) Month first, with ordinal and comma
        ZonedDateTime z1 = DateUtilities.parseDate("January 6th, 2024", UTC, true);
        assertEquals(2024, z1.getYear());
        assertEquals(1, z1.getMonthValue());
        assertEquals(6, z1.getDayOfMonth());

        // 2) Day first
        ZonedDateTime z2 = DateUtilities.parseDate("6 Jan 2024", UTC, true);
        assertEquals(2024, z2.getYear());
        assertEquals(1, z2.getMonthValue());
        assertEquals(6, z2.getDayOfMonth());

        // 3) Year first
        ZonedDateTime z3 = DateUtilities.parseDate("2024 Jan 6", UTC, true);
        assertEquals(2024, z3.getYear());
        assertEquals(1, z3.getMonthValue());
        assertEquals(6, z3.getDayOfMonth());
    }

    @Test
    public void testParseUnixStyleDate() {
        // Example: "Tue Jan 15 13:30:00 EST 2024"
        ZonedDateTime zdt = DateUtilities.parseDate("Tue Jan 15 13:30:00 EST 2024", UTC, true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(13, zdt.getHour());
        assertEquals(30, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals("America/New_York", zdt.getZone().getId());
    }

    @Test
    public void testParseFractionalSeconds() {
        // 0.123 seconds = 123,000,000 nanoseconds
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15T13:30:45.123", UTC, true);
        assertEquals(2024, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(13, zdt.getHour());
        assertEquals(30, zdt.getMinute());
        assertEquals(45, zdt.getSecond());
        assertEquals(123_000_000, zdt.getNano());
    }

    @Test
    public void testEnsureDateTimeAloneRejectsGarbage() {
        String input = "2024-01-15 extra";
        try {
            DateUtilities.parseDate(input, UTC, true);
            fail("Expected IllegalArgumentException due to extra garbage");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Issue parsing date-time"));
        }
    }

    @Test
    public void testEnsureDateTimeAloneIgnoresGarbageWhenNonStrict() {
        // "XYZ" is not a recognised zone; in non‑strict mode it should be ignored.
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15 12:00 XYZ", UTC, false);
        assertEquals(UTC, zdt.getZone());
        assertEquals(12, zdt.getHour());
    }

    @Test
    public void testInvalidMonthThrowsException() {
        try {
            DateUtilities.parseDate("2024-13-01", UTC, true);
            fail("Expected IllegalArgumentException for invalid month");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Month must be between"));
        }
    }

    @Test
    public void testInvalidHourThrowsException() {
        try {
            DateUtilities.parseDate("2024-01-01 25:00", UTC, true);
            fail("Expected IllegalArgumentException for invalid hour");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Hour must be between"));
        }
    }

    @Test
    public void testOffsetZoneParsing() {
        // Explicit offset without colon is also supported (+0530)
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15T13:30+0530", UTC, true);
        assertEquals("GMT+05:30", zdt.getZone().getId());
        assertEquals(13, zdt.getHour());
        assertEquals(30, zdt.getMinute());
    }

    @Test
    public void testParseDateReturnsJavaUtilDateWhenUsingSingleArgMethod() {
        // The single‑arg parseDate returns a java.util.Date with the same instant as the ZonedDateTime version.
        Date date = DateUtilities.parseDate("2024-01-15T13:30+02:00");
        Instant instantFromDate = date.toInstant();

        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15T13:30+02:00", ZoneId.systemDefault(), true);
        assertEquals(instantFromDate, zdt.toInstant());
    }

    @Test
    public void testParseDateWithFullRegionId() {
        // Use a full region ID that is not an abbreviation.
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15 13:30 Europe/Paris", UTC, true);
        assertEquals("Europe/Paris", zdt.getZone().getId());
    }

    @Test
    public void testParseDateWithBracketedZone() {
        // Brackets are stripped according to stripBrackets()
        ZonedDateTime zdt = DateUtilities.parseDate("2024-01-15 13:30 [America/New_York]", UTC, true);
        assertEquals("America/New_York", zdt.getZone().getId());
    }
}
