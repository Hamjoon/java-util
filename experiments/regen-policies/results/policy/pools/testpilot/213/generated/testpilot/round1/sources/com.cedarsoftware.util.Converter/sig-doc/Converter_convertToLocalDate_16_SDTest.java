package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.*;
import java.util.Date;
import java.sql.*;

public class Converter_convertToLocalDate_16_SDTest {

    @Test
    public void testConvertToLocalDate() {
        // null input should return null
        assertNull(Converter.convertToLocalDate(null));

        // LocalDate input should be returned unchanged
        LocalDate today = LocalDate.now();
        assertEquals(today, Converter.convertToLocalDate(today));

        // java.util.Date (instant) conversion
        Date utilDate = Date.from(Instant.parse("2023-01-15T12:34:56Z"));
        assertEquals(LocalDate.of(2023, 1, 15), Converter.convertToLocalDate(utilDate));

        // java.sql.Date conversion
        java.sql.Date sqlDate = java.sql.Date.valueOf("2022-12-31");
        assertEquals(LocalDate.of(2022, 12, 31), Converter.convertToLocalDate(sqlDate));

        // LocalDateTime conversion (time part ignored)
        LocalDateTime ldt = LocalDateTime.of(2021, 5, 20, 13, 45, 30);
        assertEquals(LocalDate.of(2021, 5, 20), Converter.convertToLocalDate(ldt));

        // ZonedDateTime conversion (time zone ignored)
        ZonedDateTime zdt = ZonedDateTime.of(2020, 2, 29, 10, 0, 0, 0, ZoneId.of("UTC"));
        assertEquals(LocalDate.of(2020, 2, 29), Converter.convertToLocalDate(zdt));

        // String in ISO-8601 format conversion
        String isoString = "2019-07-04";
        assertEquals(LocalDate.of(2019, 7, 4), Converter.convertToLocalDate(isoString));
    }
}
