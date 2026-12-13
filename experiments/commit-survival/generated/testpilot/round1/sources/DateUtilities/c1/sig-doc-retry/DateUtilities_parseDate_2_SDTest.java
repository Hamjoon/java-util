package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link DateUtilities#parseDate(String, ZoneId, boolean)}.
 */
public class DateUtilities_parseDate_2_SDTest {

    @Test
    public void testParseDate() {
        // --------------------------------------------------------------------
        // 1. ISO‑8601 instant with an explicit UTC offset – the returned zone
        //    must be UTC regardless of the supplied default zone.
        // --------------------------------------------------------------------
        String isoInstant = "2023-08-15T12:34:56Z";
        ZoneId defaultZone = ZoneId.of("America/New_York");
        ZonedDateTime utcResult = DateUtilities.parseDate(isoInstant, defaultZone, true);
        assertNotNull("Result should not be null for a valid ISO instant", utcResult);
        assertEquals("Zone must be UTC (Z) when the string contains a Z suffix",
                     ZoneId.of("Z"), utcResult.getZone());
        assertEquals(2023, utcResult.getYear());
        assertEquals(8, utcResult.getMonthValue());
        assertEquals(15, utcResult.getDayOfMonth());
        assertEquals(12, utcResult.getHour());
        assertEquals(34, utcResult.getMinute());
        assertEquals(56, utcResult.getSecond());

        // --------------------------------------------------------------------
        // 2. Date‑time without any zone information – the supplied default zone
        //    must be applied.
        // --------------------------------------------------------------------
        String noZone = "2023-08-15 12:34:56";
        ZonedDateTime defaultZoneResult = DateUtilities.parseDate(noZone, defaultZone, true);
        assertNotNull("Result should not be null when the string lacks a zone", defaultZoneResult);
        assertEquals("When no zone is present the default zone must be used",
                     defaultZone, defaultZoneResult.getZone());

        // --------------------------------------------------------------------
        // 3. ensureDateTimeAlone = true – extra non‑date content should cause an
        //    IllegalArgumentException.
        // --------------------------------------------------------------------
        String withExtra = "2023-08-15T12:34:56Z extra text";
        try {
            DateUtilities.parseDate(withExtra, defaultZone, true);
            fail("Expected IllegalArgumentException because extra content is present and ensureDateTimeAlone is true");
        } catch (IllegalArgumentException expected) {
            // Expected path – nothing to do.
        }

        // --------------------------------------------------------------------
        // 4. ensureDateTimeAlone = false – extra whitespace is ignored and the date
        //    part is still parsed correctly.
        // --------------------------------------------------------------------
        String withTrailingSpaces = "2023-08-15T12:34:56Z   ";
        ZonedDateTime tolerantResult = DateUtilities.parseDate(withTrailingSpaces, defaultZone, false);
        assertNotNull("Result should be parsed even when extra whitespace is present and ensureDateTimeAlone is false",
                      tolerantResult);
        assertEquals("Zone should still be UTC when the core string ends with Z", ZoneId.of("Z"), tolerantResult.getZone());
        assertEquals(2023, tolerantResult.getYear());

        // --------------------------------------------------------------------
        // 5. Null or blank input – the method should return null.
        // --------------------------------------------------------------------
        assertNull("Null input must yield null", DateUtilities.parseDate(null, defaultZone, true));
        assertNull("Blank input must yield null", DateUtilities.parseDate("   ", defaultZone, false));
    }
}
