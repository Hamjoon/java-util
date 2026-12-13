package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link DateUtilities#parseDate(String)}.
 */
public class DateUtilities_parseDate_1_SBDTest {

    @Test
    public void testParseDate() {
        // Preserve the original default time zone so we can restore it after the test.
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            // Force a known default time zone (UTC) to make the test deterministic.
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 1. Null and empty input should return null.
            assertNull("parseDate(null) should return null", DateUtilities.parseDate(null));
            assertNull("parseDate(\"\") should return null", DateUtilities.parseDate(""));

            // 2. ISO‑8601 string with explicit UTC zone.
            String utcString = "2023-01-02T15:30:45Z";
            Date utcDate = DateUtilities.parseDate(utcString);
            Instant expectedUtcInstant = Instant.parse(utcString);
            assertNotNull("Date should not be null for a valid UTC string", utcDate);
            assertEquals("Parsed UTC instant does not match expected", Date.from(expectedUtcInstant), utcDate);

            // 3. ISO‑8601 string without a zone – should be interpreted using the system default (UTC in this test).
            String noZoneString = "2023-01-02T15:30:45";
            Date noZoneDate = DateUtilities.parseDate(noZoneString);
            // When no zone is supplied, the parser treats the string as being in the default zone.
            // With the default set to UTC, the expected instant is the same as the UTC string above.
            assertNotNull("Date should not be null for a valid string without zone", noZoneDate);
            assertEquals("Parsed date without zone should match UTC interpretation", utcDate, noZoneDate);
        } finally {
            // Restore the original default time zone regardless of test outcome.
            TimeZone.setDefault(originalTZ);
        }
    }
}
