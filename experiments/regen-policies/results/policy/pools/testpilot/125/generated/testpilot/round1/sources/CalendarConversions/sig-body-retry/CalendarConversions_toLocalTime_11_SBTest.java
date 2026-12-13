package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import static org.junit.Assert.assertEquals;

public class CalendarConversions_toLocalTime_11_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – a known ZonedDateTime and its equivalent java.util.Date / Calendar
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 15,               // year, month, day
                10, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneId.of("UTC"));
        Date date = Date.from(zdt.toInstant());

        // Calendar that represents the same instant as the ZonedDateTime (UTC)
        Calendar calendar = GregorianCalendar.from(zdt);

        // Mock a Converter that returns the supplied ZonedDateTime for both Calendar and Date
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(calendar, ZonedDateTime.class)).thenReturn(zdt);
        Mockito.when(converter.convert(date, ZonedDateTime.class)).thenReturn(zdt);

        // Act – convert both the Calendar and the Date to LocalTime
        LocalTime fromCalendar = CalendarConversions.toLocalTime(calendar, converter);
        LocalTime fromDate     = CalendarConversions.toLocalTime(date, converter);

        // Assert – both results must equal the original LocalTime component
        LocalTime expected = LocalTime.of(10, 30, 45, 123_456_789);
        assertEquals(expected, fromCalendar);
        assertEquals(expected, fromDate);
    }
}
