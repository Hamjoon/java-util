package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToDate_14_STest {

    @Test
    public void testConvertToDate() throws ParseException {
        // 1. Null input should return null
        assertNull(Converter.convertToDate(null));

        // 2. Input already a java.util.Date should be returned with the same instant
        // (Converter may return a new Date instance with the same time)
        Date now = new Date();
        Date nowConverted = Converter.convertToDate(now);
        assertNotNull(nowConverted);
        assertEquals(now, nowConverted); // compare by value, not by reference

        // 3. java.sql.Timestamp should be converted to a Date with the same epoch millis
        Timestamp ts = new Timestamp(1_600_000_000_000L); // 2020-09-13T12:26:40Z
        Date tsConverted = Converter.convertToDate(ts);
        assertNotNull(tsConverted);
        assertEquals(ts.getTime(), tsConverted.getTime());

        // 4. Long (epoch milliseconds) should be converted correctly
        Long epochMillis = 1_609_459_200_000L; // 2020-12-01T00:00:00Z
        Date longConverted = Converter.convertToDate(epochMillis);
        assertNotNull(longConverted);
        assertEquals(epochMillis.longValue(), longConverted.getTime());

        // 5. String in ISO‑8601 format should be parsed to the correct Date (UTC)
        String isoString = "2021-03-15T10:20:30Z";
        Date stringConverted = Converter.convertToDate(isoString);
        assertNotNull(stringConverted);
        SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssX");
        isoFormat.setLenient(false);
        Date expectedFromString = isoFormat.parse(isoString);
        assertEquals(expectedFromString.getTime(), stringConverted.getTime());

        // 6. java.time.LocalDate should become a Date at start of day in the system default zone
        LocalDate localDate = LocalDate.of(2021, 4, 5);
        Date localDateConverted = Converter.convertToDate(localDate);
        assertNotNull(localDateConverted);
        ZonedDateTime zdtFromLocalDate = localDate.atStartOfDay(ZoneId.systemDefault());
        assertEquals(zdtFromLocalDate.toInstant().toEpochMilli(), localDateConverted.getTime());

        // 7. java.time.LocalDateTime should become a Date using the system default zone
        LocalDateTime localDateTime = LocalDateTime.of(2021, 4, 5, 14, 30, 15);
        Date localDateTimeConverted = Converter.convertToDate(localDateTime);
        assertNotNull(localDateTimeConverted);
        ZonedDateTime zdtFromLocalDateTime = localDateTime.atZone(ZoneId.systemDefault());
        assertEquals(zdtFromLocalDateTime.toInstant().toEpochMilli(), localDateTimeConverted.getTime());

        // 8. java.time.Instant should be converted directly to a Date
        Instant instant = Instant.parse("2022-07-01T12:00:00Z");
        Date instantConverted = Converter.convertToDate(instant);
        assertNotNull(instantConverted);
        assertEquals(instant.toEpochMilli(), instantConverted.getTime());
    }
}
