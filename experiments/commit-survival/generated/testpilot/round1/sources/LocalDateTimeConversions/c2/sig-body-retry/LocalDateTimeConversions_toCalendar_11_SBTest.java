package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests the {@code LocalDateTimeConversions.toCalendar(Object, Converter)} method.
 */
public class LocalDateTimeConversions_toCalendar_11_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – create a known ZonedDateTime in UTC
        ZonedDateTime zonedDateTime = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 0,             // hour, minute, second, nano
                ZoneId.of("UTC"));         // zone

        // Force the JVM default time‑zone to UTC so that the conversion (which falls back
        // to the default zone when no Converter/Options are supplied) uses UTC.
        TimeZone originalDefault = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // Act – invoke the method under test (no Converter supplied)
            Calendar calendar = LocalDateTimeConversions.toCalendar(zonedDateTime, null);

            // Assert – the Calendar should reflect the same instant and time‑zone
            assertNotNull("Calendar should not be null", calendar);
            assertEquals("Time zone must be UTC",
                    TimeZone.getTimeZone("UTC"), calendar.getTimeZone());

            long expectedMillis = zonedDateTime.toInstant().toEpochMilli();
            assertEquals("Calendar milliseconds must match ZonedDateTime instant",
                    expectedMillis, calendar.getTimeInMillis());

            // Additional field checks for sanity
            assertEquals(2023, calendar.get(Calendar.YEAR));
            assertEquals(Calendar.MAY, calendar.get(Calendar.MONTH)); // MONTH is zero‑based
            assertEquals(10, calendar.get(Calendar.DAY_OF_MONTH));
            assertEquals(15, calendar.get(Calendar.HOUR_OF_DAY));
            assertEquals(30, calendar.get(Calendar.MINUTE));
            assertEquals(45, calendar.get(Calendar.SECOND));
        } finally {
            // Restore the original default time‑zone to avoid side‑effects on other tests
            TimeZone.setDefault(originalDefault);
        }
    }
}
