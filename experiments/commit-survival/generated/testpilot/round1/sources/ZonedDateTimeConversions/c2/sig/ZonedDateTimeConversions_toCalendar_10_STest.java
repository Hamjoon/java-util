package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;

/**
 * Tests for {@link ZonedDateTimeConversions#toCalendar(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toCalendar_10_STest {

    @Test
    public void testToCalendar() {
        // Arrange – a mock Converter (the method does not use it for ZonedDateTime conversion)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Convert a ZonedDateTime to a Calendar and verify the fields.
        ZonedDateTime zdt = ZonedDateTime.of(
                2021,               // year
                3,                 // month
                14,                // day
                2,                 // hour
                30,                // minute
                0,                 // second
                0,                 // nano‑of‑second
                ZoneId.of("America/New_York") // time‑zone
        );

        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, mockConverter);

        assertNotNull("Conversion should produce a non‑null Calendar", cal);
        // The instant (epoch‑millis) must be identical.
        assertEquals("Calendar epoch millis must match ZonedDateTime instant",
                zdt.toInstant().toEpochMilli(),
                cal.getTimeInMillis());
        // The Calendar's TimeZone ID must reflect the original ZoneId.
        assertEquals("Calendar TimeZone ID must match ZonedDateTime zone",
                zdt.getZone().getId(),
                cal.getTimeZone().getID());

        // 2️⃣ Verify that a null source yields a null result (the method is expected to be null‑safe).
        assertNull("Null input should return null",
                ZonedDateTimeConversions.toCalendar(null, mockConverter));
    }
}
