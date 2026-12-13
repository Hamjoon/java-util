package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * Tests for {@link Converter#convertToLocalDate(Object)}.
 */
public class Converter_convertToLocalDate_15_SBDTest {

    @Test
    public void testConvertToLocalDate() {
        // 1. null input should return null
        assertNull("Null input must return null", Converter.convertToLocalDate(null));

        // 2. Input is already a LocalDate – should be returned unchanged
        LocalDate expected = LocalDate.of(2021, 12, 31);
        assertEquals("LocalDate input should be returned unchanged",
                expected, Converter.convertToLocalDate(expected));

        // 3. LocalDateTime – only the date part should be kept
        LocalDateTime ldt = LocalDateTime.of(2021, 12, 31, 23, 59, 59);
        assertEquals("LocalDateTime should be converted to its date component",
                expected, Converter.convertToLocalDate(ldt));

        // 4. java.sql.Date – should map directly to the same LocalDate
        java.sql.Date sqlDate = java.sql.Date.valueOf(expected);
        assertEquals("java.sql.Date should be converted to the same LocalDate",
                expected, Converter.convertToLocalDate(sqlDate));

        // 5. java.util.Date – conversion uses the epoch milliseconds, should match the same day
        Date utilDate = new Date(sqlDate.getTime());
        assertEquals("java.util.Date should be converted to the same LocalDate",
                expected, Converter.convertToLocalDate(utilDate));

        // 6. String in ISO-8601 format – should be parsed to LocalDate
        assertEquals("ISO‑8601 String should be parsed to LocalDate",
                expected, Converter.convertToLocalDate("2021-12-31"));
    }
}
