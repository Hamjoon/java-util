package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class DateConversions_toCalendar_7_STest {

    @Test
    public void testToCalendar() {
        // -------------------------------------------------
        // 1. When the source object is already a Calendar,
        //    the method should return the same instance.
        // -------------------------------------------------
        Calendar sourceCal = new GregorianCalendar();
        sourceCal.set(2021, Calendar.MARCH, 15, 10, 30, 0);
        sourceCal.set(Calendar.MILLISECOND, 0);

        Calendar returnedCal = DateConversions.toCalendar(sourceCal, null);
        assertSame("When a Calendar is supplied, the same instance must be returned", sourceCal, returnedCal);

        // -------------------------------------------------
        // 2. When the source object is a java.util.Date,
        //    the method should create a Calendar with the same instant.
        // -------------------------------------------------
        Date sourceDate = sourceCal.getTime();
        Calendar calFromDate = DateConversions.toCalendar(sourceDate, null);
        assertNotNull("Conversion from Date must not return null", calFromDate);
        assertEquals("Calendar created from Date must represent the same instant",
                sourceCal.getTimeInMillis(), calFromDate.getTimeInMillis());

        // -------------------------------------------------
        // 3. When the source object is a String, the supplied
        //    Converter must be invoked and its result returned.
        // -------------------------------------------------
        String dateString = "2022-12-31T23:59:59Z";

        // Expected Calendar that the mock converter will return
        Calendar expectedCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        expectedCal.set(2022, Calendar.DECEMBER, 31, 23, 59, 59);
        expectedCal.set(Calendar.MILLISECOND, 0);

        // Mock a Converter that knows how to turn the String into a Calendar
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(dateString, Calendar.class)).thenReturn(expectedCal);

        Calendar calFromString = DateConversions.toCalendar(dateString, mockConverter);
        assertSame("When a Converter is supplied, its result must be returned unchanged", expectedCal, calFromString);
        Mockito.verify(mockConverter).convert(dateString, Calendar.class);
    }
}
