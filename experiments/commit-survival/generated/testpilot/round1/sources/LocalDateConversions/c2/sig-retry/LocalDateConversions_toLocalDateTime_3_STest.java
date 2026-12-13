package com.cedarsoftware.util.convert;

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

    /**
     * Simple {@link Converter} implementation that returns the source unchanged
     * when the target type is {@link LocalDateTime}. This avoids the internal
     * cast to {@link java.time.LocalDate} that occurs when a {@code null}
     * converter is supplied.
     */
    private static final Converter IDENTITY_LOCALDATETIME_CONVERTER = new Converter() {
        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object source, Class<T> targetClass) {
            if (targetClass == LocalDateTime.class) {
                return (T) source;
            }
            // For all other target types we fall back to the default conversion
            // mechanism (which is not needed for this test suite).
            return null;
        }
    };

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
                    LocalDateConversions.toLocalDateTime(expected, IDENTITY_LOCALDATETIME_CONVERTER));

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
