package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToLocalDateTime_16_SDTest {

    @Test
    public void testConvertToLocalDateTime() {
        // null input should return null
        assertNull(Converter.convertToLocalDateTime(null));

        // Direct LocalDateTime should be returned unchanged (or equal)
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000);
        assertEquals(ldt, Converter.convertToLocalDateTime(ldt));

        // java.sql.Timestamp conversion
        Timestamp ts = Timestamp.valueOf(ldt);
        LocalDateTime fromTimestamp = Converter.convertToLocalDateTime(ts);
        assertEquals(ldt, fromTimestamp);

        // String in ISO‑8601 format conversion
        String iso = "2023-05-10T15:30:45.123";
        LocalDateTime fromString = Converter.convertToLocalDateTime(iso);
        assertEquals(LocalDateTime.parse(iso), fromString);

        // java.util.Date conversion (millisecond precision)
        Date date = Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
        LocalDateTime fromDate = Converter.convertToLocalDateTime(date);
        LocalDateTime expectedFromDate = ldt.truncatedTo(ChronoUnit.MILLIS);
        assertEquals(expectedFromDate, fromDate);
    }
}
