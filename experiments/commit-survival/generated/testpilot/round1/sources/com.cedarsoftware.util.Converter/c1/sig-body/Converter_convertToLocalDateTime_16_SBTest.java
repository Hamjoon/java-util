package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.assertEquals;

public class Converter_convertToLocalDateTime_16_SBTest {

    @Test
    public void testConvertToLocalDateTime() {
        // Expected LocalDateTime instance
        LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45);

        // 1. Direct LocalDateTime input – should return the same instance (or an equal one)
        assertEquals(expected, Converter.convertToLocalDateTime(expected));

        // 2. java.sql.Timestamp input – should be converted to the same LocalDateTime
        Timestamp timestamp = Timestamp.valueOf("2023-05-10 15:30:45");
        assertEquals(expected, Converter.convertToLocalDateTime(timestamp));

        // 3. java.util.Date input – conversion uses the system default time‑zone,
        //    so we create the Date from the expected LocalDateTime using that zone.
        Date date = Date.from(expected.atZone(ZoneId.systemDefault()).toInstant());
        assertEquals(expected, Converter.convertToLocalDateTime(date));

        // 4. ISO‑8601 String input – should be parsed into the same LocalDateTime
        String isoString = "2023-05-10T15:30:45";
        assertEquals(expected, Converter.convertToLocalDateTime(isoString));
    }
}
