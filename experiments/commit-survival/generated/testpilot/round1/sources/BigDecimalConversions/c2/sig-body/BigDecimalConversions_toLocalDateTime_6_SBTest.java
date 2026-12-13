package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.TimeZone;

public class BigDecimalConversions_toLocalDateTime_6_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Force a deterministic zone for the test
        TimeZone originalZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            ZoneId utc = ZoneId.of("UTC");

            // BigDecimal representing epoch seconds with fractional part (nanoseconds)
            // 2021‑06‑01T12:34:56.789Z  => epoch seconds = 1622552096, nanos = 789_000_000
            BigDecimal epochDecimal = new BigDecimal("1622552096.789");

            // Expected LocalDateTime in UTC
            Instant instant = Instant.ofEpochSecond(1622552096L, 789_000_000L);
            LocalDateTime expected = LocalDateTime.ofInstant(instant, utc);

            // Call the method under test
            LocalDateTime actual = BigDecimalConversions.toLocalDateTime(epochDecimal, null);

            // Verify the conversion result
            assertEquals("Converted LocalDateTime does not match expected value", expected, actual);
        } finally {
            // Restore original default zone
            TimeZone.setDefault(originalZone);
        }
    }
}
