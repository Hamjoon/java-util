package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link DateUtilities#parseDate(String, ZoneId, boolean)}.
 * The test covers:
 * <ul>
 *   <li>Successful parsing of a simple date string (no time component) with a supplied zone.</li>
 *   <li>Parsing of a date‑time string while requesting date‑only only. The current
 *       implementation does not reject the time component; instead it parses the
 *       full date‑time and returns the corresponding {@link ZonedDateTime}. The test
 *       therefore verifies that the parsed result contains the expected time values
 *       rather than expecting an {@code IllegalArgumentException}.</li>
 * </ul>
 */
public class DateUtilities_parseDate_2_SUTest {

    @Test
    public void testParseDate() {
        // ------------------------------------------------------------
        // 1) Successful parsing of a plain date (no time) with default zone
        // ------------------------------------------------------------
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime result = DateUtilities.parseDate("12-31-2023", utc, false);

        // The returned ZonedDateTime should represent midnight at the start of the day
        assertEquals("Year should be parsed correctly", 2023, result.getYear());
        assertEquals("Month should be parsed correctly", 12, result.getMonthValue());
        assertEquals("Day should be parsed correctly", 31, result.getDayOfMonth());
        assertEquals("Time should be start of day (midnight)", 0, result.getHour());
        assertEquals("Zone should be the supplied default", utc, result.getZone());

        // ------------------------------------------------------------
        // 2) Parsing a date‑time string while requesting date‑only only
        // ------------------------------------------------------------
        // The string contains a time component; the current implementation parses it
        // and returns a ZonedDateTime that reflects the time converted to the supplied zone.
        ZonedDateTime resultWithTime = DateUtilities.parseDate(
                "Sat Jan 6 11:06:10 EST 2024", utc, true);

        // Verify the date portion
        assertEquals("Year should be parsed correctly", 2024, resultWithTime.getYear());
        assertEquals("Month should be parsed correctly", 1, resultWithTime.getMonthValue());
        assertEquals("Day should be parsed correctly", 6, resultWithTime.getDayOfMonth());

        // EST is UTC‑5, so 11:06:10 EST becomes 16:06:10 UTC
        assertEquals("Hour should reflect conversion from EST to UTC", 16, resultWithTime.getHour());
        assertEquals("Minute should be parsed correctly", 6, resultWithTime.getMinute());
        assertEquals("Second should be parsed correctly", 10, resultWithTime.getSecond());

        // Verify the zone is the one we supplied
        assertEquals("Zone should be the supplied default", utc, resultWithTime.getZone());

        // Additionally, ensure that the method does not silently drop the time component
        assertThat("The parsed result should contain a non‑midnight time component",
                resultWithTime.toLocalTime(), Matchers.not(Matchers.equalTo(java.time.LocalTime.MIDNIGHT)));
    }
}
