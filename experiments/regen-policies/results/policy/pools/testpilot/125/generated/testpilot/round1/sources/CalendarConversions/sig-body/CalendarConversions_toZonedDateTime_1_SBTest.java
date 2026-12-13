package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toZonedDateTime_1_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – create a Calendar with a known instant and time‑zone
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Calendar cal = new GregorianCalendar(tz);
        cal.set(Calendar.YEAR, 2023);
        cal.set(Calendar.MONTH, Calendar.JANUARY); // 0‑based
        cal.set(Calendar.DAY_OF_MONTH, 15);
        cal.set(Calendar.HOUR_OF_DAY, 12);
        cal.set(Calendar.MINUTE, 34);
        cal.set(Calendar.SECOND, 56);
        cal.set(Calendar.MILLISECOND, 0);
        cal.clear(Calendar.ZONE_OFFSET); // ensure the zone offset is derived from the TimeZone

        // Expected ZonedDateTime built the same way the production code does it
        ZonedDateTime expected = cal.toInstant().atZone(tz.toZoneId());

        // Act – invoke the method under test
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime actual = CalendarConversions.toZonedDateTime(cal, mockConverter);

        // Assert – the conversion result must match the expected value
        assertEquals("Converted ZonedDateTime should match expected instant", expected.toInstant(), actual.toInstant());
        assertEquals("Converted ZonedDateTime should retain the original ZoneId", expected.getZone(), actual.getZone());

        // Additional check – passing a non‑Calendar object should result in a ClassCastException
        try {
            CalendarConversions.toZonedDateTime("not a calendar", mockConverter);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected path – test passes
        }
    }
}
