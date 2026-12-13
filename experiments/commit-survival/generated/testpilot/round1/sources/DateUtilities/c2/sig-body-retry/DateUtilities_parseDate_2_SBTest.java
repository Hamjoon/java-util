package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.Instant;

public class DateUtilities_parseDate_2_SBTest {

    @Test
    public void testParseDate() {
        ZoneId defaultZone = ZoneId.of("UTC");

        // 1. Numeric epoch milliseconds – should be interpreted in the default zone
        String epochStr = "0";
        ZonedDateTime fromEpoch = DateUtilities.parseDate(epochStr, defaultZone, true);
        assertEquals(Instant.ofEpochMilli(0).atZone(defaultZone), fromEpoch);

        // 2. Full ISO‑8601 date‑time with explicit offset – should preserve the offset
        String iso = "2023-08-15T13:45:30+02:00";
        ZonedDateTime expectedIso = ZonedDateTime.of(
                2023, 8, 15,
                13, 45, 30, 0,
                ZoneOffset.ofHours(2));

        ZonedDateTime parsedIso = DateUtilities.parseDate(iso, defaultZone, true);

        // Compare the instant (moment in time) and the offset separately.
        // ZonedDateTime.equals also checks the ZoneId, which may differ in representation
        // (e.g., "+02:00" vs "GMT+02:00").
        assertEquals("Instants differ", expectedIso.toInstant(), parsedIso.toInstant());
        assertEquals("Offsets differ", expectedIso.getOffset(), parsedIso.getOffset());

        // 3. When ensureDateTimeAlone is true, extra trailing characters must cause an exception
        String bad = "2023-08-15T13:45:30Z extra";
        try {
            DateUtilities.parseDate(bad, defaultZone, true);
            fail("Expected IllegalArgumentException due to extra characters after a valid date‑time");
        } catch (IllegalArgumentException e) {
            // The exact message is implementation‑dependent; we only assert that it mentions the input string
            assertThat(e.getMessage(), Matchers.containsString("2023-08-15T13:45:30Z"));
        }
    }
}
