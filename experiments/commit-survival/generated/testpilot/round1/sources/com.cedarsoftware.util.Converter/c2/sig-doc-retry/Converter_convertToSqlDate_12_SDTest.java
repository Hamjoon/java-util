package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class Converter_convertToSqlDate_12_SDTest {

    @Test
    public void testConvertToSqlDate() {
        // 1. java.util.Date -> java.sql.Date
        java.util.Date utilDate = new java.util.Date(1_640_995_200_000L); // 2022-01-01 00:00:00 UTC
        Date sqlFromUtil = Converter.convertToSqlDate(utilDate);
        assertNotNull(sqlFromUtil);
        // compare the underlying epoch milliseconds
        assertEquals(new Date(utilDate.getTime()).getTime(), sqlFromUtil.getTime());

        // 2. java.time.LocalDate -> java.sql.Date
        LocalDate localDate = LocalDate.of(2022, 5, 20);
        Date sqlFromLocalDate = Converter.convertToSqlDate(localDate);
        assertNotNull(sqlFromLocalDate);
        assertEquals(Date.valueOf(localDate).getTime(), sqlFromLocalDate.getTime());

        // 3. java.time.LocalDateTime -> java.sql.Date (date part only)
        LocalDateTime localDateTime = LocalDateTime.of(2022, 5, 20, 15, 30, 45);
        Date sqlFromLocalDateTime = Converter.convertToSqlDate(localDateTime);
        assertNotNull(sqlFromLocalDateTime);
        assertEquals(Date.valueOf(localDateTime.toLocalDate()).getTime(), sqlFromLocalDateTime.getTime());

        // 4. java.sql.Timestamp -> java.sql.Date
        Timestamp timestamp = new Timestamp(1_640_995_200_000L); // same instant as utilDate
        Date sqlFromTimestamp = Converter.convertToSqlDate(timestamp);
        assertNotNull(sqlFromTimestamp);
        assertEquals(new Date(timestamp.getTime()).getTime(), sqlFromTimestamp.getTime());

        // 5. String (ISO‑8601 date) -> java.sql.Date
        String isoDate = "2021-12-31";
        Date sqlFromString = Converter.convertToSqlDate(isoDate);
        assertNotNull(sqlFromString);
        assertEquals(Date.valueOf(isoDate).getTime(), sqlFromString.getTime());

        // 6. null input returns null
        assertNull(Converter.convertToSqlDate(null));

        // 7. Unsupported type (e.g., Boolean) should return null (no exception)
        assertNull(Converter.convertToSqlDate(Boolean.TRUE));
    }
}
