package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToLocalDateTime_18_SDTest {

    @Test
    public void testConvertToLocalDateTime() {
        // 1. null input should return null
        assertNull("null input must return null", Converter.convertToLocalDateTime(null));

        // 2. Input already a LocalDateTime should be returned unchanged (same instance)
        LocalDateTime now = LocalDateTime.now();
        assertSame("LocalDateTime input should be returned unchanged", now,
                Converter.convertToLocalDateTime(now));

        // 3. java.util.Date conversion
        Date date = new Date(1_600_000_000_000L); // 2020-09-13T12:26:40Z
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        assertEquals("Date should be converted to correct LocalDateTime",
                expectedFromDate, Converter.convertToLocalDateTime(date));

        // 4. java.sql.Timestamp conversion
        Timestamp ts = new Timestamp(1_600_000_000_000L); // same instant as above
        LocalDateTime expectedFromTimestamp = LocalDateTime.ofInstant(ts.toInstant(), ZoneId.systemDefault());
        assertEquals("Timestamp should be converted to correct LocalDateTime",
                expectedFromTimestamp, Converter.convertToLocalDateTime(ts));

        // 5. ISO‑8601 String conversion
        String isoString = "2022-03-15T10:15:30";
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
        assertEquals("ISO‑8601 String should be parsed to correct LocalDateTime",
                expectedFromString, Converter.convertToLocalDateTime(isoString));
    }
}
