package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Timestamp;
import java.sql.Date;
import java.time.LocalDate;

/**
 * Tests for {@link Converter#convertToSqlDate(Object)}.
 */
public class Converter_convertToSqlDate_12_SDTest {

    @Test
    public void testConvertToSqlDate() {
        // null input should return null
        assertNull(Converter.convertToSqlDate(null));

        // java.util.Date conversion
        java.util.Date utilDate = new java.util.Date(1630454400000L); // 2021‑09‑01 00:00:00 UTC
        Date sqlFromUtil = Converter.convertToSqlDate(utilDate);
        assertEquals(new Date(utilDate.getTime()), sqlFromUtil);

        // java.sql.Timestamp conversion
        Timestamp timestamp = new Timestamp(1630454400000L); // same instant as above
        Date sqlFromTimestamp = Converter.convertToSqlDate(timestamp);
        assertEquals(new Date(timestamp.getTime()), sqlFromTimestamp);

        // java.time.LocalDate conversion
        LocalDate localDate = LocalDate.of(2022, 5, 20);
        Date sqlFromLocal = Converter.convertToSqlDate(localDate);
        assertEquals(Date.valueOf(localDate), sqlFromLocal);

        // String conversion (ISO‑8601 date format)
        Date sqlFromString = Converter.convertToSqlDate("2023-03-10");
        assertEquals(Date.valueOf(LocalDate.of(2023, 3, 10)), sqlFromString);
    }
}
