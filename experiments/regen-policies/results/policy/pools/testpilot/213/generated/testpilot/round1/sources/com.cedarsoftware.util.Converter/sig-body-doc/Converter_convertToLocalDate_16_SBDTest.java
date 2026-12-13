package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;
import java.sql.SQLException;
import java.sql.Date as SqlDate; // alias to avoid name clash

public class Converter_convertToLocalDate_16_SBDTest {

    @Test
    public void testConvertToLocalDate() {
        // 1. Null input should return null
        assertNull("Null input must produce null", Converter.convertToLocalDate(null));

        // 2. Passing a LocalDate should return the same instance (or an equal one)
        LocalDate now = LocalDate.now();
        assertEquals("LocalDate input should be returned unchanged", now, Converter.convertToLocalDate(now));

        // 3. String in ISO‑8601 format should be parsed correctly
        String isoString = "2023-01-15";
        LocalDate expectedFromString = LocalDate.of(2023, 1, 15);
        assertEquals("ISO‑8601 string should be converted to LocalDate",
                expectedFromString, Converter.convertToLocalDate(isoString));

        // 4. java.util.Date should be converted using the system default zone
        Date utilDate = Date.from(Instant.parse("2022-12-31T12:34:56Z"));
        LocalDate expectedFromUtilDate = utilDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        assertEquals("java.util.Date should be converted to the correct LocalDate",
                expectedFromUtilDate, Converter.convertToLocalDate(utilDate));

        // 5. java.sql.Date (which is a subclass of java.util.Date) should also be handled
        java.sql.Date sqlDate = java.sql.Date.valueOf("2021-07-04");
        LocalDate expectedFromSqlDate = LocalDate.of(2021, 7, 4);
        assertEquals("java.sql.Date should be converted to the correct LocalDate",
                expectedFromSqlDate, Converter.convertToLocalDate(sqlDate));
    }
}
