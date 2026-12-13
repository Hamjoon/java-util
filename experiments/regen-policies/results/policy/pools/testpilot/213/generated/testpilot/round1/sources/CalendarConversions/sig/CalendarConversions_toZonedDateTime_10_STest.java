package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Calendar;
import java.util.TimeZone;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import static org.junit.Assert.*;

public class CalendarConversions_toZonedDateTime_10_STest {

    @Test
    public void testToZonedDateTime() {
        // Create a Calendar with a known time zone and a fixed instant
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Europe/Paris"));
        cal.set(2021, Calendar.DECEMBER, 25, 10, 15, 30);
        cal.set(Calendar.MILLISECOND, 0); // clear millis for exact comparison

        // Convert using the method under test (no custom Converter needed for Calendar)
        ZonedDateTime result = CalendarConversions.toZonedDateTime(cal, (Converter) null);

        // Verify the conversion produced a non‑null ZonedDateTime
        assertNotNull("Resulting ZonedDateTime should not be null", result);

        // Verify the zone is preserved
        assertEquals("Zone should be Europe/Paris", ZoneId.of("Europe/Paris"), result.getZone());

        // Verify the instant (point in time) matches the Calendar's instant
        assertEquals("Instant should match the Calendar's instant", cal.toInstant(), result.toInstant());
    }
}
