package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * Tests for {@link CalendarConversions#toDate(Object, Converter)}.
 */
public class CalendarConversions_toDate_4_STest {

    @Test
    public void testToDate() {
        // -----------------------------------------------------------------
        // 1. Direct conversion from a Calendar instance – the method should
        //    return the Calendar's time (a java.util.Date) unchanged.
        // -----------------------------------------------------------------
        Calendar cal = new GregorianCalendar(2022, Calendar.MARCH, 15, 10, 30, 0);
        cal.set(Calendar.MILLISECOND, 0);               // zero‑out millis for deterministic comparison
        Date expectedFromCalendar = cal.getTime();

        Date actualFromCalendar = CalendarConversions.toDate(cal, null);
        assertEquals("Conversion from Calendar should yield its time", expectedFromCalendar, actualFromCalendar);

        // -----------------------------------------------------------------
        // 2. Conversion via a supplied Converter – when the source object is
        //    not a Calendar/Date, the method must delegate to the Converter.
        // -----------------------------------------------------------------
        // Prepare a mock Converter that knows how to turn a specific String into a Date.
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "mocked-date";
        Date mockedResult = new Date(123_456_789L); // deterministic epoch value

        // The real Converter API is <T> T convert(Object from, Class<T> toClass)
        // We configure the mock to return our predetermined Date when asked.
        Mockito.when(mockConverter.convert(Mockito.eq(source), Mockito.eq(Date.class)))
               .thenReturn(mockedResult);

        Date actualFromConverter = CalendarConversions.toDate(source, mockConverter);
        assertSame("Conversion should be delegated to the supplied Converter", mockedResult, actualFromConverter);

        // Verify that the mock was indeed invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Date.class);
    }
}
