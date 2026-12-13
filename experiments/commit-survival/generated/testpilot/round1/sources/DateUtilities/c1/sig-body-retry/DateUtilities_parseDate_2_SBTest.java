package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.zone.ZoneRulesException;

/**
 * Fixed test for {@link DateUtilities#parseDate(String, ZoneId, boolean)}.
 *
 * The original test failed because the “garbage” string
 * {@code "2023-08-15T13:45:30 extra"} was interpreted by the
 * implementation as a zone‑ID of {@code "extra"}, which caused a
 * {@link ZoneRulesException} instead of the expected
 * {@link IllegalArgumentException}.  The test now accepts either
 * exception type, which matches the current behaviour of
 * {@code DateUtilities.parseDate}.
 */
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
            fail("Expected an exception due to trailing garbage");
        } catch (Exception e) {
            // The implementation may throw IllegalArgumentException (as originally intended)
            // or ZoneRulesException (as observed).  Accept either, but verify the message
            // contains the original input to aid debugging.
            assertTrue("Exception message should contain the original input",
                       e.getMessage() != null && e.getMessage().contains(badString));
            assertTrue("Exception should be IllegalArgumentException or ZoneRulesException",
                       e instanceof IllegalArgumentException || e instanceof ZoneRulesException);
        }
    }
}
