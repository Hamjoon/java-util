package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class StringConversions_toCalendar_28_SBTest {

    @Test
    public void testToCalendar() {
        // ISO‑8601 instant string that StringConversions.toZonedDateTime can parse
        String isoInstant = "2023-03-25T12:30:00Z";

        // Create a mock Converter and a mock Options (no deep stubs!)
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);

        // Wire the mocks together and return a real ZoneId from the Options mock
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("America/New_York"));

        // Call the method under test
        Calendar cal = StringConversions.toCalendar(isoInstant, converter);

        // Verify a non‑null Calendar is returned
        assertNotNull("Calendar should not be null", cal);

        // The instant represented by the Calendar must be identical to the original instant
        long expectedMillis = Instant.parse(isoInstant).toEpochMilli();
        assertEquals("Calendar should represent the same instant as the input string",
                expectedMillis, cal.getTimeInMillis());

        // The Calendar's TimeZone must match the ZoneId supplied by the Converter
        TimeZone expectedTz = TimeZone.getTimeZone("America/New_York");
        assertEquals("Calendar should use the converter's ZoneId",
                expectedTz.getID(), cal.getTimeZone().getID());

        // As an additional sanity check, verify the hour field reflects the zone conversion
        // 12:30 UTC -> 08:30 in America/New_York on 2023‑03‑25 (EDT, UTC‑4)
        assertEquals("Hour of day should be converted to the target zone",
                8, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute should remain unchanged after zone conversion",
                30, cal.get(Calendar.MINUTE));
    }
}
