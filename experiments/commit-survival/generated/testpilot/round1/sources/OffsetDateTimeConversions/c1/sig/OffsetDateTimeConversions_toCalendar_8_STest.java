package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toCalendar_8_STest {

    @Test
    public void testToCalendar() {
        // Arrange: a known OffsetDateTime with a non‑UTC offset
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 1, 2,   // year, month, day
                3, 4, 5,      // hour, minute, second
                123_000_000,  // nanosecond (123 ms)
                ZoneOffset.ofHours(2) // +02:00 offset
        );

        // A mock Converter – the method under test does not use it for OffsetDateTime,
        // but the signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Calendar calendar = OffsetDateTimeConversions.toCalendar(offsetDateTime, mockConverter);

        // Assert: the Calendar is not null
        assertNotNull("Calendar should not be null", calendar);

        // The instant represented by the Calendar must match the OffsetDateTime instant
        long expectedMillis = offsetDateTime.toInstant().toEpochMilli();
        assertEquals("Calendar time (ms) should match OffsetDateTime instant",
                expectedMillis, calendar.getTimeInMillis());

        // The Calendar's TimeZone must reflect the same offset as the OffsetDateTime
        int expectedOffsetMillis = offsetDateTime.getOffset().getTotalSeconds() * 1000;
        TimeZone tz = calendar.getTimeZone();
        assertEquals("Calendar TimeZone raw offset should match OffsetDateTime offset",
                expectedOffsetMillis, tz.getRawOffset());

        // Additionally, verify that the Calendar fields correspond to the original date‑time
        assertEquals("Year field mismatch", 2023, calendar.get(Calendar.YEAR));
        assertEquals("Month field mismatch (Calendar months are 0‑based)", Calendar.JANUARY, calendar.get(Calendar.MONTH));
        assertEquals("Day of month mismatch", 2, calendar.get(Calendar.DAY_OF_MONTH));
        assertEquals("Hour of day mismatch", 3, calendar.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute mismatch", 4, calendar.get(Calendar.MINUTE));
        assertEquals("Second mismatch", 5, calendar.get(Calendar.SECOND));
        assertEquals("Millisecond mismatch", 123, calendar.get(Calendar.MILLISECOND));
    }
}
