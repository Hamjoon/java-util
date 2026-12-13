package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.sql.Date;
import static org.mockito.Mockito.*;

public class CalendarConversions_toSqlDate_5_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: a known calendar instance (2023-01-15 10:30:45.000)
        Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 15, 10, 30, 45);
        cal.set(Calendar.MILLISECOND, 0);
        long expectedMillis = cal.getTimeInMillis();
        Date expectedDate = new Date(expectedMillis);

        // Act: invoke the conversion with a null converter (converter is unused)
        Date actualDate = CalendarConversions.toSqlDate(cal, null);
        // Assert: the returned java.sql.Date matches the expected epoch value
        assertEquals("Converted java.sql.Date should match the calendar's epoch time", expectedDate, actualDate);

        // Act & Assert: the method should throw ClassCastException when the input is not a Calendar
        try {
            CalendarConversions.toSqlDate(new Object(), null);
            fail("Expected ClassCastException when passing a non‑Calendar object");
        } catch (ClassCastException e) {
            // expected path
        }

        // Act: invoke the conversion with a mock Converter to verify the argument is ignored
        Converter mockConverter = mock(Converter.class);
        Date dateWithMock = CalendarConversions.toSqlDate(cal, mockConverter);
        assertEquals("Result should be identical regardless of the Converter argument", expectedDate, dateWithMock);
    }
}
