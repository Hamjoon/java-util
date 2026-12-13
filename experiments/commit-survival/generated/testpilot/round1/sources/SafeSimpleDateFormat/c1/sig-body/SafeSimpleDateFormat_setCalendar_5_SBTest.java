package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public class SafeSimpleDateFormat_setCalendar_5_SBTest {

    @Test
    public void testSetCalendar() {
        // Define a fixed point in time (UTC) to avoid locale / DST issues
        Calendar utcCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcCal.set(2020, Calendar.JANUARY, 2, 3, 4, 5);
        utcCal.set(Calendar.MILLISECOND, 0);
        Date fixedDate = utcCal.getTime();

        // Create a SafeSimpleDateFormat and set its calendar to UTC
        SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        safeSdf.setCalendar(utcCal);
        String safeResult = safeSdf.format(fixedDate);

        // Create a regular SimpleDateFormat with the same pattern and calendar
        SimpleDateFormat plainSdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        plainSdf.setCalendar(utcCal);
        String plainResult = plainSdf.format(fixedDate);

        // The two results must be identical – this proves that setCalendar
        // correctly propagates the Calendar to the underlying DateFormat.
        assertEquals("Formatted dates should match when using the same Calendar", plainResult, safeResult);

        // Change the calendar to a different time zone and verify the output changes accordingly
        Calendar estCal = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));
        estCal.setTime(fixedDate); // keep the same instant, just different zone
        safeSdf.setCalendar(estCal);
        String safeEstResult = safeSdf.format(fixedDate);

        plainSdf.setCalendar(estCal);
        String plainEstResult = plainSdf.format(fixedDate);

        assertEquals("Formatted dates should match after changing Calendar to EST", plainEstResult, safeEstResult);
        // Ensure the EST formatted string differs from the UTC one (time zone effect)
        assertNotEquals("UTC and EST formatted strings should differ", safeResult, safeEstResult);
    }
}
