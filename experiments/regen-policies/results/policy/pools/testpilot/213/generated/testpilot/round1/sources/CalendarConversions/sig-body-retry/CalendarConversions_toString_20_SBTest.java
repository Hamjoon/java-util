package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class CalendarConversions_toString_20_SBTest {

    /**
     * Helper that creates a {@link Calendar} with the supplied date‑time fields,
     * nanosecond precision and the given {@link TimeZone}.
     */
    private static Calendar createCalendar(int year, int month, int day,
                                            int hour, int minute, int second,
                                            int nanoOfSecond, TimeZone tz) {
        // month is 0‑based for Calendar
        GregorianCalendar cal = new GregorianCalendar(tz);
        cal.setLenient(false);
        cal.clear();                                   // clear all fields first
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.MONTH, month);
        cal.set(Calendar.DAY_OF_MONTH, day);
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, second);

        // Split nanoseconds into millis + the remaining nanos (Calendar supports both)
        int millis = nanoOfSecond / 1_000_000;
        int nanosRemainder = nanoOfSecond % 1_000_000;
        cal.set(Calendar.MILLISECOND, millis);
        cal.set(Calendar.NANOSECOND, nanosRemainder);
        return cal;
    }

    @Test
    public void testToString() {
        // ------------------------------------------------------------
        // 1. Offset‑only zone (e.g. UTC‑05:00).  The formatter should
        //    produce a string without the "[VV]" part.
        // ------------------------------------------------------------
        TimeZone offsetTz = TimeZone.getTimeZone(ZoneOffset.ofHours(-5));
        Calendar offsetCal = createCalendar(
                2023, Calendar.MAY, 10,
                12, 34, 56,
                123_456_789,
                offsetTz);

        String offsetResult = CalendarConversions.toString(offsetCal, Mockito.mock(Converter.class));
        // Expected pattern: 2023-05-10T12:34:56.123456789-05:00
        assertEquals("2023-05-10T12:34:56.123456789-05:00", offsetResult);

        // ------------------------------------------------------------
        // 2. Full zone ID (contains '/'), e.g. America/New_York.
        //    The formatter should include the zone ID in brackets.
        // ------------------------------------------------------------
        TimeZone zoneTz = TimeZone.getTimeZone(ZoneId.of("America/New_York"));
        Calendar zoneCal = createCalendar(
                2023, Calendar.MAY, 10,
                12, 34, 56,
                123_456_789,
                zoneTz);

        String zoneResult = CalendarConversions.toString(zoneCal, Mockito.mock(Converter.class));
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
            TimeZone abbrevTz = TimeZone.getTimeZone("EST"); // short ID, offset -05:00
            Calendar abbrevCal = createCalendar(
                    2023, Calendar.MAY, 10,
                    12, 34, 56,
                    123_456_789,
                    abbrevTz);

            String abbrevResult = CalendarConversions.toString(abbrevCal, Mockito.mock(Converter.class));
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
