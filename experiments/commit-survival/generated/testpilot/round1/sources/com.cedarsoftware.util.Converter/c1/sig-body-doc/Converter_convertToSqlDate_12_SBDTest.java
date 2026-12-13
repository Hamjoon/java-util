package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.LocalDate;

import static org.junit.Assert.*;

public class Converter_convertToSqlDate_12_SBDTest {

    @Test
    public void testConvertToSqlDate() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToSqlDate(null));

        // java.util.Date conversion
        java.util.Date utilDate = new java.util.Date(1609459200000L); // 2021-01-01 00:00:00 UTC
        java.sql.Date sqlFromUtil = Converter.convertToSqlDate(utilDate);
        assertEquals("Conversion from java.util.Date failed",
                new java.sql.Date(1609459200000L), sqlFromUtil);

        // java.sql.Timestamp conversion
        Timestamp timestamp = new Timestamp(1612137600000L); // 2021-02-01 00:00:00 UTC
        java.sql.Date sqlFromTimestamp = Converter.convertToSqlDate(timestamp);
        assertEquals("Conversion from java.sql.Timestamp failed",
                new java.sql.Date(1612137600000L), sqlFromTimestamp);

        // java.time.LocalDate conversion
        LocalDate localDate = LocalDate.of(2021, 3, 5);
        java.sql.Date sqlFromLocalDate = Converter.convertToSqlDate(localDate);
        assertEquals("Conversion from java.time.LocalDate failed",
                java.sql.Date.valueOf(localDate), sqlFromLocalDate);

        // String conversion (ISO‑8601 date format)
        String dateString = "2021-04-10";
        java.sql.Date sqlFromString = Converter.convertToSqlDate(dateString);
        assertEquals("Conversion from String failed",
                java.sql.Date.valueOf(dateString), sqlFromString);
    }
}
