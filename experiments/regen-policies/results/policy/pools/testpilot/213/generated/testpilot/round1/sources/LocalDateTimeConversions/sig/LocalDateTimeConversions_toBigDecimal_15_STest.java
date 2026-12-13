package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.TimeZone;

public class LocalDateTimeConversions_toBigDecimal_15_STest {

    @Test
    public void testToBigDecimal() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 1970‑01‑01T00:00:01.123456789 corresponds to 1.123456789 seconds since the epoch
            LocalDateTime ldt = LocalDateTime.of(1970, 1, 1, 0, 0, 1, 123_456_789);
            BigDecimal result = LocalDateTimeConversions.toBigDecimal(ldt, null);

            BigDecimal expected = new BigDecimal("1.123456789");
            assertEquals("Conversion of LocalDateTime to BigDecimal should yield epoch seconds with nanosecond precision",
                         expected, result);

            // Null input should produce null output
            assertNull("Null source should return null", LocalDateTimeConversions.toBigDecimal(null, null));
        } finally {
            // Restore original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
