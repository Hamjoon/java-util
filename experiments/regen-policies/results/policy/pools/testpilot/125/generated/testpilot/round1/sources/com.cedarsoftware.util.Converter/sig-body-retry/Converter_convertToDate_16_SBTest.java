package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToDate_16_SBTest {

    @Test
    public void testConvertToDate() {
        // 1. Passing a java.util.Date should return an equal Date (same instant)
        Date now = new Date();
        Date resultFromDate = Converter.convertToDate(now);
        assertNotNull("Result should not be null when converting from Date", resultFromDate);
        assertEquals("Converter should return a Date equal to the original when given a Date", now, resultFromDate);

        // 2. Passing a Long (epoch milliseconds) should produce an equivalent Date
        Long epoch = now.getTime();
        Date resultFromLong = Converter.convertToDate(epoch);
        assertNotNull("Result should not be null when converting from Long", resultFromLong);
        assertEquals("Converted Date from Long should have the same time as original", now.getTime(), resultFromLong.getTime());

        // 3. Passing a Calendar should produce an equivalent Date
        Calendar cal = Calendar.getInstance();
        cal.setTime(now);
        Date resultFromCalendar = Converter.convertToDate(cal);
        assertNotNull("Result should not be null when converting from Calendar", resultFromCalendar);
        assertEquals("Converted Date from Calendar should have the same time as original", now.getTime(), resultFromCalendar.getTime());

        // 4. Passing null should return null
        assertNull("Converter should return null when input is null", Converter.convertToDate(null));
    }
}
