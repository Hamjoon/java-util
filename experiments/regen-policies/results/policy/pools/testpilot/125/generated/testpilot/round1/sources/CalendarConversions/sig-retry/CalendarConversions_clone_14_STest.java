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
        // ----- 1. Clone a real Calendar instance -----
        Calendar original = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        original.setTimeInMillis(123_456_789L); // deterministic epoch millis

        Calendar copy = CalendarConversions.clone(original, null);
        // The clone must be a different object but represent the same instant and zone
        assertNotSame("Clone should be a new instance", original, copy);
        assertEquals("Clone should have the same time", original.getTimeInMillis(), copy.getTimeInMillis());
        assertEquals("Clone should preserve the time zone", original.getTimeZone(), copy.getTimeZone());

        // ----- 2. Null source returns null (using a mock Converter to avoid NPE) -----
        Converter nullSourceConverter = Mockito.mock(Converter.class);
        // When the source is null, the Converter should be asked to convert it and return null
        Mockito.when(nullSourceConverter.convert(Mockito.isNull(), Mockito.eq(Calendar.class))).thenReturn(null);
        assertNull("Cloning a null source should return null", CalendarConversions.clone(null, nullSourceConverter));

        // ----- 3. Non‑Calendar source is delegated to the Converter -----
        Object nonCalendar = "2021-01-01T00:00:00Z";
        Calendar expected = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        expected.setTimeInMillis(1_609_459_200_000L); // 2021‑01‑01 00:00:00 UTC

        Converter mockConverter = Mockito.mock(Converter.class);
        // Assume the Converter API: Object convert(Object from, Class<?> toClass)
        Mockito.when(mockConverter.convert(nonCalendar, Calendar.class)).thenReturn(expected);

        Calendar result = CalendarConversions.clone(nonCalendar, mockConverter);
        assertSame("When source is not a Calendar, the result should be whatever the Converter returns", expected, result);
        Mockito.verify(mockConverter).convert(nonCalendar, Calendar.class);
    }
}
