package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Date;
import java.sql.Date as SqlDate;

import static org.junit.Assert.*;

public class MapConversions_toSqlDate_20_STest {

    @Test
    public void testToSqlDate() {
        // Create a mock Converter – the implementation of toSqlDate should not need it for the
        // cases we are exercising.
        Converter converter = Mockito.mock(Converter.class);

        // 1. java.util.Date should be converted to java.sql.Date with the same epoch milliseconds.
        Date utilDate = new Date(123_456_789L);
        java.sql.Date sqlFromUtil = MapConversions.toSqlDate(utilDate, converter);
        assertEquals(new java.sql.Date(123_456_789L), sqlFromUtil);

        // 2. java.sql.Date should be returned unchanged (identity).
        java.sql.Date originalSql = new java.sql.Date(987_654_321L);
        java.sql.Date sqlFromSql = MapConversions.toSqlDate(originalSql, converter);
        assertSame(originalSql, sqlFromSql);

        // 3. A correctly‑formatted String should be parsed into a java.sql.Date.
        java.sql.Date sqlFromString = MapConversions.toSqlDate("2023-03-15", converter);
        assertEquals(java.sql.Date.valueOf("2023-03-15"), sqlFromString);

        // 4. Null input should yield null output.
        assertNull(MapConversions.toSqlDate(null, converter));

        // Verify that the mock Converter was never used – the method handled all cases itself.
        Mockito.verifyNoInteractions(converter);
    }
}
