package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.Instant;
import java.util.Date;
import java.sql.Date as SqlDate;

/**
 * Tests for {@link Converter#convertToLocalDate(Object)}.
 */
public class Converter_convertToLocalDate_15_SDTest {

    @Test
    public void testConvertToLocalDate() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToLocalDate(null));

        // Input already a LocalDate should be returned unchanged (same instance)
        LocalDate original = LocalDate.of(2021, 5, 20);
        assertSame("LocalDate instance should be returned unchanged", original,
                Converter.convertToLocalDate(original));

        // java.sql.Date should be converted to the equivalent LocalDate
        SqlDate sqlDate = SqlDate.valueOf("2022-01-15");
        LocalDate expectedFromSql = LocalDate.of(2022, 1, 15);
        assertEquals("java.sql.Date should convert to correct LocalDate",
                expectedFromSql, Converter.convertToLocalDate(sqlDate));

        // java.util.Date (instant) should be converted to the correct LocalDate (UTC)
        Date utilDate = Date.from(Instant.parse("2023-03-10T00:00:00Z"));
        LocalDate expectedFromUtil = LocalDate.of(2023, 3, 10);
        assertEquals("java.util.Date should convert to correct LocalDate",
                expectedFromUtil, Converter.convertToLocalDate(utilDate));

        // String in ISO-8601 format should be parsed to LocalDate
        String isoString = "2024-12-31";
        LocalDate expectedFromString = LocalDate.of(2024, 12, 31);
        assertEquals("ISO‑8601 String should convert to correct LocalDate",
                expectedFromString, Converter.convertToLocalDate(isoString));
    }
}
