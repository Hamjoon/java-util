package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#clone(Object, Converter)}.
 */
public class CalendarConversions_clone_15_STest {

    @Test
    public void testClone() {
        // ----- Scenario 1: cloning a real Calendar instance -----
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        GregorianCalendar original = new GregorianCalendar(tz);
        original.setLenient(false);
        original.setFirstDayOfWeek(Calendar.MONDAY);
        original.setMinimalDaysInFirstWeek(4);
        original.set(2023, Calendar.MARCH, 15, 10, 30, 45);
        original.set(Calendar.MILLISECOND, 123);

        Calendar cloned = CalendarConversions.clone(original, null);

        // Verify a new instance is returned
        assertNotSame("clone should return a different Calendar instance", original, cloned);
        // Verify all relevant fields are equal
        assertEquals("time in millis should be equal", original.getTimeInMillis(), cloned.getTimeInMillis());
        assertEquals("time zone should be equal", original.getTimeZone(), cloned.getTimeZone());
        assertEquals("lenient flag should be equal", original.isLenient(), cloned.isLenient());
        assertEquals("first day of week should be equal", original.getFirstDayOfWeek(), cloned.getFirstDayOfWeek());
        assertEquals("minimal days in first week should be equal", original.getMinimalDaysInFirstWeek(), cloned.getMinimalDaysInFirstWeek());

        // ----- Scenario 2: delegating to a Converter for non‑Calendar objects -----
        // Prepare a mock Converter that will return a specific Calendar when asked
        Converter mockConverter = Mockito.mock(Converter.class);
        Calendar expectedFromConverter = new GregorianCalendar();
        expectedFromConverter.setTimeInMillis(987654321L);
        Mockito.when(mockConverter.convert("someString", Calendar.class)).thenReturn(expectedFromConverter);

        Calendar fromConverter = CalendarConversions.clone("someString", mockConverter);

        // Verify delegation
        Mockito.verify(mockConverter, Mockito.times(1)).convert("someString", Calendar.class);
        // Verify the result is exactly what the mock returned
        assertSame("clone should return the Calendar supplied by the Converter", expectedFromConverter, fromConverter);
    }
}
