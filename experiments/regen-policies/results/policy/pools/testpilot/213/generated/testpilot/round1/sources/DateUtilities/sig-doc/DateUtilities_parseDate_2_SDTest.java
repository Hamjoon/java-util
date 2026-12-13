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
        // 1. ISO instant with explicit UTC offset – default zone should be ignored
        String isoUtc = "2023-08-15T12:34:56Z";
        ZonedDateTime resultUtc = DateUtilities.parseDate(isoUtc, ZoneId.of("America/New_York"), false);
        ZonedDateTime expectedUtc = ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 0, ZoneOffset.UTC);
        assertEquals("Parsing ISO instant with Z should yield UTC ZonedDateTime", expectedUtc, resultUtc);

        // 2. ISO local date‑time without zone – default zone should be applied
        String isoLocal = "2023-08-15T12:34:56";
        ZoneId defaultZone = ZoneId.of("America/New_York");
        ZonedDateTime resultLocal = DateUtilities.parseDate(isoLocal, defaultZone, false);
        ZonedDateTime expectedLocal = ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 0, defaultZone);
        assertEquals("Parsing ISO local date‑time should use the supplied default zone", expectedLocal, resultLocal);

        // 3. ensureDateTimeAlone = true with extra non‑date content should throw IllegalArgumentException
        String withExtra = "2023-08-15T12:34:56 extra text";
        try {
            DateUtilities.parseDate(withExtra, defaultZone, true);
            fail("Expected IllegalArgumentException when extra non‑date content is present and ensureDateTimeAlone is true");
        } catch (IllegalArgumentException e) {
            // expected – optionally verify message contains hint about extra content
            assertTrue("Exception message should mention extra content",
                    e.getMessage().toLowerCase().contains("extra"));
        }
    }
}
