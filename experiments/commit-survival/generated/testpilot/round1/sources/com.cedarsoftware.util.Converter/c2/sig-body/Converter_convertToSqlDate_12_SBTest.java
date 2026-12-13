package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;
import java.util.Objects;

/**
 * Tests for {@link Converter#convertToSqlDate(Object)}.
 */
public class Converter_convertToSqlDate_12_SBTest {

    @Test
    public void testConvertToSqlDate() {
        // 1. Null input should return null.
        assertNull("Null input must produce null", Converter.convertToSqlDate(null));

        // 2. java.util.Date conversion – the millisecond value must be preserved.
        java.util.Date utilDate = new java.util.Date(1630454400000L); // 2021‑09‑01 00:00:00 UTC
        Date sqlFromUtil = Converter.convertToSqlDate(utilDate);
        assertNotNull("Conversion from java.util.Date must not be null", sqlFromUtil);
        assertEquals("Millisecond value must be identical after conversion",
                utilDate.getTime(), sqlFromUtil.getTime());

        // 3. java.time.LocalDate conversion – should match Date.valueOf(LocalDate).
        java.time.LocalDate localDate = java.time.LocalDate.of(2022, 3, 15);
        Date sqlFromLocal = Converter.convertToSqlDate(localDate);
        assertNotNull("Conversion from java.time.LocalDate must not be null", sqlFromLocal);
        Date expectedFromLocal = Date.valueOf(localDate);
        assertEquals("LocalDate conversion must equal Date.valueOf(LocalDate)",
                expectedFromLocal, sqlFromLocal);

        // 4. String conversion – ISO‑8601 date string must be parsed correctly.
        String isoDate = "2023-07-20";
        Date sqlFromString = Converter.convertToSqlDate(isoDate);
        assertNotNull("Conversion from ISO‑8601 String must not be null", sqlFromString);
        Date expectedFromString = Date.valueOf(isoDate);
        assertEquals("String conversion must equal Date.valueOf(String)",
                expectedFromString, sqlFromString);
    }
}
