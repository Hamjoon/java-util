package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class CalendarConversions_toDate_4_SBTest {

    @Test
    public void testToDate() {
        // Arrange: a known Calendar instance
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 1, 12, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date expected = cal.getTime();

        // A mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Calendar to Date
        Date actual = CalendarConversions.toDate(cal, mockConverter);

        // Assert: the returned Date matches the Calendar's time
        assertEquals("The converted Date should equal the Calendar's time", expected, actual);

        // Act & Assert: passing a non‑Calendar object should throw ClassCastException
        Object notACalendar = new Object();
        try {
            CalendarConversions.toDate(notACalendar, mockConverter);
            fail("Expected ClassCastException when converting a non‑Calendar object");
        } catch (ClassCastException e) {
            // Expected exception
        }
    }
}
