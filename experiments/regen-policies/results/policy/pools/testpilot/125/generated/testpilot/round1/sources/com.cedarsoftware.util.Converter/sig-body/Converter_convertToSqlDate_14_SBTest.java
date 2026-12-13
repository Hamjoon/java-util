package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;

import static org.junit.Assert.*;

public class Converter_convertToSqlDate_14_SBTest {

    @Test
    public void testConvertToSqlDate() {
        // 1. Convert from java.util.Date
        java.util.Date utilDate = new java.util.Date(1_600_000_000_000L); // 2020‑09‑13 12:26:40 UTC
        Date sqlFromUtil = Converter.convertToSqlDate(utilDate);
        assertNotNull(sqlFromUtil);
        assertEquals(utilDate.getTime(), sqlFromUtil.getTime());

        // 2. Convert from java.time.LocalDate
        LocalDate localDate = LocalDate.of(2021, 3, 15);
        Date expectedFromLocal = Date.valueOf(localDate);
        Date sqlFromLocal = Converter.convertToSqlDate(localDate);
        assertNotNull(sqlFromLocal);
        assertEquals(expectedFromLocal, sqlFromLocal);

        // 3. Convert from java.time.LocalDateTime (treated as at start of day in system default zone)
        LocalDateTime localDateTime = LocalDateTime.of(2022, 5, 20, 14, 30, 45);
        long millis = localDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        Date expectedFromLdt = new Date(millis);
        Date sqlFromLdt = Converter.convertToSqlDate(localDateTime);
        assertNotNull(sqlFromLdt);
        assertEquals(expectedFromLdt, sqlFromLdt);

        // 4. Convert from a String in ISO‑8601 format
        String isoString = "2023-07-04";
        Date expectedFromString = Date.valueOf(isoString);
        Date sqlFromString = Converter.convertToSqlDate(isoString);
        assertNotNull(sqlFromString);
        assertEquals(expectedFromString, sqlFromString);

        // 5. Convert from a Long representing epoch milliseconds
        Long epochMillis = 1_650_000_000_000L; // 2022‑04‑14 02:40:00 UTC
        Date expectedFromLong = new Date(epochMillis);
        Date sqlFromLong = Converter.convertToSqlDate(epochMillis);
        assertNotNull(sqlFromLong);
        assertEquals(expectedFromLong, sqlFromLong);

        // 6. Convert from a Calendar instance
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(1_700_000_000_000L);
        Date expectedFromCal = new Date(cal.getTimeInMillis());
        Date sqlFromCal = Converter.convertToSqlDate(cal);
        assertNotNull(sqlFromCal);
        assertEquals(expectedFromCal, sqlFromCal);

        // 7. Convert from null – should return null
        assertNull(Converter.convertToSqlDate(null));
    }
}
