package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Date;
import java.util.Calendar;
import java.time.LocalDate;

/**
 * Tests for {@link Converter#convertToSqlDate(Object)}.
 */
public class Converter_convertToSqlDate_12_SBTest {

    @Test
    public void testConvertToSqlDate() {
        // 1. Convert from java.util.Date
        java.util.Date utilDate = new java.util.Date(1_600_000_000_000L); // 2020‑09‑13 12:26:40 UTC
        Date expectedSqlDate = new Date(utilDate.getTime());
        assertEquals("Conversion from java.util.Date failed", expectedSqlDate, Converter.convertToSqlDate(utilDate));

        // 2. Convert from java.time.LocalDate
        LocalDate localDate = LocalDate.of(2021, 3, 4);
        Date expectedFromLocal = Date.valueOf(localDate);
        assertEquals("Conversion from java.time.LocalDate failed", expectedFromLocal, Converter.convertToSqlDate(localDate));

        // 3. Convert from a String that matches the SQL date format
        String dateString = "2022-12-31";
        Date expectedFromString = Date.valueOf(dateString);
        assertEquals("Conversion from String failed", expectedFromString, Converter.convertToSqlDate(dateString));

        // 4. Convert from null – should return null
        assertNull("Conversion of null should return null", Converter.convertToSqlDate(null));

        // 5. Convert from a Calendar instance (should be handled via its Date)
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(1_610_000_000_000L); // 2021‑01‑15 06:13:20 UTC
        Date expectedFromCalendar = new Date(cal.getTimeInMillis());
        assertEquals("Conversion from Calendar failed", expectedFromCalendar, Converter.convertToSqlDate(cal));
    }
}
