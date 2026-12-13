package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.LocalDate;

/**
 * Tests for {@link DateUtilities#parseDate(String, ZoneId, boolean)}.
 * The test covers a successful parse of a simple date string and verifies that
 * an {@code IllegalArgumentException} is thrown when the method is asked to
 * ensure the input contains no time component.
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
        // 2) Parsing a date‑time string while requesting date‑only only should fail
        // ------------------------------------------------------------
        try {
            // This string contains a time component; with ensureDateTimeAlone = true
            // the method is expected to reject it.
            DateUtilities.parseDate("Sat Jan 6 11:06:10 EST 2024", utc, true);
            fail("Expected IllegalArgumentException because the input contains a time component");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the presence of a time component
            assertThat(e.getMessage(), Matchers.containsString("time"));
        }
    }
}
