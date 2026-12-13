package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Map;

import static org.junit.Assert.*;

public class CalendarConversions_toString_20_SBTest {

    @Test
    public void testToString() {
        // ------------------------------------------------------------
        // 1. Offset‑only zone (e.g. UTC‑05:00).  The formatter should
        //    produce a string without the "[VV]" part.
        // ------------------------------------------------------------
        ZonedDateTime offsetZdt = ZonedDateTime.of(
                2023, 5, 10,
                12, 34, 56, 123_456_789,          // 123 456 789 ns = .123456789
                ZoneOffset.ofHours(-5));

        String offsetResult = CalendarConversions.toString(offsetZdt, Mockito.mock(Converter.class));
        // Expected pattern: 2023-05-10T12:34:56.123456789-05:00
        assertEquals("2023-05-10T12:34:56.123456789-05:00", offsetResult);

        // ------------------------------------------------------------
        // 2. Full zone ID (contains '/'), e.g. America/New_York.
        //    The formatter should include the zone ID in brackets.
        // ------------------------------------------------------------
        ZonedDateTime zoneZdt = ZonedDateTime.of(
                2023, 5, 10,
                12, 34, 56, 123_456_789,
                ZoneId.of("America/New_York"));   // DST in May → offset -04:00

        String zoneResult = CalendarConversions.toString(zoneZdt, Mockito.mock(Converter.class));
        // Expected pattern: 2023-05-10T12:34:56.123456789-04:00[America/New_York]
        assertEquals("2023-05-10T12:34:56.123456789-04:00[America/New_York]", zoneResult);

        // ------------------------------------------------------------
        // 3. Abbreviation handling.
        //    The input zone ID does NOT contain '/', e.g. "EST".
        //    CalendarConversions should look up the full zone name from
        //    DateUtilities.ABBREVIATION_TO_TIMEZONE and re‑format using it.
        // ------------------------------------------------------------
        // Save original map content and restore it after the test.
        Map<String, String> abbrevMap = DateUtilities.ABBREVIATION_TO_TIMEZONE;
        String previous = abbrevMap.put("EST", "America/New_York");
        try {
            ZonedDateTime abbrevZdt = ZonedDateTime.of(
                    2023, 5, 10,
                    12, 34, 56, 123_456_789,
                    ZoneId.of("EST"));               // short ID, offset -05:00

            String abbrevResult = CalendarConversions.toString(abbrevZdt, Mockito.mock(Converter.class));
            // After conversion the zone should be the full one, thus the same as case 2.
            assertEquals("2023-05-10T12:34:56.123456789-04:00[America/New_York]", abbrevResult);
        } finally {
            // Restore original mapping (or remove if it was not present before).
            if (previous == null) {
                abbrevMap.remove("EST");
            } else {
                abbrevMap.put("EST", previous);
            }
        }
    }
}
