package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Map;

/**
 * Tests for {@link LocalDateTimeConversions#toYear(Object, Converter)}.
 */
public class LocalDateTimeConversions_toYear_16_STest {

    /**
     * Minimal stub implementation of {@link Converter} that satisfies the
     * requirements of {@link LocalDateTimeConversions#toYear(Object, Converter)}.
     * All methods return harmless defaults; only {@link #getOptions()} is needed
     * to avoid a {@code NullPointerException}.
     */
    private static class DummyConverter implements Converter {
        @Override
        public Map<String, Object> getOptions() {
            return Collections.emptyMap();
        }

        // The remaining methods are not used by the conversion logic in this test.
        @Override public void setOptions(Map<String, Object> options) { }
        @Override public boolean isStrict() { return false; }
        @Override public void setStrict(boolean strict) { }
        @Override public boolean isAllowNull() { return true; }
        @Override public void setAllowNull(boolean allowNull) { }
        @Override public <T> T convert(Object source, Class<T> target) { return null; }
        @Override public <T> T convert(Object source, java.lang.reflect.Type target) { return null; }
    }

    @Test
    public void testToYear() {
        Converter dummy = new DummyConverter();

        // 1. Convert from a LocalDateTime – the year should be extracted directly.
        LocalDateTime ldt = LocalDateTime.of(2020, 2, 29, 10, 15, 30);
        Year fromLdt = LocalDateTimeConversions.toYear(ldt, dummy);
        assertEquals("Year extracted from LocalDateTime is incorrect", Year.of(2020), fromLdt);

        // 2. Convert from a java.util.Date – the year should be derived from the calendar fields.
        Calendar cal = new GregorianCalendar(2019, Calendar.MARCH, 15);
        Date date = cal.getTime();
        Year fromDate = LocalDateTimeConversions.toYear(date, dummy);
        assertEquals("Year extracted from java.util.Date is incorrect", Year.of(2019), fromDate);

        // 3. Convert from a java.time.Year – the same instance (or equal value) should be returned.
        Year originalYear = Year.of(2025);
        Year fromYear = LocalDateTimeConversions.toYear(originalYear, dummy);
        assertEquals("Year passed through unchanged is incorrect", originalYear, fromYear);

        // 4. Convert from a numeric type (Integer) – the integer value should be interpreted as a year.
        Integer numericYear = 2022;
        Year fromNumber = LocalDateTimeConversions.toYear(numericYear, dummy);
        assertEquals("Year extracted from Integer is incorrect", Year.of(2022), fromNumber);

        // 5. Convert from a String that represents a year – the string should be parsed.
        String yearString = "1999";
        Year fromString = LocalDateTimeConversions.toYear(yearString, dummy);
        assertEquals("Year parsed from String is incorrect", Year.of(1999), fromString);
    }
}
