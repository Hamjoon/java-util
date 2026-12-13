package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.time.*;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToDate_14_SBTest {

    @Test
    public void testConvertToDate() {
        // 1. null input should return null
        assertNull("null input must return null", Converter.convertToDate(null));

        // 2. java.util.Date should be returned unchanged (or with same epoch millis)
        Date now = new Date();
        Date resultFromDate = Converter.convertToDate(now);
        assertNotNull("conversion of java.util.Date must not be null", resultFromDate);
        assertEquals("epoch millis must be equal for java.util.Date input", now.getTime(), resultFromDate.getTime());

        // 3. java.sql.Date (subclass of java.util.Date) – same epoch millis
        java.sql.Date sqlDate = new java.sql.Date(1609459200000L); // 2021‑01‑01T00:00:00Z
        Date resultFromSqlDate = Converter.convertToDate(sqlDate);
        assertNotNull(resultFromSqlDate);
        assertEquals(sqlDate.getTime(), resultFromSqlDate.getTime());

        // 4. Long (epoch milliseconds) → Date
        Long epochMillis = 1622505600000L; // 2021‑06‑01T00:00:00Z
        Date resultFromLong = Converter.convertToDate(epochMillis);
        assertNotNull(resultFromLong);
        assertEquals(epochMillis.longValue(), resultFromLong.getTime());

        // 5. java.time.Instant → Date
        Instant instant = Instant.parse("2022-03-15T12:34:56Z");
        Date resultFromInstant = Converter.convertToDate(instant);
        assertNotNull(resultFromInstant);
        assertEquals(instant.toEpochMilli(), resultFromInstant.getTime());

        // 6. java.time.LocalDate → Date (start of day in system default zone)
        LocalDate localDate = LocalDate.of(2020, 2, 29);
        ZonedDateTime zdtFromLocalDate = localDate.atStartOfDay(ZoneId.systemDefault());
        Date expectedFromLocalDate = Date.from(zdtFromLocalDate.toInstant());
        Date resultFromLocalDate = Converter.convertToDate(localDate);
        assertNotNull(resultFromLocalDate);
        assertEquals(expectedFromLocalDate.getTime(), resultFromLocalDate.getTime());

        // 7. java.time.LocalDateTime → Date (system default zone)
        LocalDateTime localDateTime = LocalDateTime.of(2019, 12, 31, 23, 59, 59);
        ZonedDateTime zdtFromLocalDateTime = localDateTime.atZone(ZoneId.systemDefault());
        Date expectedFromLocalDateTime = Date.from(zdtFromLocalDateTime.toInstant());
        Date resultFromLocalDateTime = Converter.convertToDate(localDateTime);
        assertNotNull(resultFromLocalDateTime);
        assertEquals(expectedFromLocalDateTime.getTime(), resultFromLocalDateTime.getTime());

        // 8. ISO‑8601 String → Date
        String isoString = "2021-07-04T15:30:00Z";
        Instant instantFromString = Instant.parse(isoString);
        Date expectedFromString = Date.from(instantFromString);
        Date resultFromString = Converter.convertToDate(isoString);
        assertNotNull(resultFromString);
        assertEquals(expectedFromString.getTime(), resultFromString.getTime());

        // 9. Simple date string (yyyy‑MM‑dd) → Date (interpreted as start of day in system default zone)
        String simpleDate = "2021-08-15";
        LocalDate parsedSimple = LocalDate.parse(simpleDate);
        Date expectedFromSimple = Date.from(parsedSimple.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date resultFromSimple = Converter.convertToDate(simpleDate);
        assertNotNull(resultFromSimple);
        assertEquals(expectedFromSimple.getTime(), resultFromSimple.getTime());
    }
}
