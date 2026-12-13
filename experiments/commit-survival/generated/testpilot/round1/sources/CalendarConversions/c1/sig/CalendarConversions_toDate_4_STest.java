package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toDate_4_STest {

    @Test
    public void testToDate() {
        // Arrange: create a known Calendar instance in UTC to avoid timezone side‑effects
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Calendar calendar = new GregorianCalendar(utc);
        calendar.set(2020, Calendar.JANUARY, 2, 3, 4, 5);
        calendar.set(Calendar.MILLISECOND, 123);
        Date expected = calendar.getTime();

        // Mock a Converter – CalendarConversions should not need to call it for a Calendar input
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Calendar to a Date
        Date actual = CalendarConversions.toDate(calendar, mockConverter);

        // Assert: the returned Date must be equal to the Calendar's time
        assertEquals("The converted Date should match the Calendar's time value", expected, actual);

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
