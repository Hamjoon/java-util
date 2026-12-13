package com.cedarsoftware.util;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class DateUtilities_parseDate_2_SBDTest {

    @Test
    public void testParseDate() {
        // 1. Null and empty input should return null
        assertNull(DateUtilities.parseDate(null, ZoneId.of("UTC"), false));
        assertNull(DateUtilities.parseDate("   ", ZoneId.of("UTC"), false));

        // 2. Epoch milliseconds string should be parsed using the supplied default zone
        long epochMillis = 1609459200000L; // 2021-01-01T00:00:00Z
        ZonedDateTime fromEpoch = DateUtilities.parseDate(String.valueOf(epochMillis),
                                                          ZoneId.of("America/New_York"),
                                                          false);
        assertNotNull(fromEpoch);
        assertEquals(ZoneId.of("America/New_York"), fromEpoch.getZone());
        assertEquals(2021, fromEpoch.getYear());
        assertEquals(1, fromEpoch.getMonthValue());
        assertEquals(1, fromEpoch.getDayOfMonth());
        assertEquals(0, fromEpoch.getHour());
        assertEquals(0, fromEpoch.getMinute());
        assertEquals(0, fromEpoch.getSecond());

        // 3. ISO date‑time with an explicit offset should be parsed correctly;
        //    the resulting instant must match the expected instant.
        ZonedDateTime expectedIso = ZonedDateTime.of(2022, 3, 14, 15, 9, 26, 0,
                                                     ZoneId.of("Europe/Paris"));
        ZonedDateTime parsedIso = DateUtilities.parseDate("2022-03-14T15:09:26+01:00",
                                                          ZoneId.of("UTC"),
                                                          false);
        assertNotNull(parsedIso);
        // The zone may be a ZoneOffset; compare the underlying instant.
        assertEquals(expectedIso.toInstant(), parsedIso.toInstant());

        // 4. When ensureDateTimeAlone is true, any trailing non‑date text must cause an exception.
        try {
            DateUtilities.parseDate("2022-03-14 extra", ZoneId.of("UTC"), true);
            fail("Expected IllegalArgumentException due to extra non‑date content");
        } catch (IllegalArgumentException ignored) {
            // Expected path
        }
    }
}
