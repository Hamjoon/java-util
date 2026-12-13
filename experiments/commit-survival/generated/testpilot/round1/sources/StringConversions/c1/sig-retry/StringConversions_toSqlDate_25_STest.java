package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class StringConversions_toSqlDate_25_STest {

    @Test
    public void testToSqlDate() {
        // a Converter instance is required – the implementation does not need any special configuration
        Converter converter = new Converter();

        // null input should return null
        assertNull(StringConversions.toSqlDate(null, converter));

        // java.util.Date should be converted to java.sql.Date with same epoch milliseconds
        java.util.Date utilDate = new java.util.Date(0L);
        java.sql.Date sqlFromUtil = StringConversions.toSqlDate(utilDate, converter);
        assertEquals(new java.sql.Date(0L), sqlFromUtil);

        // java.sql.Date should be returned unchanged (value equality)
        java.sql.Date originalSql = new java.sql.Date(123456789L);
        java.sql.Date sqlFromSql = StringConversions.toSqlDate(originalSql, converter);
        assertEquals(originalSql, sqlFromSql);

        // String in ISO format should be parsed to java.sql.Date
        String isoDate = "2023-01-15";
        java.sql.Date expected = java.sql.Date.valueOf(isoDate);
        java.sql.Date sqlFromString = StringConversions.toSqlDate(isoDate, converter);
        assertEquals(expected, sqlFromString);
    }
}
