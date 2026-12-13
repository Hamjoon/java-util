package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link CalendarConversions#toLocalDateTime(Object, Converter)}.
 */
public class CalendarConversions_toLocalDateTime_9_STest {

    @Test
    public void testToLocalDateTime() {
        // ------------------------------------------------------------
        // 1) Convert a java.util.Calendar – should be handled directly,
        //    without delegating to the supplied Converter.
        // ------------------------------------------------------------
        Date date = new Date(1633072800000L); // 2021‑10‑01T00:00:00Z
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        LocalDateTime expectedFromCalendar = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());

        Converter calendarConverter = Mockito.mock(Converter.class);
        LocalDateTime actualFromCalendar = CalendarConversions.toLocalDateTime(calendar, calendarConverter);

        assertEquals("Calendar should be converted to the correct LocalDateTime",
                     expectedFromCalendar, actualFromCalendar);
        // No conversion delegation should have happened.
        Mockito.verify(calendarConverter, Mockito.never()).convert(Mockito.any(), Mockito.any());

        // ------------------------------------------------------------
        // 2) Convert an unsupported type – the method must fall back to
        //    the provided Converter.
        // ------------------------------------------------------------
        Converter fallbackConverter = Mockito.mock(Converter.class);
        LocalDateTime fallbackResult = LocalDateTime.of(2020, 5, 20, 15, 30);
        Mockito.when(fallbackConverter.convert(Mockito.any(), Mockito.eq(LocalDateTime.class)))
               .thenReturn(fallbackResult);

        Object unknown = new Object(); // type not directly supported
        LocalDateTime actualFallback = CalendarConversions.toLocalDateTime(unknown, fallbackConverter);

        assertEquals("Fallback conversion should return the value supplied by the Converter",
                     fallbackResult, actualFallback);
        // Verify that the Converter was invoked exactly once with the original object.
        Mockito.verify(fallbackConverter, Mockito.times(1)).convert(unknown, LocalDateTime.class);
    }
}
