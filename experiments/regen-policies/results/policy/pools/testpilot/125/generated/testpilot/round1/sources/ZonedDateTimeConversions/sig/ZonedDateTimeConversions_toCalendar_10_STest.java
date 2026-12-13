package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link ZonedDateTimeConversions#toCalendar(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toCalendar_10_STest {

    @Test
    public void testToCalendar() {
        // Arrange – a known ZonedDateTime in a specific zone
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 15,               // year, month, day
                10, 30, 45, 123_456_789,   // hour, minute, second, nanosecond
                ZoneId.of("America/New_York")
        );

        // A dummy Converter – the method under test does not use it for ZonedDateTime,
        // but the signature requires a non‑null argument.
        Converter dummyConverter = new Converter() {
            @Override public Object convert(Object from, Class<?> toClass) { return null; }
        };

        // Act – convert the ZonedDateTime to a Calendar
        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, dummyConverter);

        // Assert – the Calendar represents the same instant and zone as the original ZonedDateTime
        assertNotNull("Resulting Calendar should not be null", cal);
        assertEquals("Calendar time (epoch millis) must match ZonedDateTime",
                zdt.toInstant().toEpochMilli(), cal.getTimeInMillis());

        // Calendar stores milliseconds, so we compare the millisecond part separately
        assertEquals("Millisecond field must match", 123, cal.get(Calendar.MILLISECOND));

        // Verify date‑time fields
        assertEquals("Year must match", 2023, cal.get(Calendar.YEAR));
        // Calendar months are zero‑based
        assertEquals("Month must match", Calendar.MAY, cal.get(Calendar.MONTH));
        assertEquals("Day of month must match", 15, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals("Hour of day must match", 10, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute must match", 30, cal.get(Calendar.MINUTE));
        assertEquals("Second must match", 45, cal.get(Calendar.SECOND));

        // Verify the time‑zone
        TimeZone tz = cal.getTimeZone();
        assertEquals("Time‑zone ID must match", "America/New_York", tz.getID());
    }
}
