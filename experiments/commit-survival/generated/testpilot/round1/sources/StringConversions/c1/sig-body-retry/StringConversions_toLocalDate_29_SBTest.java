package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link StringConversions#toLocalDate(Object, Converter)}.
 */
public class StringConversions_toLocalDate_29_SBTest {

    /**
     * Minimal stub implementation of {@link Converter} that satisfies the
     * requirements of {@link StringConversions#toLocalDate(Object, Converter)}.
     * The stub returns an empty options map and does not perform any conversion
     * itself – the conversion logic under test lives inside {@code StringConversions}.
     */
    private static final Converter STUB_CONVERTER = new Converter() {
        @Override
        public <T> T convert(Object source, Class<T> targetClass) {
            // This method is never called by the code path exercised in this test.
            return null;
        }

        @Override
        public Map<String, Object> getOptions() {
            // Return an empty, non‑null map to avoid NPEs inside StringConversions.
            return Collections.emptyMap();
        }

        @Override
        public void setOptions(Map<String, Object> options) {
            // No‑op – not needed for the test.
        }
    };

    @Test
    public void testToLocalDate() {
        // null input should return null
        assertNull(StringConversions.toLocalDate(null, STUB_CONVERTER));

        // Direct LocalDate instance
        LocalDate ld = LocalDate.of(2021, 5, 20);
        assertEquals(ld, StringConversions.toLocalDate(ld, STUB_CONVERTER));

        // LocalDateTime – only the date part is kept
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59);
        assertEquals(ldt.toLocalDate(), StringConversions.toLocalDate(ldt, STUB_CONVERTER));

        // ZonedDateTime – only the date part is kept
        ZonedDateTime zdt = ZonedDateTime.of(2023, 1, 2, 10, 15, 0, 0, ZoneId.of("UTC"));
        assertEquals(zdt.toLocalDate(), StringConversions.toLocalDate(zdt, STUB_CONVERTER));

        // java.sql.Date – should be converted to its LocalDate representation
        java.sql.Date sqlDate = java.sql.Date.valueOf("2024-02-29");
        assertEquals(sqlDate.toLocalDate(), StringConversions.toLocalDate(sqlDate, STUB_CONVERTER));

        // String representation of a date – should be parsed correctly
        String dateStr = "2025-07-04";
        assertEquals(LocalDate.parse(dateStr), StringConversions.toLocalDate(dateStr, STUB_CONVERTER));
    }
}
