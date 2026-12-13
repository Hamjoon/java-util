package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.sql.Date as SqlDate; // alias to avoid name clash

public class Converter_convertToLocalDate_17_SBDTest {

    @Test
    public void testConvertToLocalDate() {
        // 1. null input should return null
        assertNull("Null input must return null", Converter.convertToLocalDate(null));

        // 2. LocalDate input should be returned unchanged
        LocalDate expected = LocalDate.of(2023, 5, 10);
        assertEquals("LocalDate input should be returned unchanged",
                expected, Converter.convertToLocalDate(expected));

        // 3. java.util.Date input should be converted to the same LocalDate (using system default zone)
        Date utilDate = Date.from(expected.atStartOfDay(ZoneId.systemDefault()).toInstant());
        assertEquals("java.util.Date should convert to the correct LocalDate",
                expected, Converter.convertToLocalDate(utilDate));

        // 4. java.sql.Date input should be converted to the same LocalDate
        SqlDate sqlDate = SqlDate.valueOf(expected);
        assertEquals("java.sql.Date should convert to the correct LocalDate",
                expected, Converter.convertToLocalDate(sqlDate));

        // 5. String input in ISO-8601 format should be parsed to the correct LocalDate
        String isoString = "2023-05-10";
        assertEquals("ISO-8601 String should convert to the correct LocalDate",
                expected, Converter.convertToLocalDate(isoString));
    }
}
