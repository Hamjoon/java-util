package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.Date as UtilDate;
import java.time.LocalDate;

/**
 * Tests for {@link Converter#convertToSqlDate(Object)}.
 */
public class Converter_convertToSqlDate_14_SDTest {

    @Test
    public void testConvertToSqlDate() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToSqlDate(null));

        // java.util.Date conversion
        UtilDate utilDate = new UtilDate(0L); // epoch start
        Date sqlFromUtil = Converter.convertToSqlDate(utilDate);
        assertEquals("java.util.Date should convert to equivalent java.sql.Date",
                new Date(0L), sqlFromUtil);

        // java.time.LocalDate conversion
        LocalDate localDate = LocalDate.of(2021, 5, 20);
        Date sqlFromLocal = Converter.convertToSqlDate(localDate);
        assertEquals("LocalDate should convert to matching java.sql.Date",
                Date.valueOf(localDate), sqlFromLocal);

        // java.sql.Timestamp conversion
        Timestamp timestamp = new Timestamp(1621516800000L); // 2021-05-20 00:00:00 UTC
        Date sqlFromTimestamp = Converter.convertToSqlDate(timestamp);
        assertEquals("Timestamp should convert to matching java.sql.Date",
                Date.valueOf(localDate), sqlFromTimestamp);

        // String conversion (ISO-8601 date format)
        String dateString = "2022-12-31";
        Date sqlFromString = Converter.convertToSqlDate(dateString);
        assertEquals("String in ISO-8601 format should convert to matching java.sql.Date",
                Date.valueOf(LocalDate.parse(dateString)), sqlFromString);
    }
}
