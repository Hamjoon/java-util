package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Date;
import java.time.*;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class Converter_convertToDate_16_SDTest {

    @Test
    public void testConvertToDate() {
        // null input should return null
        assertNull(Converter.convertToDate(null));

        // java.util.Date – should return a Date with the same epoch millisecond value
        java.util.Date now = new java.util.Date();
        assertEquals(now.getTime(), Converter.convertToDate(now).getTime());

        // java.sql.Date – should be converted to a java.util.Date with the same time
        Date sqlDate = new Date(1622505600000L); // 2021‑06‑01T00:00:00Z
        java.util.Date fromSql = Converter.convertToDate(sqlDate);
        assertEquals(sqlDate.getTime(), fromSql.getTime());

        // java.time.LocalDate – start of day in the default time‑zone
        LocalDate localDate = LocalDate.of(2022, 3, 15);
        java.util.Date fromLocalDate = Converter.convertToDate(localDate);
        ZonedDateTime zdtLocal = localDate.atStartOfDay(ZoneId.systemDefault());
        assertEquals(zdtLocal.toInstant().toEpochMilli(), fromLocalDate.getTime());

        // java.time.LocalDateTime – interpreted in the default time‑zone
        LocalDateTime localDateTime = LocalDateTime.of(2022, 3, 15, 12, 30, 45);
        java.util.Date fromLocalDateTime = Converter.convertToDate(localDateTime);
        ZonedDateTime zdtLdt = localDateTime.atZone(ZoneId.systemDefault());
        assertEquals(zdtLdt.toInstant().toEpochMilli(), fromLocalDateTime.getTime());

        // java.time.Instant – direct mapping
        Instant instant = Instant.now();
        java.util.Date fromInstant = Converter.convertToDate(instant);
        assertEquals(instant.toEpochMilli(), fromInstant.getTime());

        // ISO‑8601 String – should be parsed correctly
        String isoString = "2023-04-05T14:20:00Z";
        java.util.Date fromString = Converter.convertToDate(isoString);
        Instant parsedInstant = Instant.parse(isoString);
        assertEquals(parsedInstant.toEpochMilli(), fromString.getTime());

        // Long representing epoch milliseconds
        Long epochMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        java.util.Date fromLong = Converter.convertToDate(epochMillis);
        assertEquals(epochMillis.longValue(), fromLong.getTime());

        // Calendar instance – should be converted to the same instant
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.clear();
        calendar.set(2020, Calendar.DECEMBER, 31, 23, 59, 59);
        java.util.Date fromCalendar = Converter.convertToDate(calendar);
        assertEquals(calendar.getTimeInMillis(), fromCalendar.getTime());
    }
}
