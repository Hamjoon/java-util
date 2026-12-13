package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.TimeZone;

/**
 * Fixed test for {@link BigDecimalConversions#toLocalDateTime(BigDecimal, Converter)}.
 * The original test passed {@code null} for the {@code Converter} argument, which caused a
 * {@code NullPointerException}.  This version creates a real {@code Converter} instance,
 * ensuring the method can access its options.
 */
public class BigDecimalConversions_toLocalDateTime_6_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone originalZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            ZoneId utc = ZoneId.of("UTC");

            // 2021‑06‑01T12:34:56.789Z  => epoch seconds = 1622552096, nanos = 789_000_000
            BigDecimal epochDecimal = new BigDecimal("1622552096.789");

            // Expected LocalDateTime in UTC
            Instant instant = Instant.ofEpochSecond(1622552096L, 789_000_000L);
            LocalDateTime expected = LocalDateTime.ofInstant(instant, utc);

            // Provide a non‑null Converter instance (default configuration is sufficient)
            Converter converter = new Converter();

            // Perform the conversion
            LocalDateTime actual = BigDecimalConversions.toLocalDateTime(epochDecimal, converter);

            // Verify the conversion result
            assertEquals("Converted LocalDateTime does not match expected value", expected, actual);
        } finally {
            // Restore the original default zone
            TimeZone.setDefault(originalZone);
        }
    }
}
