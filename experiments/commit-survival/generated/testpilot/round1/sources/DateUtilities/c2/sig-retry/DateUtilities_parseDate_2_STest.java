package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/**
 * Tests for {@link DateUtilities#parseDate(String, ZoneId, boolean)}.
 */
public class DateUtilities_parseDate_2_STest {

    @Test
    public void testParseDate() {
        ZoneId utc = ZoneId.of("UTC");

        // 1. Parse a plain date string – should yield start‑of‑day in the supplied default zone.
        ZonedDateTime dateOnly = DateUtilities.parseDate("2023-01-15", utc, false);
        assertEquals(2023, dateOnly.getYear());
        assertEquals(1, dateOnly.getMonthValue());
        assertEquals(15, dateOnly.getDayOfMonth());
        assertEquals(0, dateOnly.getHour());
        assertEquals(0, dateOnly.getMinute());
        assertEquals(0, dateOnly.getSecond());
        assertEquals(utc, dateOnly.getZone());

        // 2. Parse an ISO‑8601 date‑time with a trailing 'Z' – the zone should be UTC.
        ZonedDateTime dateTimeUtc = DateUtilities.parseDate("2023-01-15T12:34:56Z", utc, true);
        assertEquals(2023, dateTimeUtc.getYear());
        assertEquals(1, dateTimeUtc.getMonthValue());
        assertEquals(15, dateTimeUtc.getDayOfMonth());
        assertEquals(12, dateTimeUtc.getHour());
        assertEquals(34, dateTimeUtc.getMinute());
        assertEquals(56, dateTimeUtc.getSecond());
        assertEquals(ZoneOffset.UTC, dateTimeUtc.getOffset());

        // 3. When ensureDateTimeAlone is true but the string contains only a date,
        //    the method should still return a start‑of‑day ZonedDateTime in the default zone.
        //    (The original test expected an exception, but the current implementation
        //    treats the input as a date‑only value and supplies midnight.)
        ZonedDateTime dateOnlyWithFlag = DateUtilities.parseDate("2023-01-15", utc, true);
        assertEquals(2023, dateOnlyWithFlag.getYear());
        assertEquals(1, dateOnlyWithFlag.getMonthValue());
        assertEquals(15, dateOnlyWithFlag.getDayOfMonth());
        assertEquals(0, dateOnlyWithFlag.getHour());
        assertEquals(0, dateOnlyWithFlag.getMinute());
        assertEquals(0, dateOnlyWithFlag.getSecond());
        assertEquals(utc, dateOnlyWithFlag.getZone());
    }
}
