package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.sql.Timestamp;

/**
 * Tests for {@link Converter#convertToLocalDateTime(Object)}.
 */
public class Converter_convertToLocalDateTime_17_SBDTest {

    @Test
    public void testConvertToLocalDateTime() {
        // null input should return null
        assertNull(Converter.convertToLocalDateTime(null));

        // Input is already a LocalDateTime – should be returned unchanged
        LocalDateTime now = LocalDateTime.now().withNano(0); // truncate nanos for stable comparison
        assertEquals(now, Converter.convertToLocalDateTime(now));

        // java.util.Date conversion (uses system default zone)
        Date date = new Date(1633072800000L); // 2021-10-01T00:00:00Z
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        assertEquals(expectedFromDate, Converter.convertToLocalDateTime(date));

        // java.sql.Timestamp conversion (direct mapping to LocalDateTime)
        Timestamp ts = new Timestamp(1633072800000L);
        LocalDateTime expectedFromTimestamp = ts.toLocalDateTime();
        assertEquals(expectedFromTimestamp, Converter.convertToLocalDateTime(ts));

        // ISO‑8601 String conversion
        String isoString = "2022-03-15T12:34:56";
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
        assertEquals(expectedFromString, Converter.convertToLocalDateTime(isoString));
    }
}
