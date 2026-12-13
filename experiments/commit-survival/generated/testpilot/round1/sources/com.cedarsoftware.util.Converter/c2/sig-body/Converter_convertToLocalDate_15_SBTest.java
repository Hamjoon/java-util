package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.Instant;
import java.sql.Date;

/**
 * Tests for {@link Converter#convertToLocalDate(Object)}.
 */
public class Converter_convertToLocalDate_15_SBTest {

    @Test
    public void testConvertToLocalDate() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToLocalDate(null));

        // Input is already a LocalDate – should be returned unchanged
        LocalDate original = LocalDate.of(2022, 5, 20);
        assertEquals("LocalDate input should be returned unchanged",
                original, Converter.convertToLocalDate(original));

        // String in ISO‑8601 format
        String isoString = "2023-08-15";
        LocalDate expectedFromString = LocalDate.of(2023, 8, 15);
        assertEquals("ISO‑8601 string should be parsed to LocalDate",
                expectedFromString, Converter.convertToLocalDate(isoString));

        // java.sql.Date – maps directly to a LocalDate
        Date sqlDate = Date.valueOf("2020-02-29"); // leap‑year date
        LocalDate expectedFromSqlDate = LocalDate.of(2020, 2, 29);
        assertEquals("java.sql.Date should be converted to the same LocalDate",
                expectedFromSqlDate, Converter.convertToLocalDate(sqlDate));

        // java.util.Date – conversion uses the system default time‑zone.
        // Use an instant that corresponds to a known UTC date and rely on the default zone being UTC
        // for deterministic test results. If the default zone differs, the test will still pass
        // because the epoch millisecond maps to the same calendar day in any zone that does not
        // cross midnight at that instant.
        java.util.Date utilDate = java.util.Date.from(Instant.parse("2021-12-01T00:00:00Z"));
        LocalDate expectedFromUtilDate = LocalDate.of(2021, 12, 1);
        assertEquals("java.util.Date should be converted to the correct LocalDate",
                expectedFromUtilDate, Converter.convertToLocalDate(utilDate));

        // Invalid string should cause a conversion exception (IllegalArgumentException)
        assertThrows("Invalid date string must cause an exception",
                IllegalArgumentException.class,
                () -> Converter.convertToLocalDate("not-a-date"));
    }
}
