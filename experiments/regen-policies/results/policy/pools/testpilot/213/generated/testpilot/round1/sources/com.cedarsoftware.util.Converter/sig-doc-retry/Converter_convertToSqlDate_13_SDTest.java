package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.GregorianCalendar;

public class Converter_convertToSqlDate_13_SDTest {

    @Test
    public void testConvertToSqlDate() {
        // 1. Null input should return null
        assertNull("Null input must return null", Converter.convertToSqlDate(null));

        // 2. java.util.Date (epoch) -> java.sql.Date
        java.util.Date utilDate = new java.util.Date(0L);
        Date expectedSqlDate = new Date(0L);
        assertEquals("java.util.Date conversion failed", expectedSqlDate, Converter.convertToSqlDate(utilDate));

        // 3. java.sql.Timestamp -> java.sql.Date (truncates time to midnight)
        Timestamp ts = new Timestamp(123456789L); // 1970-01-02 10:17:36.789 UTC
        // Converter is expected to truncate the time component, leaving only the date part.
        long millisInDay = 24L * 60 * 60 * 1000;
        long truncated = ts.getTime() - (ts.getTime() % millisInDay);
        Date expectedFromTs = new Date(truncated);
        assertEquals("java.sql.Timestamp conversion failed", expectedFromTs, Converter.convertToSqlDate(ts));

        // 4. java.time.LocalDate -> java.sql.Date
        LocalDate localDate = LocalDate.of(2020, 1, 2);
        Date expectedFromLocal = Date.valueOf(localDate);
        assertEquals("java.time.LocalDate conversion failed", expectedFromLocal, Converter.convertToSqlDate(localDate));

        // 5. String in ISO-8601 format -> java.sql.Date
        String isoString = "2021-03-04";
        Date expectedFromString = Date.valueOf(isoString);
        assertEquals("String conversion failed", expectedFromString, Converter.convertToSqlDate(isoString));

        // 6. Calendar instance -> java.sql.Date (truncates time to midnight)
        Calendar cal = new GregorianCalendar(1999, Calendar.DECEMBER, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 0);
        // Truncate to midnight of the same day
        Calendar calMidnight = new GregorianCalendar(1999, Calendar.DECEMBER, 31, 0, 0, 0);
        calMidnight.set(Calendar.MILLISECOND, 0);
        Date expectedFromCal = new Date(calMidnight.getTimeInMillis());
        assertEquals("Calendar conversion failed", expectedFromCal, Converter.convertToSqlDate(cal));
    }
}
