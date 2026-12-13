package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link Converter#convertToLocalDate(Object)}.
 */
public class Converter_convertToLocalDate_17_SBTest {

    @Test
    public void testConvertToLocalDate() {
        // 1. Input is already a LocalDate – should be returned unchanged.
        LocalDate today = LocalDate.now();
        assertEquals("LocalDate input should be returned unchanged",
                     today,
                     Converter.convertToLocalDate(today));

        // 2. java.util.Date should be converted to the same LocalDate (using system default zone).
        Date utilDate = Date.from(today.atStartOfDay(ZoneId.systemDefault()).toInstant());
        assertEquals("java.util.Date should convert to matching LocalDate",
                     today,
                     Converter.convertToLocalDate(utilDate));

        // 3. java.sql.Date should be converted to the same LocalDate.
        java.sql.Date sqlDate = java.sql.Date.valueOf(today);
        assertEquals("java.sql.Date should convert to matching LocalDate",
                     today,
                     Converter.convertToLocalDate(sqlDate));

        // 4. ISO‑8601 String should be parsed into the correct LocalDate.
        String isoString = today.toString(); // e.g., "2023-08-15"
        assertEquals("ISO‑8601 String should parse to matching LocalDate",
                     today,
                     Converter.convertToLocalDate(isoString));

        // 5. Null input should result in null output.
        assertNull("Null input should return null", Converter.convertToLocalDate(null));
    }
}
