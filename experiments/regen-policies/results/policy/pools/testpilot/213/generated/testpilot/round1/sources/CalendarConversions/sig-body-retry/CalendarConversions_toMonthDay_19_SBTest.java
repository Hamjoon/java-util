package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;

import java.time.MonthDay;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class CalendarConversions_toMonthDay_19_SBTest {

    @Test
    public void testToMonthDay() {
        // Calendar set to 2023‑02‑15 23:00:00 UTC
        Calendar utcCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcCal.set(2023, Calendar.FEBRUARY, 15, 23, 0, 0);
        utcCal.set(Calendar.MILLISECOND, 0);

        // ---- Converter that reports a ZoneId of UTC+02:00 ----
        Converter plusTwoConverter = mock(Converter.class);
        Options plusTwoOptions = mock(Options.class);
        when(plusTwoOptions.getZoneId()).thenReturn(ZoneId.of("UTC+02:00"));
        when(plusTwoConverter.getOptions()).thenReturn(plusTwoOptions);

        // Convert – the +02:00 offset pushes the instant to the next day (Feb 16)
        MonthDay result = CalendarConversions.toMonthDay(utcCal, plusTwoConverter);
        assertEquals(MonthDay.of(2, 16), result);

        // ---- Converter that reports a ZoneId of UTC ----
        Converter utcConverter = mock(Converter.class);
        Options utcOptions = mock(Options.class);
        when(utcOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(utcConverter.getOptions()).thenReturn(utcOptions);

        // Verify that the same calendar with a UTC zone yields the original date
        MonthDay utcResult = CalendarConversions.toMonthDay(utcCal, utcConverter);
        assertEquals(MonthDay.of(2, 15), utcResult);
    }
}
