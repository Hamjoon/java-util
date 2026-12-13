package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

public class CalendarConversions_toLocalDate_10_STest {

    @Test
    public void testToLocalDate() {
        // Expected LocalDate
        LocalDate expected = LocalDate.of(2021, 12, 31);

        // Convert from a java.util.Calendar representing the same day
        Calendar calendar = Calendar.getInstance();
        calendar.set(2021, Calendar.DECEMBER, 31, 0, 0, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        LocalDate fromCalendar = CalendarConversions.toLocalDate(calendar, null);
        assertEquals("Conversion from java.util.Calendar should match the expected LocalDate",
                     expected, fromCalendar);

        // Convert from a java.util.Date that represents the same day in the default zone
        Date date = Date.from(expected.atStartOfDay(ZoneId.systemDefault()).toInstant());
        LocalDate fromDate = CalendarConversions.toLocalDate(date, null);
        assertEquals("Conversion from java.util.Date should match the expected LocalDate",
                     expected, fromDate);
    }
}
