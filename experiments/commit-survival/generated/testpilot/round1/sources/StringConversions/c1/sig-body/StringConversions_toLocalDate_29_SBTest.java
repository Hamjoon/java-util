package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link StringConversions#toLocalDate(Object, Converter)}.
 */
public class StringConversions_toLocalDate_29_SBTest {

    @Test
    public void testToLocalDate() {
        // null input should return null
        assertNull(StringConversions.toLocalDate(null, null));

        // Direct LocalDate instance
        LocalDate ld = LocalDate.of(2021, 5, 20);
        assertEquals(ld, StringConversions.toLocalDate(ld, null));

        // LocalDateTime – only the date part is kept
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59);
        assertEquals(ldt.toLocalDate(), StringConversions.toLocalDate(ldt, null));

        // ZonedDateTime – only the date part is kept
        ZonedDateTime zdt = ZonedDateTime.of(2023, 1, 2, 10, 15, 0, 0, ZoneId.of("UTC"));
        assertEquals(zdt.toLocalDate(), StringConversions.toLocalDate(zdt, null));

        // java.sql.Date – should be converted to its LocalDate representation
        java.sql.Date sqlDate = java.sql.Date.valueOf("2024-02-29");
        assertEquals(sqlDate.toLocalDate(), StringConversions.toLocalDate(sqlDate, null));

        // String representation of a date – should be parsed correctly
        String dateStr = "2025-07-04";
        assertEquals(LocalDate.parse(dateStr), StringConversions.toLocalDate(dateStr, null));
    }
}
