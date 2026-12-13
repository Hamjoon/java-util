package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToLocalDateTime_17_SDTest {

    @Test
    public void testConvertToLocalDateTime() {
        // 1. null input should return null
        assertNull("Null input must return null", Converter.convertToLocalDateTime(null));

        // 2. Input already a LocalDateTime should be returned unchanged (ignoring nanos for consistency)
        LocalDateTime now = LocalDateTime.now().withNano(0);
        assertEquals("LocalDateTime input should be returned unchanged",
                now, Converter.convertToLocalDateTime(now));

        // 3. java.util.Date conversion (Date has millisecond precision, so truncate nanos)
        Date date = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault()).withNano(0);
        assertEquals("Date should be converted to equivalent LocalDateTime",
                expectedFromDate, Converter.convertToLocalDateTime(date));

        // 4. java.sql.Timestamp conversion (preserves nanos)
        Timestamp timestamp = Timestamp.valueOf(now);
        assertEquals("Timestamp should be converted to equivalent LocalDateTime",
                now, Converter.convertToLocalDateTime(timestamp));

        // 5. ISO‑8601 String conversion
        String isoString = now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        assertEquals("ISO‑8601 String should be parsed to equivalent LocalDateTime",
                now, Converter.convertToLocalDateTime(isoString));

        // 6. Long representing epoch milliseconds conversion
        long epochMilli = date.getTime();
        LocalDateTime expectedFromEpoch = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.systemDefault()).withNano(0);
        assertEquals("Long epoch milliseconds should be converted to equivalent LocalDateTime",
                expectedFromEpoch, Converter.convertToLocalDateTime(epochMilli));
    }
}
