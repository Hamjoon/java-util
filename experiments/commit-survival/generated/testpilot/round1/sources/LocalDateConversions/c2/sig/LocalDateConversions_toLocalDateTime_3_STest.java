package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link LocalDateConversions#toLocalDateTime(Object, Converter)}.
 */
public class LocalDateConversions_toLocalDateTime_3_STest {

    @Test
    public void testToLocalDateTime() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // 1. Direct LocalDateTime – should be returned unchanged
            LocalDateTime expected = LocalDateTime.of(2022, 5, 10, 12, 30, 45);
            assertEquals("LocalDateTime should be returned as‑is",
                    expected,
                    LocalDateConversions.toLocalDateTime(expected, null));

            // 2. java.sql.Timestamp – should be converted to the same LocalDateTime
            Timestamp ts = Timestamp.valueOf("2022-05-10 12:30:45");
            assertEquals("Timestamp should convert to matching LocalDateTime",
                    expected,
                    LocalDateConversions.toLocalDateTime(ts, null));

            // 3. java.util.Date – conversion is based on the instant in UTC
            Date date = Date.from(Instant.parse("2022-05-10T12:30:45Z"));
            assertEquals("Date should convert to matching LocalDateTime (UTC)",
                    expected,
                    LocalDateConversions.toLocalDateTime(date, null));

            // 4. ISO‑8601 String – should be parsed to the same LocalDateTime
            String isoString = "2022-05-10T12:30:45";
            assertEquals("ISO‑8601 String should parse to matching LocalDateTime",
                    expected,
                    LocalDateConversions.toLocalDateTime(isoString, null));
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(originalZone);
        }
    }
}
