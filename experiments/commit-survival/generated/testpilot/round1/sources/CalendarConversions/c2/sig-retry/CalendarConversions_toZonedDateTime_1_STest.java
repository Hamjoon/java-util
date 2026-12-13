package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.*;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toZonedDateTime(Object, Converter)}.
 */
public class CalendarConversions_toZonedDateTime_1_STest {

    @Test
    public void testToZonedDateTime() {
        // 1) Convert a java.util.Calendar (UTC) to ZonedDateTime
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.JANUARY, 1, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 0);
        ZonedDateTime expectedFromCal = ZonedDateTime.ofInstant(cal.toInstant(), ZoneId.of("UTC"));
        ZonedDateTime actualFromCal = CalendarConversions.toZonedDateTime(cal, null);
        assertEquals("Calendar should be converted to the same instant in UTC", expectedFromCal, actualFromCal);

        // 2) Pass an already‑zoned ZonedDateTime – use a Converter because the
        //    implementation casts the input to Calendar before checking its type.
        ZonedDateTime originalZdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0,
                ZoneId.of("Europe/Paris"));

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(originalZdt, ZonedDateTime.class)).thenReturn(originalZdt);

        ZonedDateTime actualZdt = CalendarConversions.toZonedDateTime(originalZdt, mockConverter);
        assertEquals("ZonedDateTime input should be returned unchanged via the Converter",
                originalZdt, actualZdt);
        Mockito.verify(mockConverter).convert(originalZdt, ZonedDateTime.class);

        // 3) Convert a LocalDateTime using a mocked Converter
        LocalDateTime ldt = LocalDateTime.of(2022, 5, 10, 15, 30);
        ZonedDateTime expectedFromLdt = ZonedDateTime.of(ldt, ZoneId.of("America/New_York"));
        Mockito.when(mockConverter.convert(ldt, ZonedDateTime.class)).thenReturn(expectedFromLdt);

        ZonedDateTime actualFromLdt = CalendarConversions.toZonedDateTime(ldt, mockConverter);
        assertEquals("Converter should be used to turn LocalDateTime into ZonedDateTime",
                expectedFromLdt, actualFromLdt);
        Mockito.verify(mockConverter).convert(ldt, ZonedDateTime.class);
    }
}
