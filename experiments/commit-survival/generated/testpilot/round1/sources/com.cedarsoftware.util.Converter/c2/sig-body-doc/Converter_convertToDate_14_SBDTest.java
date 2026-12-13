package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToDate_14_SBDTest {

    @Test
    public void testConvertToDate() {
        // null input should return null
        assertNull(Converter.convertToDate(null));

        // java.util.Date should be returned unchanged (equal by time)
        Date now = new Date();
        assertEquals(now, Converter.convertToDate(now));

        // java.sql.Date (subclass of java.util.Date) should be converted correctly
        java.sql.Date sqlDate = new java.sql.Date(now.getTime());
        assertEquals(sqlDate, Converter.convertToDate(sqlDate));

        // Long (epoch milliseconds) should be converted to a Date with the same epoch
        Long epochMillis = now.getTime();
        Date fromLong = Converter.convertToDate(epochMillis);
        assertNotNull(fromLong);
        assertEquals(now.getTime(), fromLong.getTime());

        // java.time.Instant should be converted to a Date with the same instant
        Instant instant = Instant.now();
        Date fromInstant = Converter.convertToDate(instant);
        assertNotNull(fromInstant);
        assertEquals(Date.from(instant), fromInstant);

        // java.time.LocalDate should be converted to the start of the day in the system default zone
        LocalDate localDate = LocalDate.of(2023, 1, 1);
        Date expectedFromLocalDate = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date fromLocalDate = Converter.convertToDate(localDate);
        assertNotNull(fromLocalDate);
        assertEquals(expectedFromLocalDate.getTime(), fromLocalDate.getTime());

        // java.time.LocalDateTime should be converted using the system default zone
        LocalDateTime localDateTime = LocalDateTime.of(2023, 1, 1, 12, 34, 56);
        Date expectedFromLocalDateTime = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        Date fromLocalDateTime = Converter.convertToDate(localDateTime);
        assertNotNull(fromLocalDateTime);
        assertEquals(expectedFromLocalDateTime.getTime(), fromLocalDateTime.getTime());

        // ISO‑8601 string should be parsed correctly (UTC zone because of the trailing Z)
        String isoString = "2023-01-01T12:34:56Z";
        Date expectedFromString = Date.from(Instant.parse(isoString));
        Date fromString = Converter.convertToDate(isoString);
        assertNotNull(fromString);
        assertEquals(expectedFromString.getTime(), fromString.getTime());
    }
}
