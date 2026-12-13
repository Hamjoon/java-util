package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link ZonedDateTimeConversions#toCalendar(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toCalendar_10_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: create a known ZonedDateTime
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,      // year, month, day
                15, 30, 45,       // hour, minute, second
                123_456_789,      // nanosecond
                ZoneId.of("America/New_York") // original zone (irrelevant for conversion)
        );

        // Preserve the original default time‑zone so we can restore it after the test
        TimeZone originalDefault = TimeZone.getDefault();
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone.setDefault(utc);

        // Mock a Converter that returns null options (the conversion will fall back to the default TZ)
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(null);

        try {
            // Act: invoke the conversion
            Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, converter);

            // Assert: Calendar should use the (default) UTC time‑zone
            assertEquals("Calendar time zone should be UTC", utc, cal.getTimeZone());

            // Assert: Calendar's epoch millis must match the ZonedDateTime's instant
            long expectedMillis = zdt.toInstant().toEpochMilli();
            assertEquals("Calendar millis should match ZonedDateTime instant",
                         expectedMillis, cal.getTimeInMillis());

            // Additional sanity check: fields correspond to the same instant in UTC
            assertEquals("Year field in UTC", 2023, cal.get(Calendar.YEAR));
            assertEquals("Month field in UTC (0‑based)", Calendar.MAY, cal.get(Calendar.MONTH));
            assertEquals("Day of month in UTC", 10, cal.get(Calendar.DAY_OF_MONTH));
            // 15:30 EDT = 19:30 UTC
            assertEquals("Hour of day in UTC", 19, cal.get(Calendar.HOUR_OF_DAY));
            assertEquals("Minute in UTC", 30, cal.get(Calendar.MINUTE));
            assertEquals("Second in UTC", 45, cal.get(Calendar.SECOND));
        } finally {
            // Restore the original default time‑zone to avoid side‑effects on other tests
            TimeZone.setDefault(originalDefault);
        }
    }
}
