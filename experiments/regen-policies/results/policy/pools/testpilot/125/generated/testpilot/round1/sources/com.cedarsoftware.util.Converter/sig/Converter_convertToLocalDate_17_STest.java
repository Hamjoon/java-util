package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToLocalDate_17_STest {

    @Test
    public void testConvertToLocalDate() {
        // 1. Pass a LocalDate – should be returned unchanged
        LocalDate original = LocalDate.of(2022, 3, 14);
        assertEquals(original, Converter.convertToLocalDate(original));

        // 2. Pass a java.util.Date – should be converted using the system default zone
        Date utilDate = Date.from(original.atStartOfDay(ZoneId.systemDefault()).toInstant());
        assertEquals(original, Converter.convertToLocalDate(utilDate));

        // 3. Pass a java.sql.Date – should be converted to the same LocalDate
        java.sql.Date sqlDate = java.sql.Date.valueOf(original);
        assertEquals(original, Converter.convertToLocalDate(sqlDate));

        // 4. Pass a String in ISO‑8601 format – should be parsed correctly
        String isoString = original.format(DateTimeFormatter.ISO_LOCAL_DATE);
        assertEquals(original, Converter.convertToLocalDate(isoString));

        // 5. Pass null – should return null (no exception)
        assertNull(Converter.convertToLocalDate(null));
    }
}
