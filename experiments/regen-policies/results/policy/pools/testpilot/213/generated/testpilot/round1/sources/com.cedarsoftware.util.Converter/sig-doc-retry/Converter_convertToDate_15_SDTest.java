package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.time.*;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToDate_15_SDTest {

    @Test
    public void testConvertToDate() {
        // null input
        assertNull("null should return null", Converter.convertToDate(null));

        // Date instance (should be returned unchanged)
        Date now = new Date();
        assertEquals("Date instance should be returned unchanged", now, Converter.convertToDate(now));

        // java.sql.Date (Converter treats it as a date‑only value, i.e. midnight in the system default zone)
        java.sql.Date sqlDate = new java.sql.Date(now.getTime());
        Date expectedFromSqlDate = Date.from(
                sqlDate.toLocalDate().atStartOfDay(ZoneId.systemDefault()).toInstant());
        assertEquals("java.sql.Date should be converted to java.util.Date at start of day in the system default zone",
                expectedFromSqlDate, Converter.convertToDate(sqlDate));

        // Long epoch milliseconds
        Long epoch = now.getTime();
        assertEquals("Long epoch milliseconds should be converted to Date",
                new Date(epoch), Converter.convertToDate(epoch));

        // String in ISO‑8601 format (UTC)
        String isoString = "2023-01-02T03:04:05Z";
        Date expectedFromString = Date.from(Instant.parse(isoString));
        assertEquals("ISO‑8601 string should be parsed to the correct Date",
                expectedFromString, Converter.convertToDate(isoString));

        // LocalDate (interpreted at start of day in the system default zone)
        LocalDate localDate = LocalDate.of(2023, 1, 2);
        Date expectedFromLocalDate = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        assertEquals("LocalDate should be converted to Date at start of day",
                expectedFromLocalDate, Converter.convertToDate(localDate));

        // LocalDateTime (interpreted in the system default zone)
        LocalDateTime localDateTime = LocalDateTime.of(2023, 1, 2, 3, 4, 5);
        Date expectedFromLocalDateTime = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        assertEquals("LocalDateTime should be converted to Date using system default zone",
                expectedFromLocalDateTime, Converter.convertToDate(localDateTime));

        // Instant (direct conversion)
        Instant instant = Instant.now();
        Date expectedFromInstant = Date.from(instant);
        assertEquals("Instant should be converted directly to Date",
                expectedFromInstant, Converter.convertToDate(instant));
    }
}
