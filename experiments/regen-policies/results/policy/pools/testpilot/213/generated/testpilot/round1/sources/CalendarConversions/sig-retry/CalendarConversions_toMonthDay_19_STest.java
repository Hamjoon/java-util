package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.MonthDay;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Date;
import org.junit.Test;

import static org.junit.Assert.*;

public class CalendarConversions_toMonthDay_19_STest {

    private final Converter converter = new Converter();   // a non‑null Converter instance

    @Test
    public void testToMonthDay() {
        // ----- 1. Convert from java.util.Calendar -----
        Calendar cal = new GregorianCalendar(2023, Calendar.MARCH, 15); // March is 2 (zero‑based)
        MonthDay fromCal = CalendarConversions.toMonthDay(cal, converter);
        assertNotNull("Result from Calendar should not be null", fromCal);
        assertEquals("MonthDay from Calendar is incorrect", MonthDay.of(3, 15), fromCal);

        // ----- 2. Convert from java.util.Date (derived from the same Calendar) -----
        Date date = cal.getTime();
        MonthDay fromDate = CalendarConversions.toMonthDay(date, converter);
        assertNotNull("Result from Date should not be null", fromDate);
        assertEquals("MonthDay from Date is incorrect", MonthDay.of(3, 15), fromDate);

        // ----- 3. Convert from a String in ISO‑8601 month‑day format -----
        String isoString = "04-30"; // April 30th
        MonthDay fromString = CalendarConversions.toMonthDay(isoString, converter);
        assertNotNull("Result from String should not be null", fromString);
        assertEquals("MonthDay from String is incorrect", MonthDay.of(4, 30), fromString);

        // ----- 4. Verify that a null source returns null (no exception) -----
        MonthDay fromNull = CalendarConversions.toMonthDay(null, converter);
        assertNull("Result from null source should be null", fromNull);
    }
}
