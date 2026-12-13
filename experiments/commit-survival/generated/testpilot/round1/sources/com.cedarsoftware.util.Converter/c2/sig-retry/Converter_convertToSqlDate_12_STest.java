package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;

/**
 * Tests for {@link Converter#convertToSqlDate(Object)}.
 */
public class Converter_convertToSqlDate_12_STest {

    @Test
    public void testConvertToSqlDate() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToSqlDate(null));

        // java.util.Date (epoch start)
        java.util.Date utilDate = new java.util.Date(0L);
        Date sqlFromUtil = Converter.convertToSqlDate(utilDate);
        assertNotNull("Conversion from java.util.Date should not be null", sqlFromUtil);
        assertEquals("SQL Date from java.util.Date should preserve the same epoch ms",
                     0L, sqlFromUtil.getTime());

        // java.time.LocalDate
        LocalDate localDate = LocalDate.of(2021, 12, 31);
        Date sqlFromLocal = Converter.convertToSqlDate(localDate);
        assertEquals("SQL Date from LocalDate should match Date.valueOf",
                     Date.valueOf(localDate), sqlFromLocal);

        // String in ISO-8601 format
        Date sqlFromString = Converter.convertToSqlDate("2022-02-28");
        assertEquals("SQL Date from ISO string should match expected date",
                     Date.valueOf(LocalDate.of(2022, 2, 28)), sqlFromString);

        // java.sql.Timestamp (date part only should be kept)
        Timestamp timestamp = Timestamp.valueOf("2020-05-10 15:30:45.123");
        Date sqlFromTimestamp = Converter.convertToSqlDate(timestamp);
        // Verify that the date component matches; the time component may be retained by the implementation.
        assertEquals("SQL Date from Timestamp should have the correct date component",
                     LocalDate.of(2020, 5, 10), sqlFromTimestamp.toLocalDate());
    }
}
