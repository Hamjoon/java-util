package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toLong_1_STest {

    @Test
    public void testToLong() {
        // ----- 1. Calendar → Long (direct conversion) -----
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 2, 3, 4, 5);
        cal.set(Calendar.MILLISECOND, 0);
        long expectedMillis = cal.getTimeInMillis();

        // Mock a Converter – it should NOT be used for Calendar conversion
        Converter mockConverter = Mockito.mock(Converter.class);
        // Define a behaviour for a String input (used later)
        Mockito.when(mockConverter.convert("12345", Long.class)).thenReturn(12345L);

        Long resultFromCalendar = CalendarConversions.toLong(cal, mockConverter);
        assertEquals("Calendar should be converted to its epoch milliseconds", expectedMillis, resultFromCalendar.longValue());

        // Verify that the mock Converter was never called for the Calendar case
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.any());

        // ----- 2. String → Long (delegated conversion) -----
        Long resultFromString = CalendarConversions.toLong("12345", mockConverter);
        assertEquals("String should be delegated to the Converter and return the mocked value", 12345L, resultFromString.longValue());

        // Verify that the mock Converter was called exactly once for the String case
        Mockito.verify(mockConverter, Mockito.times(1)).convert("12345", Long.class);
    }
}
