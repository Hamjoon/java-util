package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.sql.Timestamp;

import static org.junit.Assert.*;

public class Converter_convertToDate_14_STest {

    @Test
    public void testConvertToDate() {
        // 1. Null input should return null
        assertNull("Null input must return null", Converter.convertToDate(null));

        // 2. Passing a java.util.Date should return an equal Date (same instant)
        Date now = new Date();
        Date resultFromDate = Converter.convertToDate(now);
        assertNotNull("Result from Date should not be null", resultFromDate);
        assertEquals("Date instance should be equal to the original", now, resultFromDate);

        // 3. Passing a java.sql.Timestamp should be converted to a Date with the same epoch millis
        long epochMillis = 1609459200000L; // 2021-01-01 00:00:00 UTC
        Timestamp ts = new Timestamp(epochMillis);
        Date resultFromTimestamp = Converter.convertToDate(ts);
        assertNotNull("Result from Timestamp should not be null", resultFromTimestamp);
        assertEquals("Timestamp should be converted to Date with same epoch", new Date(epochMillis), resultFromTimestamp);

        // 4. Passing a Long (epoch milliseconds) should be converted to a Date
        Long millisLong = epochMillis;
        Date resultFromLong = Converter.convertToDate(millisLong);
        assertNotNull("Result from Long should not be null", resultFromLong);
        assertEquals("Long epoch millis should be converted to Date", new Date(epochMillis), resultFromLong);

        // 5. Passing a Calendar should be converted to a Date with the same instant
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(epochMillis);
        Date resultFromCalendar = Converter.convertToDate(cal);
        assertNotNull("Result from Calendar should not be null", resultFromCalendar);
        assertEquals("Calendar should be converted to Date with same instant", new Date(epochMillis), resultFromCalendar);
    }
}
