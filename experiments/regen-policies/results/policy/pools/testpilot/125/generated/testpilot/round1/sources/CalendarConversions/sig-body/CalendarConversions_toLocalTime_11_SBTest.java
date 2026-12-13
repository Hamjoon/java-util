package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.junit.Assert.assertEquals;

public class CalendarConversions_toLocalTime_11_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – a known ZonedDateTime and its equivalent java.util.Date
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 15,               // year, month, day
                10, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneId.of("UTC"));
        Date date = Date.from(zdt.toInstant());

        // Mock a Converter that simply returns the supplied ZonedDateTime
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(zdt, ZonedDateTime.class)).thenReturn(zdt);
        Mockito.when(converter.convert(date, ZonedDateTime.class)).thenReturn(zdt);

        // Act – convert both the ZonedDateTime and the Date to LocalTime
        LocalTime fromZoned = CalendarConversions.toLocalTime(zdt, converter);
        LocalTime fromDate   = CalendarConversions.toLocalTime(date, converter);

        // Assert – both results must equal the original LocalTime component
        LocalTime expected = LocalTime.of(10, 30, 45, 123_456_789);
        assertEquals(expected, fromZoned);
        assertEquals(expected, fromDate);
    }
}
