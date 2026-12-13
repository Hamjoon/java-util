package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;

public class DateUtilities_parseDate_2_SBUTest {

    @Test
    public void testParseDate() {
        // Default zone for tests
        ZoneId utc = ZoneId.of("UTC");

        // 1. Simple ISO date, no time, ensureDateTimeAlone = true
        ZonedDateTime isoDate = DateUtilities.parseDate("2023-12-31", utc, true);
        ZonedDateTime expectedIso = ZonedDateTime.of(2023, 12, 31, 0, 0, 0, 0, utc);
        assertEquals("ISO date should be parsed at start of day in default zone", expectedIso, isoDate);

        // 2. Full Unix format with explicit EST zone, ensureDateTimeAlone = true
        // DateUtilities maps the abbreviation "EST" to the zone "America/Panama"
        // (both have a -05:00 offset, but the zone ID differs).
        ZonedDateTime unixDate = DateUtilities.parseDate("Sat Jan 6 11:06:10 EST 2024", utc, true);
        ZoneId estMapped = ZoneId.of("America/Panama");
        ZonedDateTime expectedUnix = ZonedDateTime.of(2024, 1, 6, 11, 6, 10, 0, estMapped);
        assertEquals("Unix style date should retain the EST zone mapping used by DateUtilities",
                     expectedUnix, unixDate);

        // 3. Garbage after a valid date when ensureDateTimeAlone = true should cause an exception
        try {
            DateUtilities.parseDate("2023-12-31 abc", utc, true);
            fail("Expected IllegalArgumentException due to trailing garbage");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention unable to parse",
                       e.getMessage().contains("Unable to parse"));
        }

        // 4. Same string with ensureDateTimeAlone = false should ignore the garbage and parse the date
        ZonedDateTime tolerantParse = DateUtilities.parseDate("2023-12-31 abc", utc, false);
        assertEquals("When ensureDateTimeAlone is false, trailing garbage is ignored",
                     expectedIso, tolerantParse);
    }
}
