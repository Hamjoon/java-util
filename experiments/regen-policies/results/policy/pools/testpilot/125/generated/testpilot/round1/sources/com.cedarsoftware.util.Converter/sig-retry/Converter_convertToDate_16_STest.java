package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.sql.Date;               // java.sql.Date import
import java.time.*;

public class Converter_convertToDate_16_STest {

    @Test
    public void testConvertToDate() {
        // null input should return null
        assertNull(Converter.convertToDate(null));

        // java.util.Date should be returned unchanged (equal time)
        Date now = new Date();
        Date fromUtilDate = Converter.convertToDate(now);
        assertNotNull(fromUtilDate);
        assertEquals(now.getTime(), fromUtilDate.getTime());

        // java.sql.Date should be converted to java.util.Date with same epoch millis
        java.sql.Date sqlDate = new java.sql.Date(now.getTime());
        Date fromSqlDate = Converter.convertToDate(sqlDate);
        assertNotNull(fromSqlDate);
        assertEquals(sqlDate.getTime(), fromSqlDate.getTime());

        // java.time.Instant should be converted to Date with identical instant
        Instant instant = Instant.ofEpochMilli(123456789L);
        Date fromInstant = Converter.convertToDate(instant);
        assertNotNull(fromInstant);
        assertEquals(Date.from(instant), fromInstant);

        // Long (epoch milliseconds) should be converted to Date
        Long epochMillis = 987654321L;
        Date fromLong = Converter.convertToDate(epochMillis);
        assertNotNull(fromLong);
        assertEquals(new Date(epochMillis), fromLong);

        // ISO‑8601 String should be parsed to the correct instant
        String isoString = "2023-01-02T03:04:05Z";
        Date fromString = Converter.convertToDate(isoString);
        assertNotNull(fromString);
        assertEquals(Date.from(Instant.parse(isoString)), fromString);

        // java.time.LocalDate should be interpreted as start‑of‑day in the system default zone
        LocalDate localDate = LocalDate.of(2023, 5, 10);
        Date fromLocalDate = Converter.convertToDate(localDate);
        assertNotNull(fromLocalDate);
        ZonedDateTime zdtFromLocalDate = localDate.atStartOfDay(ZoneId.systemDefault());
        assertEquals(Date.from(zdtFromLocalDate.toInstant()), fromLocalDate);

        // java.time.LocalDateTime should be interpreted in the system default zone
        LocalDateTime localDateTime = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        Date fromLocalDateTime = Converter.convertToDate(localDateTime);
        assertNotNull(fromLocalDateTime);
        ZonedDateTime zdtFromLocalDateTime = localDateTime.atZone(ZoneId.systemDefault());
        assertEquals(Date.from(zdtFromLocalDateTime.toInstant()), fromLocalDateTime);
    }
}
