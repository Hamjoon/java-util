package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.util.Date;
import static org.junit.Assert.*;

public class DateUtilitiesTest {

    // ------------------------------------------------------------------------
    // Helper methods
    // ------------------------------------------------------------------------
    private static void assertZonedDateTimeEquals(ZonedDateTime expected, ZonedDateTime actual) {
        assertEquals("Year mismatch", expected.getYear(), actual.getYear());
        assertEquals("Month mismatch", expected.getMonthValue(), actual.getMonthValue());
        assertEquals("Day mismatch", expected.getDayOfMonth(), actual.getDayOfMonth());
        assertEquals("Hour mismatch", expected.getHour(), actual.getHour());
        assertEquals("Minute mismatch", expected.getMinute(), actual.getMinute());
        assertEquals("Second mismatch", expected.getSecond(), actual.getSecond());
        assertEquals("Nano mismatch", expected.getNano(), actual.getNano());
        assertEquals("ZoneId mismatch", expected.getZone(), actual.getZone());
    }

    // ------------------------------------------------------------------------
    // Null / empty handling
    // ------------------------------------------------------------------------
    @Test
    public void testParseNullOrEmptyReturnsNull() {
        assertNull(DateUtilities.parseDate(null));
        assertNull(DateUtilities.parseDate(""));
        assertNull(DateUtilities.parseDate("   "));
    }

    // ------------------------------------------------------------------------
    // Epoch milliseconds parsing
    // ------------------------------------------------------------------------
    @Test
    public void testParseEpochMillis() {
        long now = System.currentTimeMillis();
        String epochStr = Long.toString(now);
        ZonedDateTime expected = Instant.ofEpochMilli(now).atZone(ZoneId.of("UTC"));
        ZonedDateTime actual = DateUtilities.parseDate(epochStr, ZoneId.of("UTC"), true);
        assertZonedDateTimeEquals(expected, actual);
    }

    // ------------------------------------------------------------------------
    // ISO date without time
    // ------------------------------------------------------------------------
    @Test
    public void testParseIsoDateWithoutTime() {
        ZoneId defaultZone = ZoneId.of("America/New_York");
        String input = "2023-12-31";
        ZonedDateTime expected = ZonedDateTime.of(2023, 12, 31, 0, 0, 0, 0, defaultZone);
        ZonedDateTime actual = DateUtilities.parseDate(input, defaultZone, true);
        assertZonedDateTimeEquals(expected, actual);
    }

    // ------------------------------------------------------------------------
    // ISO date with time and offset
    // ------------------------------------------------------------------------
    @Test
    public void testParseIsoDateWithTimeAndOffset() {
        String input = "2023-12-31 13:45:20+02:00";
        ZonedDateTime expected = ZonedDateTime.of(2023, 12, 31, 13, 45, 20, 0,
                ZoneOffset.ofHoursMinutes(2, 0));
        ZonedDateTime actual = DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
        assertZonedDateTimeEquals(expected, actual);
    }

    // ------------------------------------------------------------------------
    // Alpha month formats
    // ------------------------------------------------------------------------
    @Test
    public void testParseAlphaMonthDayYear() {
        ZoneId defaultZone = ZoneId.of("UTC");
        String input = "Jan 5, 2024";
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 5, 0, 0, 0, 0, defaultZone);
        ZonedDateTime actual = DateUtilities.parseDate(input, defaultZone, true);
        assertZonedDateTimeEquals(expected, actual);
    }

    @Test
    public void testParseDayFirstAlphaMonth() {
        ZoneId defaultZone = ZoneId.of("UTC");
        String input = "5th January 2024";
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 5, 0, 0, 0, 0, defaultZone);
        ZonedDateTime actual = DateUtilities.parseDate(input, defaultZone, true);
        assertZonedDateTimeEquals(expected, actual);
    }

    @Test
    public void testParseYearFirstAlphaMonth() {
        ZoneId defaultZone = ZoneId.of("UTC");
        String input = "2024 January 5th";
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 5, 0, 0, 0, 0, defaultZone);
        ZonedDateTime actual = DateUtilities.parseDate(input, defaultZone, true);
        assertZonedDateTimeEquals(expected, actual);
    }

    // ------------------------------------------------------------------------
    // Unix style date with abbreviation timezone
    // ------------------------------------------------------------------------
    @Test
    public void testParseUnixStyleWithAbbreviation() {
        String input = "Sat Jan 6 11:06:10 EST 2024";
        ZoneId expectedZone = ZoneId.of("America/New_York"); // EST maps to this zone
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 6, 11, 6, 10, 0, expectedZone);
        ZonedDateTime actual = DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
        assertZonedDateTimeEquals(expected, actual);
    }

    // ------------------------------------------------------------------------
    // Timezone abbreviation handling (PST)
    // ------------------------------------------------------------------------
    @Test
    public void testParseWithTimezoneAbbreviation() {
        String input = "2024-01-15 13:30 PST";
        ZoneId expectedZone = ZoneId.of("America/Los_Angeles");
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 15, 13, 30, 0, 0, expectedZone);
        ZonedDateTime actual = DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
        assertZonedDateTimeEquals(expected, actual);
    }

    // ------------------------------------------------------------------------
    // Named zone ID parsing
    // ------------------------------------------------------------------------
    @Test
    public void testParseWithNamedZoneId() {
        String input = "2024-01-15 13:30 America/New_York";
        ZoneId expectedZone = ZoneId.of("America/New_York");
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 15, 13, 30, 0, 0, expectedZone);
        ZonedDateTime actual = DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
        assertZonedDateTimeEquals(expected, actual);
    }

    // ------------------------------------------------------------------------
    // Time appearing before date
    // ------------------------------------------------------------------------
    @Test
    public void testParseTimeBeforeDate() {
        String input = "13:45 2024-03-01";
        ZoneId defaultZone = ZoneId.of("UTC");
        ZonedDateTime expected = ZonedDateTime.of(2024, 3, 1, 13, 45, 0, 0, defaultZone);
        ZonedDateTime actual = DateUtilities.parseDate(input, defaultZone, true);
        assertZonedDateTimeEquals(expected, actual);
    }

    // ------------------------------------------------------------------------
    // EnsureDateTimeAlone rejects extra characters
    // ------------------------------------------------------------------------
    @Test
    public void testEnsureDateTimeAloneRejectsGarbage() {
        String input = "2024-01-15 abc";
        try {
            DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException due to extra characters");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    // ------------------------------------------------------------------------
    // Invalid month (out of range)
    // ------------------------------------------------------------------------
    @Test
    public void testInvalidMonthThrows() {
        String input = "2024-13-01";
        try {
            DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for invalid month");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    // ------------------------------------------------------------------------
    // Invalid hour, minute, second values
    // ------------------------------------------------------------------------
    @Test
    public void testInvalidHourThrows() {
        String input = "2024-01-01 25:00";
        try {
            DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for hour > 23");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testInvalidMinuteThrows() {
        String input = "2024-01-01 23:60";
        try {
            DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for minute > 59");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testInvalidSecondThrows() {
        String input = "2024-01-01 23:59:61";
        try {
            DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for second > 59");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    // ------------------------------------------------------------------------
    // Fractional seconds handling
    // ------------------------------------------------------------------------
    @Test
    public void testFractionalSecondsParsing() {
        String input = "2024-01-01 12:34:56.123";
        ZoneId defaultZone = ZoneId.of("UTC");
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 1, 12, 34, 56,
                123_000_000, defaultZone);
        ZonedDateTime actual = DateUtilities.parseDate(input, defaultZone, true);
        assertZonedDateTimeEquals(expected, actual);
    }

    // ------------------------------------------------------------------------
    // Various offset formats
    // ------------------------------------------------------------------------
    @Test
    public void testTimezoneOffsetWithColon() {
        String input = "2024-01-01 12:00-05:00";
        ZoneId expectedZone = ZoneOffset.ofHoursMinutes(-5, 0);
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 1, 12, 0, 0, 0, expectedZone);
        ZonedDateTime actual = DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
        assertZonedDateTimeEquals(expected, actual);
    }

    @Test
    public void testTimezoneOffsetWithoutColon() {
        String input = "2024-01-01 12:00-0500";
        ZoneId expectedZone = ZoneOffset.ofHoursMinutes(-5, 0);
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 1, 12, 0, 0, 0, expectedZone);
        ZonedDateTime actual = DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
        assertZonedDateTimeEquals(expected, actual);
    }

    @Test
    public void testTimezoneOffsetHourOnly() {
        String input = "2024-01-01 12:00+02";
        ZoneId expectedZone = ZoneOffset.ofHours(2);
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 1, 12, 0, 0, 0, expectedZone);
        ZonedDateTime actual = DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
        assertZonedDateTimeEquals(expected, actual);
    }

    @Test
    public void testTimezoneZDesignator() {
        String input = "2024-01-01 12:00Z";
        ZoneId expectedZone = ZoneOffset.UTC;
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 1, 12, 0, 0, 0, expectedZone);
        ZonedDateTime actual = DateUtilities.parseDate(input, ZoneId.of("America/New_York"), true);
        assertZonedDateTimeEquals(expected, actual);
    }

    // ------------------------------------------------------------------------
    // Bracketed zone ID handling
    // ------------------------------------------------------------------------
    @Test
    public void testBracketedZoneIdParsing() {
        String input = "2024-01-01 12:00[America/Los_Angeles]";
        ZoneId expectedZone = ZoneId.of("America/Los_Angeles");
        ZonedDateTime expected = ZonedDateTime.of(2024, 1, 1, 12, 0, 0, 0, expectedZone);
        ZonedDateTime actual = DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
        assertZonedDateTimeEquals(expected, actual);
    }

    // ------------------------------------------------------------------------
    // Original parseDate(String) API (delegates to system default zone)
    // ------------------------------------------------------------------------
    @Test
    public void testOriginalParseDateUsesSystemDefault() {
        // Use a date without any explicit zone; compare to explicit call with system default.
        String input = "2024-02-28";
        ZoneId systemZone = ZoneId.systemDefault();
        Date result = DateUtilities.parseDate(input);
        Instant expectedInstant = ZonedDateTime.of(2024, 2, 28, 0, 0, 0, 0, systemZone).toInstant();
        assertEquals(Date.from(expectedInstant), result);
    }
}
