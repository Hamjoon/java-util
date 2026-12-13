package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.util.TimeZone;

/**
 * Comprehensive JUnit‑4 test suite for {@link DateUtilities}.
 *
 * The tests cover:
 * <ul>
 *   <li>Null / empty handling</li>
 *   <li>Epoch‑millisecond parsing</li>
 *   <li>ISO‑style dates with and without time, offsets and brackets</li>
 *   <li>Alpha‑month formats (month‑first, day‑first, year‑first)</li>
 *   <li>Unix‑style dates with abbreviations and abbreviation‑to‑zone mapping</li>
 *   <li>Fractional seconds handling</li>
 *   <li>Garbage detection when {@code ensureDateTimeAlone} is true</li>
 *   <li>Invalid field validation (month, day, hour, minute, second)</li>
 *   <li>Default zone usage and explicit zone overrides</li>
 * </ul>
 */
public class DateUtilitiesTest {

    private static final ZoneId UTC = ZoneId.of("UTC");

    // -------------------------------------------------------------------------
    // Basic null / empty handling
    // -------------------------------------------------------------------------
    @Test
    public void testParseNullAndEmpty() {
        assertNull("null input should return null", DateUtilities.parseDate(null));
        assertNull("empty string should return null", DateUtilities.parseDate(""));
        assertNull("blank string should return null", DateUtilities.parseDate("   "));
    }

    // -------------------------------------------------------------------------
    // Epoch milliseconds handling (all‑digits case)
    // -------------------------------------------------------------------------
    @Test
    public void testParseEpochMillis() {
        // 0 → 1970‑01‑01T00:00:00Z
        ZonedDateTime zdt = DateUtilities.parseDate("0", UTC, true);
        assertEquals(Instant.EPOCH, zdt.toInstant());
        assertEquals(UTC, zdt.getZone());

        // a non‑zero value
        long epochMs = 1_640_995_200_000L; // 2022‑01‑01T00:00:00Z
        ZonedDateTime parsed = DateUtilities.parseDate(Long.toString(epochMs), UTC, true);
        assertEquals(Instant.ofEpochMilli(epochMs), parsed.toInstant());
        assertEquals(UTC, parsed.getZone());
    }

    // -------------------------------------------------------------------------
    // ISO date only (no time, no zone)
    // -------------------------------------------------------------------------
    @Test
    public void testParseIsoDateOnly() {
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 15, 0, 0, 0, 0, UTC);
        ZonedDateTime actual = DateUtilities.parseDate("2024-01-15", UTC, true);
        assertEquals(expected, actual);
    }

    // -------------------------------------------------------------------------
    // ISO date with time and offset (+02:00)
    // -------------------------------------------------------------------------
    @Test
    public void testParseIsoDateWithTimeAndOffset() {
        // 2024‑01‑15T13:30:45+02:00  →  instant 2024‑01‑15T11:30:45Z
        ZonedDateTime actual = DateUtilities.parseDate("2024-01-15T13:30:45+02:00", UTC, true);
        ZonedDateTime expected = ZonedDateTime.ofInstant(
                Instant.parse("2024-01-15T11:30:45Z"),
                ZoneOffset.ofHours(2)); // zone = +02:00
        assertEquals(expected.toInstant(), actual.toInstant());
        assertEquals(ZoneOffset.ofHours(2), actual.getOffset());
    }

    // -------------------------------------------------------------------------
    // Time appearing before date
    // -------------------------------------------------------------------------
    @Test
    public void testParseTimeBeforeDate() {
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 15, 13, 30, 45, 0, UTC);
        ZonedDateTime actual = DateUtilities.parseDate("13:30:45 2024-01-15", UTC, true);
        assertEquals(expected, actual);
    }

    // -------------------------------------------------------------------------
    // Alpha‑month patterns (three variations)
    // -------------------------------------------------------------------------
    @Test
    public void testParseAlphaMonthMonthFirst() {
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 6, 0, 0, 0, 0, UTC);
        ZonedDateTime actual = DateUtilities.parseDate("January 6, 2024", UTC, true);
        assertEquals(expected, actual);
    }

    @Test
    public void testParseAlphaMonthDayFirst() {
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 6, 0, 0, 0, 0, UTC);
        ZonedDateTime actual = DateUtilities.parseDate("6 January 2024", UTC, true);
        assertEquals(expected, actual);
    }

    @Test
    public void testParseAlphaMonthYearFirst() {
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 6, 0, 0, 0, 0, UTC);
        ZonedDateTime actual = DateUtilities.parseDate("2024 Jan 6", UTC, true);
        assertEquals(expected, actual);
    }

    // -------------------------------------------------------------------------
    // Unix‑style date with abbreviation (EST → America/New_York)
    // -------------------------------------------------------------------------
    @Test
    public void testParseUnixStyleWithAbbreviation() {
        ZonedDateTime actual = DateUtilities.parseDate("Tue Jan 15 14:30:00 EST 2024", UTC, true);
        ZoneId ny = ZoneId.of("America/New_York");
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 15, 14, 30, 0, 0, ny);
        assertEquals(expected, actual);
        assertEquals(ny, actual.getZone());
    }

    // -------------------------------------------------------------------------
    // Abbreviation mapping – CST should resolve to America/Chicago
    // -------------------------------------------------------------------------
    @Test
    public void testAbbreviationMappingCST() {
        ZonedDateTime actual = DateUtilities.parseDate("2024-01-15 12:00 CST", UTC, true);
        ZoneId chicago = ZoneId.of("America/Chicago");
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 15, 12, 0, 0, 0, chicago);
        assertEquals(expected, actual);
        assertEquals(chicago, actual.getZone());
    }

    // -------------------------------------------------------------------------
    // Bracketed zone identifier – should be stripped correctly
    // -------------------------------------------------------------------------
    @Test
    public void testParseBracketedTimezone() {
        ZonedDateTime actual = DateUtilities.parseDate("2024-01-15T13:30[America/New_York]", UTC, true);
        ZoneId ny = ZoneId.of("America/New_York");
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 15, 13, 30, 0, 0, ny);
        assertEquals(expected, actual);
        assertEquals(ny, actual.getZone());
    }

    // -------------------------------------------------------------------------
    // Fractional seconds – verify nanos conversion
    // -------------------------------------------------------------------------
    @Test
    public void testParseFractionalSeconds() {
        ZonedDateTime actual = DateUtilities.parseDate("2024-01-15T13:30:45.123", UTC, true);
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 15, 13, 30, 45, 123_000_000, UTC);
        assertEquals(expected, actual);
        assertEquals(123_000_000, actual.getNano());
    }

    // -------------------------------------------------------------------------
    // EnsureGarbageDetection – true should reject extra characters,
    // false should ignore them.
    // -------------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testGarbageDetectedWhenEnsureTrue() {
        DateUtilities.parseDate("2024-01-15 abc", UTC, true);
    }

    @Test
    public void testGarbageIgnoredWhenEnsureFalse() {
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 15, 0, 0, 0, 0, UTC);
        ZonedDateTime actual = DateUtilities.parseDate("2024-01-15 abc", UTC, false);
        assertEquals(expected, actual);
    }

    // -------------------------------------------------------------------------
    // Invalid month (13) – should throw IllegalArgumentException
    // -------------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testInvalidMonth() {
        DateUtilities.parseDate("2024-13-01", UTC, true);
    }

    // -------------------------------------------------------------------------
    // Invalid day (32) – should throw IllegalArgumentException
    // -------------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testInvalidDay() {
        DateUtilities.parseDate("2024-02-32", UTC, true);
    }

    // -------------------------------------------------------------------------
    // Invalid hour (24) – should throw IllegalArgumentException
    // -------------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testInvalidHour() {
        DateUtilities.parseDate("2024-01-15T24:00", UTC, true);
    }

    // -------------------------------------------------------------------------
    // Invalid minute (60) – should throw IllegalArgumentException
    // -------------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testInvalidMinute() {
        DateUtilities.parseDate("2024-01-15T23:60", UTC, true);
    }

    // -------------------------------------------------------------------------
    // Invalid second (60) – should throw IllegalArgumentException
    // -------------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testInvalidSecond() {
        DateUtilities.parseDate("2024-01-15T23:59:60", UTC, true);
    }

    // -------------------------------------------------------------------------
    // Offset parsing – negative offset without colon
    // -------------------------------------------------------------------------
    @Test
    public void testParseOffsetWithoutColon() {
        ZonedDateTime actual = DateUtilities.parseDate("2024-01-15T13:00-0500", UTC, true);
        ZoneOffset offset = ZoneOffset.of("-05:00");
        ZonedDateTime expected = ZonedDateTime.ofInstant(
                Instant.parse("2024-01-15T18:00:00Z"),
                offset);
        assertEquals(expected.toInstant(), actual.toInstant());
        assertEquals(offset, actual.getOffset());
    }

    // -------------------------------------------------------------------------
    // Z (UTC) offset handling
    // -------------------------------------------------------------------------
    @Test
    public void testParseZOffset() {
        ZonedDateTime actual = DateUtilities.parseDate("2024-01-15T13:00Z", UTC, true);
        ZonedDateTime expected = ZonedDateTime.ofInstant(
                Instant.parse("2024-01-15T13:00:00Z"),
                ZoneOffset.UTC);
        assertEquals(expected, actual);
    }

    // -------------------------------------------------------------------------
    // Default zone usage when no timezone information is present
    // -------------------------------------------------------------------------
    @Test
    public void testDefaultZoneUsedWhenNoTzProvided() {
        // Use a non‑UTC default zone to ensure it is honoured.
        ZoneId defaultZone = ZoneId.of("America/Los_Angeles"); // UTC‑8
        ZonedDateTime actual = DateUtilities.parseDate("2024-01-15 12:00", defaultZone, true);
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 15, 12, 0, 0, 0, defaultZone);
        assertEquals(expected, actual);
    }

    // -------------------------------------------------------------------------
    // Verify that the private method stripBrackets works via a bracketed zone name.
    // -------------------------------------------------------------------------
    @Test
    public void testStripBracketsViaBracketedZone() {
        // The same test as testParseBracketedTimezone but asserts that the zone string
        // inside brackets is correctly stripped (i.e., no surrounding '[' or ']').
        ZonedDateTime actual = DateUtilities.parseDate("2024-01-15T13:30[America/Los_Angeles]", UTC, true);
        ZoneId la = ZoneId.of("America/Los_Angeles");
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 15, 13, 30, 0, 0, la);
        assertEquals(expected, actual);
        assertEquals(la, actual.getZone());
    }

    // -------------------------------------------------------------------------
    // Verify that a timezone name with surrounding whitespace is handled.
    // -------------------------------------------------------------------------
    @Test
    public void testTimezoneWithWhitespace() {
        ZonedDateTime actual = DateUtilities.parseDate("2024-01-15 12:00  America/New_York ", UTC, true);
        ZoneId ny = ZoneId.of("America/New_York");
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 15, 12, 0, 0, 0, ny);
        assertEquals(expected, actual);
    }
}
