package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.sql.Date; // java.sql.Date (extends java.util.Date)

public class Converter_convertToLocalDate_15_SBDTest {

    @Test
    public void testConvertToLocalDate() {
        // null input should return null
        assertNull(Converter.convertToLocalDate(null));

        // Already a LocalDate should be returned unchanged
        LocalDate original = LocalDate.of(2022, 12, 31);
        assertEquals(original, Converter.convertToLocalDate(original));

        // String in ISO-8601 format should be parsed correctly
        assertEquals(LocalDate.of(2023, 5, 1), Converter.convertToLocalDate("2023-05-01"));

        // java.sql.Date (which extends java.util.Date) should be converted correctly
        Date sqlDate = Date.valueOf("2021-01-15");
        assertEquals(LocalDate.of(2021, 1, 15), Converter.convertToLocalDate(sqlDate));

        // java.time.LocalDateTime should be truncated to the date part
        LocalDateTime dateTime = LocalDateTime.of(2020, 2, 29, 13, 45);
        assertEquals(LocalDate.of(2020, 2, 29), Converter.convertToLocalDate(dateTime));

        // Invalid string should result in an exception (any RuntimeException is acceptable)
        try {
            Converter.convertToLocalDate("not-a-date");
            fail("Expected an exception for an invalid date string");
        } catch (Exception ignored) {
            // Expected path
        }
    }
}
