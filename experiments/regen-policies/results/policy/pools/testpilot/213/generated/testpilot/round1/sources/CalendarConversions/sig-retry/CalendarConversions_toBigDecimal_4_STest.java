package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class CalendarConversions_toBigDecimal_4_STest {

    @Test
    public void testToBigDecimal() {
        // Prepare a known instant (UTC) for reproducible results
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 2, 3, 4, 5);
        cal.set(Calendar.MILLISECOND, 6);
        long millis = cal.getTimeInMillis();

        // CalendarConversions.toBigDecimal returns epoch seconds with fractional milliseconds,
        // i.e., millis / 1000 as a BigDecimal.
        BigDecimal expected = new BigDecimal(millis).divide(BigDecimal.valueOf(1000));

        // 1. Calendar input
        BigDecimal fromCalendar = CalendarConversions.toBigDecimal(cal, null);
        assertEquals("Calendar should be converted to its epoch seconds as BigDecimal",
                     expected, fromCalendar);

        // 2. Date input (Calendar#getTime() returns a Date)
        Date date = cal.getTime();
        BigDecimal fromDate = CalendarConversions.toBigDecimal(date, null);
        assertEquals("Date should be converted to its epoch seconds as BigDecimal",
                     expected, fromDate);

        // 3. Number input (Long representing milliseconds)
        Long millisLong = Long.valueOf(millis);
        BigDecimal fromNumber = CalendarConversions.toBigDecimal(millisLong, null);
        assertEquals("Number (Long) should be converted to epoch seconds as BigDecimal",
                     expected, fromNumber);

        // 4. Null input should return null
        assertNull("Null input must return null",
                   CalendarConversions.toBigDecimal(null, null));
    }
}
