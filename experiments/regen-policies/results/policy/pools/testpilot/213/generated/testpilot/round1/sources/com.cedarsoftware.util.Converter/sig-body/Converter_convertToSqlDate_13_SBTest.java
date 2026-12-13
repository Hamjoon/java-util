package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Date;
import java.util.Calendar;
import java.util.TimeZone;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link Converter#convertToSqlDate(Object)}.
 */
public class Converter_convertToSqlDate_13_SBTest {

    @Test
    public void testConvertToSqlDate() {
        // 1. Convert from java.util.Date
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        java.util.Date utilDate = cal.getTime();
        Date expectedSqlDate = new Date(utilDate.getTime());
        assertEquals("Conversion from java.util.Date failed", expectedSqlDate, Converter.convertToSqlDate(utilDate));

        // 2. Convert from java.time.LocalDate
        LocalDate localDate = LocalDate.of(2021, 5, 20);
        Date sqlFromLocalDate = Converter.convertToSqlDate(localDate);
        assertNotNull("Result should not be null for LocalDate", sqlFromLocalDate);
        assertEquals("Year mismatch for LocalDate conversion",
                localDate.getYear(), sqlFromLocalDate.toLocalDate().getYear());
        assertEquals("Month mismatch for LocalDate conversion",
                localDate.getMonthValue(), sqlFromLocalDate.toLocalDate().getMonthValue());
        assertEquals("Day mismatch for LocalDate conversion",
                localDate.getDayOfMonth(), sqlFromLocalDate.toLocalDate().getDayOfMonth());

        // 3. Convert from java.time.LocalDateTime (time part should be ignored)
        LocalDateTime localDateTime = LocalDateTime.of(2022, 8, 31, 13, 45, 30);
        Date sqlFromLocalDateTime = Converter.convertToSqlDate(localDateTime);
        assertNotNull("Result should not be null for LocalDateTime", sqlFromLocalDateTime);
        assertEquals("Year mismatch for LocalDateTime conversion",
                localDateTime.getYear(), sqlFromLocalDateTime.toLocalDate().getYear());
        assertEquals("Month mismatch for LocalDateTime conversion",
                localDateTime.getMonthValue(), sqlFromLocalDateTime.toLocalDate().getMonthValue());
        assertEquals("Day mismatch for LocalDateTime conversion",
                localDateTime.getDayOfMonth(), sqlFromLocalDateTime.toLocalDate().getDayOfMonth());

        // 4. Convert from String (ISO-8601 date)
        String isoDate = "2023-12-01";
        Date sqlFromString = Converter.convertToSqlDate(isoDate);
        assertNotNull("Result should not be null for String conversion", sqlFromString);
        assertEquals("String conversion produced wrong date",
                LocalDate.parse(isoDate), sqlFromString.toLocalDate());

        // 5. Convert from Long (epoch milliseconds)
        long epochMillis = 1672531200000L; // 2023-01-01T00:00:00Z
        Date sqlFromLong = Converter.convertToSqlDate(epochMillis);
        assertNotNull("Result should not be null for Long conversion", sqlFromLong);
        assertEquals("Long conversion produced wrong date",
                LocalDate.ofInstant(java.time.Instant.ofEpochMilli(epochMillis), ZoneId.of("UTC")),
                sqlFromLong.toLocalDate());

        // 6. Convert from null (should return null)
        assertNull("Conversion of null should return null", Converter.convertToSqlDate(null));
    }
}
