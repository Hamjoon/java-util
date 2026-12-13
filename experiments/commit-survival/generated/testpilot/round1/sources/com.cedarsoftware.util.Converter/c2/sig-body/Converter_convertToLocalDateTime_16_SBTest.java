package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToLocalDateTime_16_SBTest {

    @Test
    public void testConvertToLocalDateTime() {
        // 1. Convert from ISO‑8601 String
        String isoString = "2023-08-15T13:45:30";
        LocalDateTime expectedFromString = LocalDateTime.of(2023, 8, 15, 13, 45, 30);
        assertEquals(expectedFromString, Converter.convertToLocalDateTime(isoString));

        // 2. Convert from java.util.Date (uses system default zone)
        Instant instant = Instant.parse("2023-08-15T13:45:30Z");
        Date date = Date.from(instant);
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        assertEquals(expectedFromDate, Converter.convertToLocalDateTime(date));

        // 3. Pass a LocalDateTime instance – should be returned unchanged (same reference)
        LocalDateTime now = LocalDateTime.now();
        assertSame(now, Converter.convertToLocalDateTime(now));

        // 4. Null input should yield null
        assertNull(Converter.convertToLocalDateTime(null));
    }
}
