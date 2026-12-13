package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link Converter#convertToLocalDate(Object)}.
 */
public class Converter_convertToLocalDate_15_SDTest {

    @Test
    public void testConvertToLocalDate() {
        // 1. null input should return null
        assertNull("Null input must return null", Converter.convertToLocalDate(null));

        // 2. Input already a LocalDate should be returned unchanged (or equal)
        LocalDate original = LocalDate.of(2020, 1, 15);
        LocalDate fromLocalDate = Converter.convertToLocalDate(original);
        assertEquals("LocalDate input should be returned unchanged", original, fromLocalDate);

        // 3. java.util.Date conversion (epoch 0 -> 1970‑01‑01 in the default zone)
        Date utilDate = new Date(0L);
        LocalDate expectedFromUtilDate = Instant.ofEpochMilli(0L)
                                                .atZone(ZoneId.systemDefault())
                                                .toLocalDate();
        assertEquals("java.util.Date should convert to the correct LocalDate",
                     expectedFromUtilDate,
                     Converter.convertToLocalDate(utilDate));

        // 4. java.sql.Date conversion
        java.sql.Date sqlDate = java.sql.Date.valueOf("2022-12-31");
        assertEquals("java.sql.Date should convert to the correct LocalDate",
                     LocalDate.of(2022, 12, 31),
                     Converter.convertToLocalDate(sqlDate));

        // 5. String conversion (ISO‑8601 format)
        String isoString = "2021-05-20";
        assertEquals("ISO‑8601 String should convert to the correct LocalDate",
                     LocalDate.of(2021, 5, 20),
                     Converter.convertToLocalDate(isoString));
    }
}
