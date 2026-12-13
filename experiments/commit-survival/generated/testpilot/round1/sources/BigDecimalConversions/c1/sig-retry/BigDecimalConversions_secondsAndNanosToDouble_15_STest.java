package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class BigDecimalConversions_secondsAndNanosToDouble_15_STest {

    @Test
    public void testSecondsAndNanosToDouble() {
        // 0 seconds, 0 nanos → 0.0
        double r0 = BigDecimalConversions.secondsAndNanosToDouble(0L, 0L).doubleValue();
        assertEquals(0.0, r0, 0.0);

        // 1 second, 0 nanos → 1.0
        double r1 = BigDecimalConversions.secondsAndNanosToDouble(1L, 0L).doubleValue();
        assertEquals(1.0, r1, 0.0);

        // 1 second, 500,000,000 nanos → 1.5
        double r2 = BigDecimalConversions.secondsAndNanosToDouble(1L, 500_000_000L).doubleValue();
        assertEquals(1.5, r2, 1e-12);

        // -2 seconds, 250,000,000 nanos → -1.75
        double r3 = BigDecimalConversions.secondsAndNanosToDouble(-2L, 250_000_000L).doubleValue();
        assertEquals(-1.75, r3, 1e-12);

        // Very large seconds value – should not throw, may become Infinity
        long hugeSeconds = Long.MAX_VALUE / 1_000_000_000L; // roughly 9.22e9 seconds
        double r4 = BigDecimalConversions.secondsAndNanosToDouble(hugeSeconds, 0L).doubleValue();
        assertTrue("Result should be a finite positive number or Infinity",
                Double.isInfinite(r4) || r4 > 0);
    }
}
