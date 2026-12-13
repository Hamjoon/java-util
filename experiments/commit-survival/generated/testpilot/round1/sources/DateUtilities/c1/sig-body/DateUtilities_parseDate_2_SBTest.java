package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.Instant;

public class DateUtilities_parseDate_2_SBTest {

    @Test
    public void testParseDate() {
        // 1. ISO date‑time with explicit offset
        String isoWithOffset = "2023-08-15T13:45:30+02:00";
        ZoneId defaultZone = ZoneId.of("UTC");
        ZonedDateTime zdt = DateUtilities.parseDate(isoWithOffset, defaultZone, true);
        assertNotNull(zdt);
        assertEquals(2023, zdt.getYear());
        assertEquals(8, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(13, zdt.getHour());
        assertEquals(45, zdt.getMinute());
        assertEquals(30, zdt.getSecond());
        assertEquals(ZoneOffset.of("+02:00"), zdt.getOffset());

        // 2. Milliseconds‑since‑epoch string (all‑digits path)
        String epochMillis = String.valueOf(zdt.toInstant().toEpochMilli());
        ZonedDateTime fromEpoch = DateUtilities.parseDate(epochMillis, defaultZone, true);
        assertNotNull(fromEpoch);
        // The instant must be identical, but the zone should be the supplied default (UTC)
        assertEquals(zdt.toInstant(), fromEpoch.toInstant());
        assertEquals(defaultZone, fromEpoch.getZone());

        // 3. Ensure garbage detection when ensureDateTimeAlone = true
        String badString = "2023-08-15T13:45:30 extra";
        try {
            DateUtilities.parseDate(badString, defaultZone, true);
            fail("Expected IllegalArgumentException due to trailing garbage");
        } catch (IllegalArgumentException e) {
            // Expected – verify message contains the original input
            assertTrue(e.getMessage().contains(badString));
        }
    }
}
