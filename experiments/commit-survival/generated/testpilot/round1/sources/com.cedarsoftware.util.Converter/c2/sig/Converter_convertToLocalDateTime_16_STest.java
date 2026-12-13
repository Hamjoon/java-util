package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.sql.Timestamp;

public class Converter_convertToLocalDateTime_16_STest {

    @Test
    public void testConvertToLocalDateTime() {
        // 1. Already a LocalDateTime – should be equal to the original value
        LocalDateTime now = LocalDateTime.now();
        assertEquals(now, Converter.convertToLocalDateTime(now));

        // 2. java.util.Date – converted via the system default zone
        Date epochDate = new Date(0L); // 1970‑01‑01T00:00:00Z
        LocalDateTime expectedFromDate = Instant.ofEpochMilli(0L)
                                                .atZone(ZoneId.systemDefault())
                                                .toLocalDateTime();
        assertEquals(expectedFromDate, Converter.convertToLocalDateTime(epochDate));

        // 3. java.sql.Timestamp – should map directly to its LocalDateTime representation
        Timestamp ts = Timestamp.valueOf("2023-01-02 03:04:05.123456789");
        LocalDateTime expectedFromTimestamp = ts.toLocalDateTime();
        assertEquals(expectedFromTimestamp, Converter.convertToLocalDateTime(ts));

        // 4. ISO‑8601 String – parsed as a LocalDateTime
        String isoString = "2023-08-15T12:34:56";
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
        assertEquals(expectedFromString, Converter.convertToLocalDateTime(isoString));

        // 5. Null input – should return null
        assertNull(Converter.convertToLocalDateTime(null));
    }
}
