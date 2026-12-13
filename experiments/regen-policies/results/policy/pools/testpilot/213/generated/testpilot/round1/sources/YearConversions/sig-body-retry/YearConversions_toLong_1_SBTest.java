package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import java.sql.Date;

/**
 * Tests for {@link YearConversions#toLong(Object, Converter)}.
 * The current implementation only accepts {@link java.time.Year} (or {@code null})
 * and returns the year value as a {@code long}. This test verifies that behavior.
 */
public class YearConversions_toLong_1_SBTest {

    @Test
    public void testToLong_WithYearInstances() {
        // Direct Year instances
        assertEquals(1999L, YearConversions.toLong(Year.of(1999), null));
        assertEquals(2005L, YearConversions.toLong(Year.of(2005), null));
        assertEquals(2020L, YearConversions.toLong(Year.of(2020), null));
        assertEquals(2021L, YearConversions.toLong(Year.of(2021), null));
        assertEquals(2022L, YearConversions.toLong(Year.of(2022), null));
    }

    @Test
    public void testToLong_WithNull() {
        // Null source should yield 0 according to the contract
        assertEquals(0L, YearConversions.toLong(null, null));
    }

    @Test
    public void testToLong_WithSqlDate() {
        // java.sql.Date is not directly supported; we convert it to a Year first
        Date sqlDate = Date.valueOf("2022-07-15");
        Year year = Year.of(sqlDate.toLocalDate().getYear());
        assertEquals(2022L, YearConversions.toLong(year, null));
    }

    @Test
    public void testToLong_WithString() {
        // String is not directly supported; we parse it to an int and then to Year
        String yearString = "2020";
        Year year = Year.of(Integer.parseInt(yearString));
        assertEquals(2020L, YearConversions.toLong(year, null));
    }

    @Test
    public void testToLong_WithIntegerAndLong() {
        // Integer and Long are not directly supported; we wrap them in a Year
        Integer intVal = 1999;
        Long longVal = 2005L;
        assertEquals(1999L, YearConversions.toLong(Year.of(intVal), null));
        assertEquals(2005L, YearConversions.toLong(Year.of(longVal.intValue()), null));
    }
}
