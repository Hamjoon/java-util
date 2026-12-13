package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToDate_14_SBTest {

    @Test
    public void testConvertToDate() {
        // null input should return null
        assertNull(Converter.convertToDate(null));

        // a known epoch millisecond value (2021‑01‑01T00:00:00Z)
        final long epochMillis = 1609459200000L;
        final Date expectedDate = new Date(epochMillis);

        // direct java.util.Date – should be returned unchanged (equal by value)
        Date fromUtilDate = new Date(epochMillis);
        assertEquals(expectedDate, Converter.convertToDate(fromUtilDate));

        // java.sql.Date – should be converted to java.util.Date with same instant
        java.sql.Date fromSqlDate = new java.sql.Date(epochMillis);
        assertEquals(expectedDate, Converter.convertToDate(fromSqlDate));

        // Long (timestamp) – should be interpreted as epoch milliseconds
        Long fromLong = epochMillis;
        assertEquals(expectedDate, Converter.convertToDate(fromLong));

        // java.time.Instant – should be converted to the same instant
        Instant fromInstant = Instant.ofEpochMilli(epochMillis);
        assertEquals(expectedDate, Converter.convertToDate(fromInstant));

        // ISO‑8601 string – should be parsed to the same instant
        String fromString = "2021-01-01T00:00:00Z";
        assertEquals(expectedDate, Converter.convertToDate(fromString));

        // java.time.LocalDateTime – conversion uses the system default zone
        LocalDateTime fromLdt = LocalDateTime.of(2021, 1, 1, 0, 0);
        Date expectedFromLdt = Date.from(fromLdt.atZone(ZoneId.systemDefault()).toInstant());
        assertEquals(expectedFromLdt, Converter.convertToDate(fromLdt));
    }
}
