package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;

public class BigDecimalConversions_toLocalDateTime_6_STest {

    @Test
    public void testToLocalDateTime() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 1622505600000 ms = 2021‑06‑01T00:00:00Z
            BigDecimal bd = new BigDecimal("1622505600000");
            LocalDateTime actual = BigDecimalConversions.toLocalDateTime(bd, null);
            LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(1622505600000L), ZoneOffset.UTC);
            assertEquals("BigDecimal should be converted to the correct LocalDateTime", expected, actual);

            // Null source should yield null result
            assertNull("Null input must return null", BigDecimalConversions.toLocalDateTime(null, null));
        } finally {
            // Restore original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
