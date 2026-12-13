package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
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

        // 2) Pass an already‑Zoned ZonedDateTime – should be returned unchanged (or equal)
        ZonedDateTime originalZdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0,
                ZoneId.of("Europe/Paris"));
        ZonedDateTime actualZdt = CalendarConversions.toZonedDateTime(originalZdt, null);
        assertEquals("ZonedDateTime input should be returned unchanged", originalZdt, actualZdt);

        // 3) Convert a LocalDateTime using a mocked Converter
        LocalDateTime ldt = LocalDateTime.of(2022, 5, 10, 15, 30);
        ZonedDateTime expectedFromLdt = ZonedDateTime.of(ldt, ZoneId.of("America/New_York"));

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(ldt, ZonedDateTime.class)).thenReturn(expectedFromLdt);

        ZonedDateTime actualFromLdt = CalendarConversions.toZonedDateTime(ldt, mockConverter);
        assertEquals("Converter should be used to turn LocalDateTime into ZonedDateTime",
                expectedFromLdt, actualFromLdt);
        Mockito.verify(mockConverter).convert(ldt, ZonedDateTime.class);
    }
}
