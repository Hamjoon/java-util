package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.sql.Timestamp;
import java.util.Date;

public class Converter_convertToLocalDateTime_17_STest {

    @Test
    public void testConvertToLocalDateTime() {
        // 1. Direct LocalDateTime instance – should be returned unchanged
        LocalDateTime now = LocalDateTime.now().withNano(0); // truncate nanos for deterministic compare
        assertEquals("Conversion of LocalDateTime should return the same instance",
                     now, Converter.convertToLocalDateTime(now));

        // 2. java.sql.Timestamp – should be converted to its LocalDateTime representation
        Timestamp ts = Timestamp.valueOf("2023-08-15 12:34:56.0");
        LocalDateTime expectedFromTimestamp = ts.toLocalDateTime();
        assertEquals("Conversion of Timestamp should match its LocalDateTime value",
                     expectedFromTimestamp, Converter.convertToLocalDateTime(ts));

        // 3. java.util.Date – should be converted using the system default zone
        Date date = new Date(0L); // epoch start
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.systemDefault());
        assertEquals("Conversion of Date should match epoch LocalDateTime in system default zone",
                     expectedFromDate, Converter.convertToLocalDateTime(date));

        // 4. ISO‑8601 String – should be parsed into a LocalDateTime
        String isoString = "2023-08-15T12:34:56";
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
        assertEquals("Conversion of ISO‑8601 String should produce the correct LocalDateTime",
                     expectedFromString, Converter.convertToLocalDateTime(isoString));
    }
}
