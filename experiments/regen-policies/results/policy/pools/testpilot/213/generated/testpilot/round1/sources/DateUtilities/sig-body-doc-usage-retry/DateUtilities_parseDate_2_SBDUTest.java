package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class DateUtilities_parseDate_2_SBDUTest {

    @Test
    public void testParseDate() {
        ZoneId defaultZone = ZoneId.of("UTC");

        // 1. Null / empty input returns null
        assertNull(DateUtilities.parseDate(null, defaultZone, false));
        assertNull(DateUtilities.parseDate("   ", defaultZone, false));

        // 2. Simple numeric format (MM-DD-YYYY) – time defaults to start of day, zone = default
        ZonedDateTime simple = DateUtilities.parseDate("12-31-2023", defaultZone, false);
        assertNotNull(simple);
        assertEquals(2023, simple.getYear());
        assertEquals(12, simple.getMonthValue());
        assertEquals(31, simple.getDayOfMonth());
        assertEquals(0, simple.getHour());
        assertEquals(0, simple.getMinute());
        assertEquals(defaultZone, simple.getZone());

        // 3. ISO format with explicit offset – the offset overrides the supplied default zone
        ZonedDateTime withOffset = DateUtilities.parseDate("2023-12-31T15:30:00-05:00", defaultZone, false);
        assertNotNull(withOffset);
        // DateUtilities returns a ZoneId of the form "GMT-05:00" for a plain offset.
        assertEquals(ZoneId.of("GMT-05:00"), withOffset.getZone());
        assertEquals(15, withOffset.getHour());
        assertEquals(30, withOffset.getMinute());

        // 4. Extra non‑date text with strict mode should cause an IllegalArgumentException
        try {
            DateUtilities.parseDate("2023-12-31 extra", defaultZone, true);
            fail("Expected IllegalArgumentException because of extra content when ensureDateTimeAlone is true");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // 5. Same string in non‑strict mode parses the date and ignores the garbage
        ZonedDateTime nonStrict = DateUtilities.parseDate("2023-12-31 extra", defaultZone, false);
        assertNotNull(nonStrict);
        assertEquals(2023, nonStrict.getYear());
        assertEquals(12, nonStrict.getMonthValue());
        assertEquals(31, nonStrict.getDayOfMonth());

        // 6. Invalid time‑zone string in non‑strict mode falls back to the default zone
        ZonedDateTime badTz = DateUtilities.parseDate("2023-12-31 12:00 PSTX", defaultZone, false);
        assertNotNull(badTz);
        assertEquals(defaultZone, badTz.getZone());
        assertEquals(12, badTz.getHour());
        assertEquals(0, badTz.getMinute());
    }
}
