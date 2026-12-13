package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.GregorianCalendar;

public class LocalDateConversions_toCalendar_9_STest {

    @Test
    public void testToCalendar() {
        // Test conversion from java.time.LocalDate to Calendar
        LocalDate localDate = LocalDate.of(2023, 5, 17); // 17 May 2023
        Calendar calFromLocalDate = LocalDateConversions.toCalendar(localDate, null);
        assertNotNull("Conversion should not return null", calFromLocalDate);
        assertEquals("Year should match", 2023, calFromLocalDate.get(Calendar.YEAR));
        assertEquals("Month should match (zero‑based)", Calendar.MAY, calFromLocalDate.get(Calendar.MONTH));
        assertEquals("Day of month should match", 17, calFromLocalDate.get(Calendar.DAY_OF_MONTH));

        // Test that passing an existing Calendar returns an equivalent Calendar (not necessarily the same instance)
        GregorianCalendar originalCal = new GregorianCalendar(1999, Calendar.DECEMBER, 31);
        Calendar calFromCalendar = LocalDateConversions.toCalendar(originalCal, null);
        assertNotNull("Conversion of Calendar should not return null", calFromCalendar);
        assertEquals("Year should be preserved", 1999, calFromCalendar.get(Calendar.YEAR));
        assertEquals("Month should be preserved", Calendar.DECEMBER, calFromCalendar.get(Calendar.MONTH));
        assertEquals("Day should be preserved", 31, calFromCalendar.get(Calendar.DAY_OF_MONTH));
    }
}
