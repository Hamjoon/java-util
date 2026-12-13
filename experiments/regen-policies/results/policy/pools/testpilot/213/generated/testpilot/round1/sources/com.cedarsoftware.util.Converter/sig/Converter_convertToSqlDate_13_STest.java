package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Date;
import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.Assert.*;

public class Converter_convertToSqlDate_13_STest {

    @Test
    public void testConvertToSqlDate() {
        // 1. Convert a java.util.Date (midnight UTC) to java.sql.Date
        Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        java.util.Date utilDate = cal.getTime();
        Date sqlFromUtil = Converter.convertToSqlDate(utilDate);
        assertNotNull("Conversion from java.util.Date should not be null", sqlFromUtil);
        assertEquals("SQL Date should represent the same day as the util Date",
                Date.valueOf("2023-01-15"), sqlFromUtil);

        // 2. Convert a correctly formatted String to java.sql.Date
        String isoDate = "2022-12-31";
        Date sqlFromString = Converter.convertToSqlDate(isoDate);
        assertNotNull("Conversion from String should not be null", sqlFromString);
        assertEquals("SQL Date should match the ISO‑8601 string",
                Date.valueOf("2022-12-31"), sqlFromString);

        // 3. Convert a java.sql.Timestamp (which includes time) – only the date part should survive
        java.sql.Timestamp timestamp = java.sql.Timestamp.valueOf("2021-07-04 13:45:30.123456789");
        Date sqlFromTimestamp = Converter.convertToSqlDate(timestamp);
        assertNotNull("Conversion from Timestamp should not be null", sqlFromTimestamp);
        assertEquals("SQL Date should contain only the date portion of the Timestamp",
                Date.valueOf("2021-07-04"), sqlFromTimestamp);

        // 4. Null input should return null
        assertNull("Null input must yield null", Converter.convertToSqlDate(null));
    }
}
