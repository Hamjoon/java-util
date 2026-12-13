package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import java.math.BigDecimal;
import java.time.Duration;
import static org.junit.Assert.*;

public class BigDecimalConversions_toDuration_3_SBTest {

    @Test
    public void testToDuration() {
        // Integer seconds – no fractional part
        BigDecimal intSeconds = new BigDecimal("123");
        Duration dInt = BigDecimalConversions.toDuration(intSeconds, null);
        assertEquals(Duration.ofSeconds(123), dInt);

        // Positive fractional seconds
        BigDecimal posFraction = new BigDecimal("12.3456789");
        Duration dPos = BigDecimalConversions.toDuration(posFraction, null);
        // 12 seconds + 0.3456789 seconds = 345_678_900 nanoseconds
        assertEquals(Duration.ofSeconds(12, 345_678_900), dPos);

        // Negative fractional seconds – verifies normalization
        BigDecimal negFraction = new BigDecimal("-5.5");
        Duration dNeg = BigDecimalConversions.toDuration(negFraction, null);
        // Duration.ofSeconds(-5, -500_000_000) normalises to -6 seconds + 500_000_000 nanos
        assertEquals(Duration.ofSeconds(-6, 500_000_000), dNeg);

        // Passing a non‑BigDecimal should result in a ClassCastException
        try {
            BigDecimalConversions.toDuration("not a BigDecimal", null);
            fail("Expected ClassCastException when input is not a BigDecimal");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
