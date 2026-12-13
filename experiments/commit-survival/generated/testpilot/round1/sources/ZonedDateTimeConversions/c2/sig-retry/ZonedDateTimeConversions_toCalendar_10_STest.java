package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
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
        // Arrange – a mock Converter that returns a mock ConverterOptions.
        // The conversion logic does not need any specific option values, but the method
        // accesses converter.getOptions().getTimeZone(), so we must stub those calls
        // to avoid a NullPointerException.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Returning null for the time‑zone is fine – the conversion will fall back to the
        // ZonedDateTime's own zone.
        Mockito.when(mockOptions.getTimeZone()).thenReturn(null);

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
