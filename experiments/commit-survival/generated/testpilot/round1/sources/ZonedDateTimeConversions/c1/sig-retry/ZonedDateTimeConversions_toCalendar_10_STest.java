package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;

public class ZonedDateTimeConversions_toCalendar_10_STest {

    @Test
    public void testToCalendar() {
        // Arrange: a known instant in UTC
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 1, 2,   // year, month, day
                3, 4, 5,      // hour, minute, second
                123_000_000,  // nanosecond (123 ms)
                ZoneId.of("UTC")
        );

        // Act: convert using the static method with a real Converter instance
        Converter converter = new Converter();               // non‑null converter to avoid NPE
        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, converter);

        // Assert: Calendar is not null and matches the ZonedDateTime instant and zone
        assertNotNull("Resulting Calendar should not be null", cal);
        assertEquals("Calendar epoch millis must match ZonedDateTime instant",
                zdt.toInstant().toEpochMilli(),
                cal.getTimeInMillis());
        assertEquals("Calendar time zone must be UTC",
                TimeZone.getTimeZone("UTC"),
                cal.getTimeZone());
    }
}
