package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class DateUtilities_parseDate_2_SBDTest {

    @Test
    public void testParseDate() {
        // 1. Null or blank input should return null
        assertNull(DateUtilities.parseDate(null, ZoneId.of("UTC"), false));
        assertNull(DateUtilities.parseDate("   ", ZoneId.of("UTC"), false));

        // 2. Numeric epoch milliseconds should be interpreted using the supplied default zone.
        //    1609459200000 ms = 2021‑01‑01T00:00:00Z.
        //    In America/New_York (UTC‑5) this is 2020‑12‑31T19:00:00‑05:00.
        String epochMillis = "1609459200000";
        ZonedDateTime fromEpoch = DateUtilities.parseDate(epochMillis, ZoneId.of("America/New_York"), false);
        assertEquals(2020, fromEpoch.getYear());
        assertEquals(12, fromEpoch.getMonthValue());
        assertEquals(31, fromEpoch.getDayOfMonth());
        assertEquals(19, fromEpoch.getHour());
        assertEquals(0, fromEpoch.getMinute());
        assertEquals(ZoneId.of("America/New_York"), fromEpoch.getZone());

        // 3. ISO‑8601 date‑time with an explicit offset should keep that offset, ignoring the default zone
        String isoWithOffset = "2022-03-15T13:45:30+02:00";
        ZonedDateTime isoResult = DateUtilities.parseDate(isoWithOffset, ZoneId.of("UTC"), false);
        assertEquals(2022, isoResult.getYear());
        assertEquals(3, isoResult.getMonthValue());
        assertEquals(15, isoResult.getDayOfMonth());
        assertEquals(13, isoResult.getHour());
        assertEquals(45, isoResult.getMinute());
        assertEquals(ZoneOffset.ofHours(2), isoResult.getOffset());

        // 4. When ensureDateTimeAlone is true, any trailing non‑date text must cause an exception
        String withGarbage = "2022-03-15T13:45:30 extra text";
        try {
            DateUtilities.parseDate(withGarbage, ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException due to extra non‑date content");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
