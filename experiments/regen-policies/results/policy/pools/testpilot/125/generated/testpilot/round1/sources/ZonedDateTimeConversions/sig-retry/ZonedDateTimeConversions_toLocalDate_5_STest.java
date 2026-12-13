package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toLocalDate_5_STest {

    /**
     * Minimal stub implementation of the {@link Converter} interface that provides a non‑null
     * instance for the tests. Only {@link #getOptions()} is required for the current
     * conversion logic; all other methods throw {@link UnsupportedOperationException}
     * because they are not exercised by the test suite.
     */
    private static final Converter DUMMY_CONVERTER = new Converter() {
        @Override
        public Map<String, Object> getOptions() {
            return Collections.emptyMap();
        }

        // The following methods are not needed for the tests; they are present only
        // to satisfy the interface contract.
        @Override
        public <T> T convert(Object source, Class<T> targetClass) {
            throw new UnsupportedOperationException("Not used in this test");
        }

        @Override
        public <T> T convert(Object source, Class<T> targetClass, Map<String, Object> options) {
            throw new UnsupportedOperationException("Not used in this test");
        }
    };

    @Test
    public void testToLocalDate() {
        // 1. Convert a ZonedDateTime – the most direct supported type.
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneId.of("UTC"));
        LocalDate expectedFromZdt = LocalDate.of(2023, 5, 15);
        LocalDate actualFromZdt = ZonedDateTimeConversions.toLocalDate(zdt, DUMMY_CONVERTER);
        assertEquals("ZonedDateTime should be converted to its LocalDate part", expectedFromZdt, actualFromZdt);

        // 2. Convert a java.time.LocalDate – should be returned unchanged.
        LocalDate originalLocalDate = LocalDate.of(2021, 12, 31);
        LocalDate actualFromLocalDate = ZonedDateTimeConversions.toLocalDate(originalLocalDate, DUMMY_CONVERTER);
        assertSame("LocalDate should be returned as‑is", originalLocalDate, actualFromLocalDate);

        // 3. Convert a String in ISO‑8601 format – the conversion should parse the date.
        String isoDateString = "2022-08-04";
        LocalDate expectedFromString = LocalDate.of(2022, 8, 4);
        LocalDate actualFromString = ZonedDateTimeConversions.toLocalDate(isoDateString, DUMMY_CONVERTER);
        assertEquals("ISO‑8601 date string should be parsed to LocalDate", expectedFromString, actualFromString);

        // 4. Null input should yield null (graceful handling).
        assertNull("Null input should return null", ZonedDateTimeConversions.toLocalDate(null, DUMMY_CONVERTER));
    }
}
