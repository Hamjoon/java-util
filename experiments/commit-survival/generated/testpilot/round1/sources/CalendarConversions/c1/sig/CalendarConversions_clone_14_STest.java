package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_clone_14_STest {

    @Test
    public void testClone() {
        // ------------------------------------------------------------
        // 1. Verify that a null source returns null (no conversion call)
        // ------------------------------------------------------------
        Converter nullConverter = Mockito.mock(Converter.class);
        assertNull("Cloning a null source should return null", CalendarConversions.clone(null, nullConverter));
        // No interaction with the converter should have happened
        Mockito.verifyZeroInteractions(nullConverter);

        // ------------------------------------------------------------
        // 2. Verify that a non‑null Calendar is cloned via the Converter
        // ------------------------------------------------------------
        // Prepare a source Calendar with a known instant and timezone
        Calendar source = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        source.set(2023, Calendar.JUNE, 15, 12, 30, 45);
        source.set(Calendar.MILLISECOND, 123);
        long expectedMillis = source.getTimeInMillis();

        // Prepare the Calendar that the mock Converter will return
        Calendar cloned = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cloned.setTimeInMillis(expectedMillis);

        // Mock the Converter – when asked to convert a Calendar to Calendar,
        // it returns the prepared cloned instance
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(Calendar.class), Mockito.eq(Calendar.class)))
               .thenReturn(cloned);

        // Execute the method under test
        Calendar result = CalendarConversions.clone(source, mockConverter);

        // ------------------------------------------------------------
        // Assertions
        // ------------------------------------------------------------
        // a) The converter must have been invoked exactly once with the original calendar
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Calendar.class);

        // b) The result must not be the same object reference as the source
        assertNotSame("The cloned Calendar should be a different instance", source, result);

        // c) The result must represent the same instant in time as the source
        assertEquals("The cloned Calendar should have the same time in millis",
                     expectedMillis, result.getTimeInMillis());

        // d) The result must retain the same timezone (the mock returned a UTC calendar)
        assertEquals("The cloned Calendar should retain the original timezone",
                     source.getTimeZone(), result.getTimeZone());
    }
}
