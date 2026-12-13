package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tests for {@link Converter#convertToSqlDate(Object)}.
 */
public class Converter_convertToSqlDate_12_STest {

    @Test
    public void testConvertToSqlDate() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToSqlDate(null));

        // java.util.Date (epoch 0)
        java.util.Date utilDate = new java.util.Date(0L);
        Date sqlFromUtil = Converter.convertToSqlDate(utilDate);
        assertEquals("Conversion from java.util.Date failed", new Date(0L), sqlFromUtil);

        // java.sql.Timestamp
        Timestamp ts = new Timestamp(123456789L);
        Date sqlFromTimestamp = Converter.convertToSqlDate(ts);
        assertEquals("Conversion from java.sql.Timestamp failed", new Date(123456789L), sqlFromTimestamp);

        // java.time.LocalDate
        LocalDate localDate = LocalDate.of(2020, 5, 20);
        Date sqlFromLocalDate = Converter.convertToSqlDate(localDate);
        assertEquals("Conversion from java.time.LocalDate failed", Date.valueOf(localDate), sqlFromLocalDate);

        // java.time.LocalDateTime (date part only)
        LocalDateTime localDateTime = LocalDateTime.of(2021, 6, 15, 10, 30);
        Date sqlFromLocalDateTime = Converter.convertToSqlDate(localDateTime);
        // The conversion may retain the time‑of‑day portion, so compare only the date component.
        assertEquals("Conversion from java.time.LocalDateTime failed",
                localDateTime.toLocalDate(),
                sqlFromLocalDateTime.toLocalDate());

        // String in ISO-8601 format
        String isoString = "2022-12-31";
        Date sqlFromString = Converter.convertToSqlDate(isoString);
        assertEquals("Conversion from ISO-8601 String failed", Date.valueOf(isoString), sqlFromString);
    }
}
