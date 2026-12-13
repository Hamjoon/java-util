package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;

public class DateUtilities_parseDate_2_SDUTest {

    @Test
    public void testParseDate() {
        ZoneId utc = ZoneId.of("UTC");

        // 1. Basic parsing – month/day/year with default zone, ensureDateTimeAlone = true
        ZonedDateTime zdt = DateUtilities.parseDate("12-31-2023", utc, true);
        assertNotNull("Parsed date should not be null", zdt);
        assertEquals("Year should be 2023", 2023, zdt.getYear());
        assertEquals("Month should be December (12)", 12, zdt.getMonthValue());
        assertEquals("Day should be 31", 31, zdt.getDayOfMonth());
        assertEquals("Zone should be the supplied default (UTC)", utc, zdt.getZone());

        // 2. allow extra non‑date content when ensureDateTimeAlone = false
        ZonedDateTime zdtWithNoise = DateUtilities.parseDate("2023-12-31 some extra text", utc, false);
        assertNotNull("Parsed date with extra text should not be null when ensureDateTimeAlone is false", zdtWithNoise);
        assertEquals("Year should still be 2023", 2023, zdtWithNoise.getYear());

        // 3. reject extra non‑date content when ensureDateTimeAlone = true
        try {
            DateUtilities.parseDate("2023-12-31 extra", utc, true);
            fail("Expected IllegalArgumentException when extra content is present and ensureDateTimeAlone is true");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }

        // 4. null or empty input should return null
        assertNull("Null input should return null", DateUtilities.parseDate(null, utc, true));
        assertNull("Empty string input should return null", DateUtilities.parseDate("", utc, true));
    }
}
