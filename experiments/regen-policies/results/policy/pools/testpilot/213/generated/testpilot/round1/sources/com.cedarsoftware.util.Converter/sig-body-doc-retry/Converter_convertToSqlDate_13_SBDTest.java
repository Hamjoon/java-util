package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.util.Date;   // java.util.Date

public class Converter_convertToSqlDate_13_SBDTest {

    @Test
    public void testConvertToSqlDate() {
        // null input should return null
        assertNull(Converter.convertToSqlDate(null));

        // java.util.Date conversion (epoch start)
        Date utilDate = new Date(0L);
        java.sql.Date sqlFromUtil = Converter.convertToSqlDate(utilDate);
        assertEquals(new java.sql.Date(0L), sqlFromUtil);

        // java.time.LocalDate conversion
        LocalDate localDate = LocalDate.of(2023, 1, 15);
        java.sql.Date sqlFromLocal = Converter.convertToSqlDate(localDate);
        assertEquals(java.sql.Date.valueOf(localDate), sqlFromLocal);

        // String conversion (ISO-8601 format)
        String dateString = "2022-12-31";
        java.sql.Date sqlFromString = Converter.convertToSqlDate(dateString);
        assertEquals(java.sql.Date.valueOf(dateString), sqlFromString);
    }
}
