package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class DateUtilities_parseDate_2_SBUTest {

    @Test
    public void testParseDate() {
        ZoneId utc = ZoneId.of("UTC");

        // 1) Simple ISO date – no time, no zone, strict mode
        ZonedDateTime isoDate = DateUtilities.parseDate("2023-12-31", utc, true);
        assertNotNull(isoDate);
        assertEquals(2023, isoDate.getYear());
        assertEquals(12, isoDate.getMonthValue());
        assertEquals(31, isoDate.getDayOfMonth());
        assertEquals(0, isoDate.getHour());
        assertEquals(0, isoDate.getMinute());
        assertEquals(0, isoDate.getSecond());
        assertEquals(utc, isoDate.getZone());

        // 2) Full Unix‑style date with explicit time‑zone – strict mode
        ZonedDateTime unixDate = DateUtilities.parseDate("Sat Jan 6 11:06:10 EST 2024", utc, true);
        assertNotNull(unixDate);
        assertEquals(2024, unixDate.getYear());
        assertEquals(1, unixDate.getMonthValue());
        assertEquals(6, unixDate.getDayOfMonth());
        assertEquals(11, unixDate.getHour());
        assertEquals(6, unixDate.getMinute());
        assertEquals(10, unixDate.getSecond());
        // EST is UTC‑05:00 (no daylight‑saving in the short “EST” identifier)
        assertEquals("-05:00", unixDate.getOffset().getId());

        // 3) Strict mode should reject trailing garbage
        try {
            DateUtilities.parseDate("2023-12-31 extra", utc, true);
            fail("Expected IllegalArgumentException because of extra garbage in strict mode");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // 4) Non‑strict mode should ignore the trailing garbage and still parse the date
        ZonedDateTime relaxed = DateUtilities.parseDate("2023-12-31 extra", utc, false);
        assertNotNull(relaxed);
        assertEquals(2023, relaxed.getYear());
        assertEquals(12, relaxed.getMonthValue());
        assertEquals(31, relaxed.getDayOfMonth());
        assertEquals(0, relaxed.getHour());
        assertEquals(0, relaxed.getMinute());
        assertEquals(0, relaxed.getSecond());
        assertEquals(utc, relaxed.getZone());
    }
}
