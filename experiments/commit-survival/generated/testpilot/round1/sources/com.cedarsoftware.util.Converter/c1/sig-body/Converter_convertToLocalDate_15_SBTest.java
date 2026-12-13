package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Tests for {@link Converter#convertToLocalDate(Object)}.
 */
public class Converter_convertToLocalDate_15_SBTest {

    @Test
    public void testConvertToLocalDate() {
        // 1. null input should return null
        assertNull("null should convert to null", Converter.convertToLocalDate(null));

        // 2. Already a LocalDate – should be returned unchanged
        LocalDate today = LocalDate.now();
        assertEquals("LocalDate input should be returned unchanged", today,
                Converter.convertToLocalDate(today));

        // 3. java.util.Date – conversion based on the instant in UTC
        java.util.Date utilDate = java.util.Date.from(Instant.parse("2023-08-15T00:00:00Z"));
        LocalDate expected = LocalDate.of(2023, 8, 15);
        assertEquals("java.util.Date should convert to correct LocalDate", expected,
                Converter.convertToLocalDate(utilDate));

        // 4. java.sql.Date – should map directly to the same LocalDate
        java.sql.Date sqlDate = java.sql.Date.valueOf(expected);
        assertEquals("java.sql.Date should convert to correct LocalDate", expected,
                Converter.convertToLocalDate(sqlDate));

        // 5. String in ISO‑8601 format – should be parsed correctly
        assertThat("ISO‑8601 String should convert to correct LocalDate",
                Converter.convertToLocalDate("2023-08-15"),
                Matchers.is(expected));
    }
}
