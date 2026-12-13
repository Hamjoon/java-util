package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

public class DateUtilities_parseDate_2_SDTest {

    @Test
    public void testParseDate() {
        // 1. Parse an ISO‑8601 instant with explicit UTC offset.
        String isoInstant = "2023-08-15T12:34:56Z";
        ZoneId defaultZone = ZoneId.of("America/New_York"); // should be ignored because Z is present
        ZonedDateTime resultInstant = DateUtilities.parseDate(isoInstant, defaultZone, false);
        ZonedDateTime expectedInstant = ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 0, ZoneOffset.UTC);
        assertEquals("Parsed UTC instant should match expected value", expectedInstant, resultInstant);

        // 2. Parse a date‑time without any zone information – default zone should be applied.
        String noZone = "2023-08-15T12:34:56";
        ZonedDateTime resultNoZone = DateUtilities.parseDate(noZone, defaultZone, false);
        ZonedDateTime expectedNoZone = ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 0, defaultZone);
        assertEquals("When no zone is supplied, default zone should be used", expectedNoZone, resultNoZone);

        // 3. Ensure that excess non‑date content triggers an IllegalArgumentException when
        //    ensureDateTimeAlone is true.
        String badInput = "2023-08-15T12:34:56 extra text";
        try {
            DateUtilities.parseDate(badInput, defaultZone, true);
            fail("Expected IllegalArgumentException due to extra non‑date content");
        } catch (IllegalArgumentException e) {
            // Expected path – we only need to verify that an exception is thrown.
            // Some implementations include a helpful message; ensure it is not null.
            assertNotNull("Exception message should not be null", e.getMessage());
        }
    }
}
