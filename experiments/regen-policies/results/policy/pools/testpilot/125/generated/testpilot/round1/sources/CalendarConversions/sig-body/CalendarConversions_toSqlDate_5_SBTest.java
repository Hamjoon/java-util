package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.sql.Date;

public class CalendarConversions_toSqlDate_5_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange – a known Calendar instance
        Calendar cal = new GregorianCalendar(2023, Calendar.MARCH, 15, 10, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Calendar to java.sql.Date
        Date sqlDate = CalendarConversions.toSqlDate(cal, mockConverter);

        // Assert – the resulting Date should represent the same instant as the Calendar
        assertEquals(new Date(cal.getTimeInMillis()), sqlDate);

        // Additional check – passing a non‑Calendar should result in a ClassCastException
        Object notACalendar = new Object();
        try {
            CalendarConversions.toSqlDate(notACalendar, mockConverter);
            fail("Expected ClassCastException when converting a non‑Calendar object");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
