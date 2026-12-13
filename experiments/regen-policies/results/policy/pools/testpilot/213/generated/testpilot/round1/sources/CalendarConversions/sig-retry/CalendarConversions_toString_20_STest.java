package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class CalendarConversions_toString_20_STest {

    @Test
    public void testToString() {
        // Arrange – create a deterministic Calendar instance (UTC) and a mock Converter
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.MARCH, 15, 12, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        String result = CalendarConversions.toString(cal, mockConverter);

        // Assert – the result should match the library's standard date‑time formatting
        // DateUtilities.formatDateTime expects a java.util.Date, not a Calendar.
        String expected = DateUtilities.formatDateTime(cal.getTime());
        assertEquals("The string representation of the Calendar should match DateUtilities.formatDateTime",
                     expected, result);

        // Additional sanity check: a null source should yield null (no NPE)
        assertNull("Converting a null Calendar should return null",
                   CalendarConversions.toString(null, mockConverter));
    }
}
