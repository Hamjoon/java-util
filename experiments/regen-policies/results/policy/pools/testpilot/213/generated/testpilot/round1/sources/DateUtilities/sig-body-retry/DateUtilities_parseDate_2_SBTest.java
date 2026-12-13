package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;

/**
 * Tests for {@link DateUtilities#parseDate(String, ZoneId, boolean)}.
 */
public class DateUtilities_parseDate_2_SBTest {

    @Test
    public void testParseDate() {
        // 1. ISO‑8601 format with explicit UTC zone
        ZonedDateTime zdtIso = DateUtilities.parseDate(
                "2023-08-15T13:45:30Z",
                ZoneId.of("UTC"),
                true);
        ZonedDateTime expectedIso = ZonedDateTime.ofInstant(
                Instant.parse("2023-08-15T13:45:30Z"),
                ZoneId.of("UTC"));
        // Compare the instants – the zone ID may differ (e.g., Z vs UTC) but the moment in time must be identical
        assertEquals("ISO‑8601 parsing failed (instant mismatch)",
                expectedIso.toInstant(),
                zdtIso.toInstant());

        // 2. Pure epoch‑millis string – should be interpreted using the supplied default zone
        String epochMillis = "1692103530000"; // corresponds to 2023‑08‑15T13:45:30Z
        ZonedDateTime zdtEpoch = DateUtilities.parseDate(
                epochMillis,
                ZoneId.of("America/New_York"),
                true);
        ZonedDateTime expectedEpoch = ZonedDateTime.ofInstant(
                Instant.ofEpochMilli(Long.parseLong(epochMillis)),
                ZoneId.of("America/New_York"));
        // Again compare only the instant, not the zone ID
        assertEquals("Epoch‑millis parsing failed (instant mismatch)",
                expectedEpoch.toInstant(),
                zdtEpoch.toInstant());

        // 3. Strict mode – extra garbage after a valid date should cause an exception
        try {
            DateUtilities.parseDate("2023-08-15abc", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException for garbage after date in strict mode");
        } catch (IllegalArgumentException e) {
            // Expected path – verify the message contains the original input
            assertTrue("Exception message should reference the input string",
                    e.getMessage().contains("2023-08-15abc"));
        }
    }
}
