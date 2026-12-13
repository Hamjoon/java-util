package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.sql.Date as SqlDate;

/**
 * Tests for {@link Converter#convertToLocalDate(Object)}.
 */
public class Converter_convertToLocalDate_15_STest {

    @Test
    public void testConvertToLocalDate() {
        // 1. Direct LocalDate instance – should be returned unchanged
        LocalDate original = LocalDate.of(2023, 8, 15);
        assertEquals("LocalDate should be returned unchanged", original,
                Converter.convertToLocalDate(original));

        // 2. java.sql.Date – should be converted to the same LocalDate
        SqlDate sqlDate = SqlDate.valueOf(original);
        assertEquals("java.sql.Date should convert to the same LocalDate", original,
                Converter.convertToLocalDate(sqlDate));

        // 3. java.util.Date – conversion uses the system default zone
        Date utilDate = Date.from(original.atStartOfDay(ZoneId.systemDefault()).toInstant());
        assertEquals("java.util.Date should convert to the same LocalDate", original,
                Converter.convertToLocalDate(utilDate));

        // 4. ISO‑8601 String – should be parsed to LocalDate
        String isoString = "2023-08-15";
        assertEquals("ISO‑8601 String should parse to LocalDate", original,
                Converter.convertToLocalDate(isoString));

        // 5. Null input – should return null rather than throwing
        assertNull("Null input should return null", Converter.convertToLocalDate(null));
    }
}
