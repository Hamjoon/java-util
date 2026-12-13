package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;
import java.sql.Timestamp;

public class Converter_convertToLocalDateTime_17_SBTest {

    @Test
    public void testConvertToLocalDateTime() {
        // 1. Direct LocalDateTime instance should be returned unchanged
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        assertEquals(ldt, Converter.convertToLocalDateTime(ldt));

        // 2. java.util.Date (millisecond precision) should be converted correctly
        Date date = Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
        LocalDateTime fromDate = Converter.convertToLocalDateTime(date);
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        assertEquals(expectedFromDate, fromDate);

        // 3. java.sql.Timestamp (nanosecond precision) should be converted correctly
        Timestamp timestamp = Timestamp.valueOf(ldt);
        assertEquals(ldt, Converter.convertToLocalDateTime(timestamp));

        // 4. ISO‑8601 String should be parsed into a LocalDateTime
        String isoString = "2023-05-10T15:30:45";
        assertEquals(ldt, Converter.convertToLocalDateTime(isoString));

        // 5. Null input should return null
        assertNull(Converter.convertToLocalDateTime(null));
    }
}
