package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;

public class Converter_convertToLocalDateTime_16_SBDTest {

    @Test
    public void testConvertToLocalDateTime() {
        // 1. Null input should return null
        assertNull("Null input must return null", Converter.convertToLocalDateTime(null));

        // 2. Passing a LocalDateTime should return an equal instance
        LocalDateTime now = LocalDateTime.now().withNano(0); // truncate nanos for stable comparison
        assertEquals("LocalDateTime input should be returned unchanged",
                now, Converter.convertToLocalDateTime(now));

        // 3. Passing a LocalDate should be converted to start of day LocalDateTime
        LocalDate localDate = LocalDate.of(2023, 5, 20);
        LocalDateTime expectedFromLocalDate = localDate.atStartOfDay();
        assertEquals("LocalDate should convert to start‑of‑day LocalDateTime",
                expectedFromLocalDate, Converter.convertToLocalDateTime(localDate));

        // 4. Passing an ISO‑8601 String should be parsed to LocalDateTime
        String isoString = "2023-05-20T15:30:45";
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
        assertEquals("ISO‑8601 String should parse to LocalDateTime",
                expectedFromString, Converter.convertToLocalDateTime(isoString));

        // 5. Passing a java.util.Date should be converted using the system default zone
        Date utilDate = Date.from(Instant.parse("2023-05-20T15:30:45Z"));
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(utilDate.toInstant(), ZoneId.systemDefault());
        assertEquals("java.util.Date should convert to LocalDateTime using system default zone",
                expectedFromDate, Converter.convertToLocalDateTime(utilDate));
    }
}
