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
        // 1. Full ISO instant with explicit UTC zone, ensureDateTimeAlone = true
        ZonedDateTime utcResult = DateUtilities.parseDate(
                "2023-03-15T12:30:00Z",
                ZoneId.of("UTC"),
                true);
        assertNotNull("Result should not be null for a valid ISO instant", utcResult);
        // The parser returns a ZoneOffset of UTC (displayed as \"Z\"), not the named ZoneId \"UTC\"
        assertEquals("Zone should be UTC (ZoneOffset.UTC)", ZoneOffset.UTC, utcResult.getZone());
        assertEquals(2023, utcResult.getYear());
        assertEquals(3, utcResult.getMonthValue());
        assertEquals(15, utcResult.getDayOfMonth());
        assertEquals(12, utcResult.getHour());
        assertEquals(30, utcResult.getMinute());
        assertEquals(0, utcResult.getSecond());

        // 2. Date‑time without zone, default zone supplied, ensureDateTimeAlone = true
        ZoneId nyZone = ZoneId.of("America/New_York");
        ZonedDateTime nyResult = DateUtilities.parseDate(
                "2023-03-15 12:30:00",
                nyZone,
                true);
        assertNotNull("Result should not be null when default zone is applied", nyResult);
        assertEquals("Zone should be the supplied default zone", nyZone, nyResult.getZone());
        assertEquals(2023, nyResult.getYear());
        assertEquals(3, nyResult.getMonthValue());
        assertEquals(15, nyResult.getDayOfMonth());
        assertEquals(12, nyResult.getHour());
        assertEquals(30, nyResult.getMinute());
        assertEquals(0, nyResult.getSecond());

        // 3. Null input returns null
        assertNull("Null input should return null", DateUtilities.parseDate(null, ZoneId.of("UTC"), true));

        // 4. Empty string input returns null
        assertNull("Empty string input should return null", DateUtilities.parseDate("", ZoneId.of("UTC"), true));

        // 5. ensureDateTimeAlone = true should reject extra non‑date content
        try {
            DateUtilities.parseDate("2023-03-15T12:30:00Z extra", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException when extra content is present and ensureDateTimeAlone is true");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // 6. ensureDateTimeAlone = false should ignore extra content and still parse the date part
        ZonedDateTime tolerantResult = DateUtilities.parseDate(
                "2023-03-15T12:30:00Z extra",
                ZoneId.of("UTC"),
                false);
        assertNotNull("Result should be parsed when ensureDateTimeAlone is false", tolerantResult);
        // Again, the zone will be ZoneOffset.UTC (\"Z\")
        assertEquals("Parsed zone should be UTC (ZoneOffset.UTC)", ZoneOffset.UTC, tolerantResult.getZone());
        assertEquals(2023, tolerantResult.getYear());
        assertEquals(3, tolerantResult.getMonthValue());
        assertEquals(15, tolerantResult.getDayOfMonth());
        assertEquals(12, tolerantResult.getHour());
        assertEquals(30, tolerantResult.getMinute());
        assertEquals(0, tolerantResult.getSecond());
    }
}
