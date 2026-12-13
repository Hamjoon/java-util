package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Duration;
import static org.junit.Assert.*;

public class DurationConversions_toDouble_5_SBTest {

    @Test
    public void testToDouble() {
        // Create a mock Converter – the implementation of toDouble does not use it,
        // but the method signature requires a non‑null argument.
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // 1. Simple whole‑second duration
        Duration d1 = Duration.ofSeconds(10);
        double result1 = DurationConversions.toDouble(d1, mockConverter);
        assertEquals(10.0, result1, 0.0);

        // 2. Duration with both seconds and nanos (fractional part)
        Duration d2 = Duration.ofSeconds(5, 500_000_000); // 5.5 seconds
        double result2 = DurationConversions.toDouble(d2, mockConverter);
        assertEquals(5.5, result2, 1e-12);

        // 3. Pure nanosecond duration (sub‑second value)
        Duration d3 = Duration.ofNanos(1); // 1 nanosecond = 1e‑9 seconds
        double result3 = DurationConversions.toDouble(d3, mockConverter);
        assertEquals(1e-9, result3, 1e-15);

        // 4. Large duration to ensure no overflow/precision loss
        Duration d4 = Duration.ofSeconds(Long.MAX_VALUE / 1_000_000_000L, 0);
        double result4 = DurationConversions.toDouble(d4, mockConverter);
        double expected4 = (double) d4.getSeconds(); // nanos are zero
        assertEquals(expected4, result4, 0.0);

        // 5. Negative duration with fractional part
        // Duration.ofSeconds(-3).plusNanos(500_000_000) == -2.5 seconds
        Duration d5 = Duration.ofSeconds(-3).plusNanos(500_000_000);
        double result5 = DurationConversions.toDouble(d5, mockConverter);
        assertEquals(-2.5, result5, 1e-12);
    }
}
