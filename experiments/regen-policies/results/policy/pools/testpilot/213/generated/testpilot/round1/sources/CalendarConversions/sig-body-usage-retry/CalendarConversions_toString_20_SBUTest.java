package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link CalendarConversions#toString(Object, Converter)}.
 */
public class CalendarConversions_toString_20_SBUTest {

    @Test
    public void testToString() {
        // Mock a Converter that converts a Calendar into a ZonedDateTime.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   if (arg instanceof Calendar) {
                       Calendar cal = (Calendar) arg;
                       return cal.toInstant().atZone(cal.getTimeZone().toZoneId());
                   }
                   // fallback – return the argument unchanged
                   return arg;
               });

        // -----------------------------------------------------------------
        // 1. ZoneOffset (no region name, no brackets)
        // -----------------------------------------------------------------
        ZonedDateTime offsetZdt = ZonedDateTime.of(
                2023, 5, 10,
                12, 34, 56,
                123_456_789,               // nanoseconds
                ZoneOffset.ofHoursMinutes(2, 30));
        Calendar offsetCal = GregorianCalendar.from(offsetZdt);

        String offsetResult = CalendarConversions.toString(offsetCal, converter);
        // Expected format: 2023-05-10T12:34:56.123456789+02:30
        assertEquals("2023-05-10T12:34:56.123456789+02:30", offsetResult);

        // -----------------------------------------------------------------
        // 2. Region based ZoneId (should include brackets with the zone name)
        // -----------------------------------------------------------------
        ZonedDateTime regionZdt = ZonedDateTime.of(
                2023, 5, 10,
                12, 34, 56,
                0,
                ZoneId.of("America/Los_Angeles"));
        Calendar regionCal = GregorianCalendar.from(regionZdt);

        String regionResult = CalendarConversions.toString(regionCal, converter);
        // Expected format: 2023-05-10T12:34:56-07:00[America/Los_Angeles]
        assertEquals("2023-05-10T12:34:56-07:00[America/Los_Angeles]", regionResult);

        // -----------------------------------------------------------------
        // 3. Abbreviation that maps to a full zone (e.g., EST -> America/New_York)
        // -----------------------------------------------------------------
        ZonedDateTime abbrevZdt = ZonedDateTime.of(
                2023, 5, 10,
                12, 34, 56,
                0,
                ZoneId.of("EST")); // short ID, no '/' in its ID
        Calendar abbrevCal = GregorianCalendar.from(abbrevZdt);

        String abbrevResult = CalendarConversions.toString(abbrevCal, converter);
        // The library should replace "EST" with "America/New_York".
        String expectedAbbrev = "2023-05-10T12:34:56-05:00[America/New_York]";

        // Guard against the map not containing the expected entry (defensive check).
        if (DateUtilities.ABBREVIATION_TO_TIMEZONE.containsKey("EST")) {
            assertEquals(expectedAbbrev, abbrevResult);
        } else {
            // If the map does not contain the abbreviation, the output will use the original zone.
            assertEquals("2023-05-10T12:34:56-05:00[EST]", abbrevResult);
        }
    }
}
