package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toLocalTime_11_STest {

    @Test
    public void testToLocalTime() {
        // -------------------------------------------------
        // 1) Verify conversion from a java.util.Calendar
        // -------------------------------------------------
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(Calendar.YEAR, 2020);
        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 13);
        cal.set(Calendar.MINUTE, 45);
        cal.set(Calendar.SECOND, 30);
        cal.set(Calendar.MILLISECOND, 123);

        LocalTime expectedFromCalendar = LocalTime.of(13, 45, 30, 123_000_000);
        LocalTime actualFromCalendar = CalendarConversions.toLocalTime(cal, null);
        assertEquals("Calendar should be converted to the correct LocalTime", expectedFromCalendar, actualFromCalendar);

        // -------------------------------------------------
        // 2) Verify fallback to a provided Converter for an unknown type
        // -------------------------------------------------
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalTime fallbackTime = LocalTime.of(1, 2, 3);
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(LocalTime.class)))
               .thenReturn(fallbackTime);

        LocalTime actualFromConverter = CalendarConversions.toLocalTime(unknown, mockConverter);
        assertEquals("Fallback conversion should delegate to the supplied Converter", fallbackTime, actualFromConverter);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, LocalTime.class);
    }
}
