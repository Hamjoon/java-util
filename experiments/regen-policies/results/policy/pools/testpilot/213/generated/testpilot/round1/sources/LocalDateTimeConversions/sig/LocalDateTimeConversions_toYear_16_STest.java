package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * Tests for {@link LocalDateTimeConversions#toYear(Object, Converter)}.
 */
public class LocalDateTimeConversions_toYear_16_STest {

    @Test
    public void testToYear() {
        // 1. Convert from a LocalDateTime – the year should be extracted directly.
        LocalDateTime ldt = LocalDateTime.of(2020, 2, 29, 10, 15, 30);
        Year fromLdt = LocalDateTimeConversions.toYear(ldt, null);
        assertEquals("Year extracted from LocalDateTime is incorrect", Year.of(2020), fromLdt);

        // 2. Convert from a java.util.Date – the year should be derived from the calendar fields.
        Calendar cal = new GregorianCalendar(2019, Calendar.MARCH, 15);
        Date date = cal.getTime();
        Year fromDate = LocalDateTimeConversions.toYear(date, null);
        assertEquals("Year extracted from java.util.Date is incorrect", Year.of(2019), fromDate);

        // 3. Convert from a java.time.Year – the same instance (or equal value) should be returned.
        Year originalYear = Year.of(2025);
        Year fromYear = LocalDateTimeConversions.toYear(originalYear, null);
        assertEquals("Year passed through unchanged is incorrect", originalYear, fromYear);

        // 4. Convert from a numeric type (Integer) – the integer value should be interpreted as a year.
        Integer numericYear = 2022;
        Year fromNumber = LocalDateTimeConversions.toYear(numericYear, null);
        assertEquals("Year extracted from Integer is incorrect", Year.of(2022), fromNumber);

        // 5. Convert from a String that represents a year – the string should be parsed.
        String yearString = "1999";
        Year fromString = LocalDateTimeConversions.toYear(yearString, null);
        assertEquals("Year parsed from String is incorrect", Year.of(1999), fromString);
    }
}
