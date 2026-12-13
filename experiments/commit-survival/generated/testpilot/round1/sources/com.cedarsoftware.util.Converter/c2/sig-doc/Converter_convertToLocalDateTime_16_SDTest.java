package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.sql.Timestamp;

import static org.junit.Assert.*;

public class Converter_convertToLocalDateTime_16_SDTest {

    @Test
    public void testConvertToLocalDateTime() {
        // 1. Null input should return null
        assertNull("Null input must return null", Converter.convertToLocalDateTime(null));

        // 2. Input already a LocalDateTime should be returned unchanged (same instance)
        LocalDateTime now = LocalDateTime.now();
        assertSame("Already a LocalDateTime should be returned unchanged", now,
                Converter.convertToLocalDateTime(now));

        // 3. java.util.Date conversion
        Date date = new Date(1_600_000_000_000L); // 2020‑09‑13T12:26:40Z
        LocalDateTime expectedFromDate = Instant.ofEpochMilli(date.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        assertEquals("Date should be converted to correct LocalDateTime",
                expectedFromDate, Converter.convertToLocalDateTime(date));

        // 4. java.sql.Timestamp conversion
        Timestamp ts = new Timestamp(1_600_000_000_123L); // includes nanos
        LocalDateTime expectedFromTimestamp = ts.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        assertEquals("Timestamp should be converted to correct LocalDateTime",
                expectedFromTimestamp, Converter.convertToLocalDateTime(ts));

        // 5. String conversion (ISO‑8601 format)
        String isoString = "2023-08-15T12:34:56";
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
        assertEquals("ISO‑8601 String should be parsed to LocalDateTime",
                expectedFromString, Converter.convertToLocalDateTime(isoString));

        // 6. Long (epoch milliseconds) conversion
        Long epochMillis = 1_650_000_000_000L; // 2022‑04‑14T02:40:00Z
        LocalDateTime expectedFromLong = Instant.ofEpochMilli(epochMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        assertEquals("Long epoch millis should be converted to LocalDateTime",
                expectedFromLong, Converter.convertToLocalDateTime(epochMillis));
    }
}
