package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DateUtilities_parseDate_2_SBDTest {

    @Test
    public void testParseDate() {
        // 1. Null or empty input returns null
        assertNull(DateUtilities.parseDate(null, ZoneId.of("UTC"), false));
        assertNull(DateUtilities.parseDate("   ", ZoneId.of("UTC"), false));

        // 2. All‑digits epoch milliseconds are interpreted correctly
        ZonedDateTime epochUtc = DateUtilities.parseDate("0", ZoneId.of("UTC"), false);
        assertNotNull(epochUtc);
        assertEquals(Instant.EPOCH, epochUtc.toInstant());
        assertEquals(ZoneId.of("UTC"), epochUtc.getZone());

        // 3. ISO‑8601 with explicit Zulu zone – default zone should be ignored
        ZonedDateTime isoZ = DateUtilities.parseDate("2023-08-15T12:34:56Z", ZoneId.of("America/New_York"), false);
        assertNotNull(isoZ);
        assertEquals(Instant.parse("2023-08-15T12:34:56Z"), isoZ.toInstant());
        // The resulting zone should be UTC because the string contains “Z”
        assertEquals(ZoneId.of("Z"), isoZ.getZone());

        // 4. ISO‑8601 without zone – default zone is applied
        ZoneId nyZone = ZoneId.of("America/New_York");
        ZonedDateTime isoNoZone = DateUtilities.parseDate("2023-08-15T12:00:00", nyZone, false);
        assertNotNull(isoNoZone);
        assertEquals(Instant.parse("2023-08-15T16:00:00Z"), isoNoZone.toInstant()); // 12:00 in NY = 16:00 UTC
        assertEquals(nyZone, isoNoZone.getZone());

        // 5. ensureDateTimeAlone = true should reject extra non‑date content
        try {
            DateUtilities.parseDate("2023-08-15 extra", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException due to extra content");
        } catch (IllegalArgumentException e) {
            // Adjusted to match the actual exception message produced by DateUtilities
            assertThat(e.getMessage(), containsString("Issue parsing date-time"));
        }

        // 6. ensureDateTimeAlone = false tolerates extra whitespace but not non‑date characters
        // (whitespace is trimmed before the check, so this should succeed)
        ZonedDateTime withSpaces = DateUtilities.parseDate(" 2023-08-15T00:00:00 ", ZoneId.of("UTC"), false);
        assertNotNull(withSpaces);
        assertEquals(Instant.parse("2023-08-15T00:00:00Z"), withSpaces.toInstant());
    }
}
