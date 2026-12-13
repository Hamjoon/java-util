package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.sql.Date;   // java.sql.Date

public class Converter_convertToLocalDate_17_SDTest {

    @Test
    public void testConvertToLocalDate() {
        // 1. Null input should return null
        assertNull("Null input must return null", Converter.convertToLocalDate(null));

        // 2. Already a LocalDate – should be returned unchanged (equal)
        LocalDate localDate = LocalDate.of(2021, 5, 20);
        assertEquals("LocalDate input should be returned unchanged",
                localDate, Converter.convertToLocalDate(localDate));

        // 3. java.util.Date conversion (using system default zone)
        ZoneId zone = ZoneId.systemDefault();
        LocalDate expectedDate = LocalDate.of(2022, 3, 15);
        Date utilDate = Date.from(expectedDate.atStartOfDay(zone).toInstant());
        assertEquals("java.util.Date should be converted to the correct LocalDate",
                expectedDate, Converter.convertToLocalDate(utilDate));

        // 4. java.sql.Date conversion
        java.sql.Date sqlDate = java.sql.Date.valueOf(expectedDate);
        assertEquals("java.sql.Date should be converted to the correct LocalDate",
                expectedDate, Converter.convertToLocalDate(sqlDate));

        // 5. String conversion (ISO‑8601 format)
        String isoString = "2020-01-31";
        LocalDate fromString = LocalDate.of(2020, 1, 31);
        assertEquals("ISO‑8601 String should be converted to the correct LocalDate",
                fromString, Converter.convertToLocalDate(isoString));

        // 6. Long epoch‑millis conversion
        long epochMillis = expectedDate.atStartOfDay(zone).toInstant().toEpochMilli();
        assertEquals("Long epoch‑millis should be converted to the correct LocalDate",
                expectedDate, Converter.convertToLocalDate(Long.valueOf(epochMillis)));
    }
}
