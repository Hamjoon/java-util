package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import java.math.BigDecimal;

public class BigDecimalConversions_toDuration_3_SBTest {

    @Test
    public void testToDuration() {
        // Whole seconds – no fractional part
        BigDecimal whole = new BigDecimal("10");
        Duration dWhole = BigDecimalConversions.toDuration(whole, null);
        assertEquals(Duration.ofSeconds(10), dWhole);

        // Fractional seconds with full nanosecond precision
        BigDecimal fractional = new BigDecimal("10.123456789");
        Duration dFractional = BigDecimalConversions.toDuration(fractional, null);
        assertEquals(Duration.ofSeconds(10, 123_456_789), dFractional);

        // Very small fraction (one nanosecond)
        BigDecimal oneNano = new BigDecimal("0.000000001");
        Duration dOneNano = BigDecimalConversions.toDuration(oneNano, null);
        assertEquals(Duration.ofNanos(1), dOneNano);

        // Negative value with fractional part
        BigDecimal negative = new BigDecimal("-5.5");
        Duration dNegative = BigDecimalConversions.toDuration(negative, null);
        // Duration.ofSeconds normalises the nanosecond part, so we build the expected value explicitly
        Duration expectedNegative = Duration.ofSeconds(-5).minusNanos(500_000_000);
        assertEquals(expectedNegative, dNegative);

        // Large value to ensure long conversion works correctly (within Long.MAX_VALUE)
        BigDecimal large = new BigDecimal("8000000000000000000.987654321");
        Duration dLarge = BigDecimalConversions.toDuration(large, null);
        Duration expectedLarge = Duration.ofSeconds(8_000_000_000_000_000_000L, 987_654_321);
        assertEquals(expectedLarge, dLarge);
    }
}
